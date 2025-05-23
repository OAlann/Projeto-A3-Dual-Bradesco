package com.bradesco.safeid.service;

import com.bradesco.safeid.dto.ValidacaoRequestDTO;
import com.bradesco.safeid.dto.ValidacaoResponseDTO;
import com.bradesco.safeid.entity.AnaliseFraudeLog;
import com.bradesco.safeid.entity.PerfilRiscoUsuario;
import com.bradesco.safeid.repository.AnaliseFraudeLogRepository;
import com.bradesco.safeid.repository.PerfilRiscoUsuarioRepository;
import com.bradesco.safeid.util.ScoreCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class ValidacaoFraudeService {

    @Autowired
    private AnaliseFraudeLogRepository analiseFraudeLogRepository;

    @Autowired
    private PerfilRiscoUsuarioRepository perfilRiscoUsuarioRepository;

    private static final double THRESHOLD_REPROVADO = 0.8; // Score de risco acima disso -> Reprovado
    private static final double THRESHOLD_REVISAO = 0.5; // Score de risco acima disso -> Revisão Manual

    @Transactional
    public ValidacaoResponseDTO validar(ValidacaoRequestDTO requestDTO) {
        // 1. Verificar se o usuário já está bloqueado
        Optional<PerfilRiscoUsuario> perfilExistente = perfilRiscoUsuarioRepository.findByCpf(requestDTO.getCpf());
        if (perfilExistente.isPresent() && perfilExistente.get().isStatusBloqueio()) {
            return new ValidacaoResponseDTO(
                    ValidacaoResponseDTO.StatusValidacao.REPROVADO_FRAUDE,
                    perfilExistente.get().getScoreRiscoAtual(),
                    "Usuário bloqueado por histórico de fraude.",
                    "Bloqueio preventivo devido a anomalias anteriores."
            );
        }

        // --- Análises Individuais e Acúmulo de Scores ---
        double scoreConsistenciaDados = analisarConsistenciaDados(requestDTO);
        salvarLog(requestDTO.getCpf(), "CONSISTENCIA_DADOS", scoreConsistenciaDados, "Análise de consistência de dados.", 0.0);

        double scoreDeepfakeSelfie = detectarDeepfakeSelfie(requestDTO.getSelfieBase64());
        salvarLog(requestDTO.getCpf(), "DEEPFAKE_SELFIE", scoreDeepfakeSelfie, "Análise de deepfake/spoofing na selfie.", 0.0);

        double scoreComportamentoDispositivoRede = analisarComportamentoDispositivoRede(requestDTO.getIpOrigem(), requestDTO.getUserAgent());
        salvarLog(requestDTO.getCpf(), "COMPORTAMENTO_DISPOSITIVO_REDE", scoreComportamentoDispositivoRede, "Análise de comportamento de dispositivo e rede.", 0.0);

        // Poderia adicionar score de consulta a bureaus externos aqui

        // Cálculo do Score de Risco Final
        double scoreRiscoFinal = ScoreCalculator.calculateFinalScore(
                scoreConsistenciaDados,
                scoreDeepfakeSelfie,
                scoreComportamentoDispositivoRede
                // Adicione outros scores parciais aqui
        );

        // --- Atualização do Perfil de Risco do Usuário ---
        perfilExistente.ifPresentOrElse(
                perfil -> {
                    perfil.setScoreRiscoAtual(scoreRiscoFinal);
                    perfil.setStatusBloqueio(scoreRiscoFinal >= THRESHOLD_REPROVADO); // Bloqueia se o score for alto
                    perfilRiscoUsuarioRepository.save(perfil);
                },
                () -> {
                    PerfilRiscoUsuario novoPerfil = new PerfilRiscoUsuario();
                    novoPerfil.setCpf(requestDTO.getCpf());
                    novoPerfil.setScoreRiscoAtual(scoreRiscoFinal);
                    novoPerfil.setStatusBloqueio(scoreRiscoFinal >= THRESHOLD_REPROVADO);
                    perfilRiscoUsuarioRepository.save(novoPerfil);
                }
        );

        // --- Determinação do Status da Validação ---
        ValidacaoResponseDTO.StatusValidacao status;
        String mensagem;
        String detalhe;

        if (scoreRiscoFinal >= THRESHOLD_REPROVADO) {
            status = ValidacaoResponseDTO.StatusValidacao.REPROVADO_FRAUDE;
            mensagem = "Tentativa de fraude detectada. Operação bloqueada.";
            detalhe = "Score de risco (" + String.format("%.2f", scoreRiscoFinal) + ") excedeu o limite de reprovação.";
        } else if (scoreRiscoFinal >= THRESHOLD_REVISAO) {
            status = ValidacaoResponseDTO.StatusValidacao.REVISAO_MANUAL;
            mensagem = "Necessária revisão manual. Possível risco de fraude.";
            detalhe = "Score de risco (" + String.format("%.2f", scoreRiscoFinal) + ") exige análise humana.";
        } else {
            status = ValidacaoResponseDTO.StatusValidacao.APROVADO;
            mensagem = "Identidade validada com sucesso.";
            detalhe = "Score de risco (" + String.format("%.2f", scoreRiscoFinal) + ") abaixo dos limites de alerta.";
        }

        salvarLog(requestDTO.getCpf(), "RESULTADO_FINAL", scoreRiscoFinal, "Resultado final da validação: " + status.name(), scoreRiscoFinal);

        return new ValidacaoResponseDTO(status, scoreRiscoFinal, mensagem, detalhe);
    }

    /**
     * Simula a análise de consistência de dados cadastrais.
     * Retorna um score de 0.0 (baixo risco) a 1.0 (alto risco).
     */
    private double analisarConsistenciaDados(ValidacaoRequestDTO request) {
        double score = 0.0;
        Random random = new Random();

        // Simulação: CPF com 11111111111 ou 22222222222 para simular inconsistência
        if (request.getCpf().startsWith("11111111111") || request.getCpf().startsWith("22222222222")) {
            score += 0.3; // Aumenta o risco se CPF parece suspeito
        }

        // Simulação: Nome muito curto ou com caracteres especiais incomuns
        if (request.getNomeCompleto().length() < 5 || !request.getNomeCompleto().matches("[a-zA-Z\\s]+")) {
            score += 0.2;
        }

        // Simulação: Data de nascimento inválida ou muito fora do padrão (ex: futuro)
        // Para uma validação real, usaria um parser de data e lógica de faixa etária.
        if (request.getDataNascimento().endsWith("00-00") || request.getDataNascimento().startsWith("2050")) {
            score += 0.25;
        }

        // Adiciona um ruído aleatório para simular variabilidade real e testes
        score += random.nextDouble() * 0.1; // Adiciona até 0.1 ao score

        return Math.min(score, 1.0); // Garante que o score não exceda 1.0
    }

    /**
     * Simula a detecção de Deepfake/Spoofing em selfies.
     * Para um MVP, pode-se simular com base em padrões na string Base64 ou aleatoriamente.
     * Retorna um score de 0.0 (baixo risco) a 1.0 (alto risco).
     */
    private double detectarDeepfakeSelfie(String selfieBase64) {
        double score = 0.0;
        Random random = new Random();

        // Simulação: Se a selfie base64 contiver um padrão que indique fraude
        if (selfieBase64.contains("FAKE_IMAGE_SIGNAL")) {
            score += 0.6; // Alto risco se a imagem tiver sinal de deepfake
        } else if (selfieBase64.contains("LOW_QUALITY_IMAGE")) {
            score += 0.3; // Médio risco para baixa qualidade suspeita
        }

        // Adiciona um ruído aleatório para simular variabilidade
        score += random.nextDouble() * 0.15; // Adiciona até 0.15 ao score

        return Math.min(score, 1.0); // Garante que o score não exceda 1.0
    }

    /**
     * Simula a análise comportamental do dispositivo/rede.
     * Retorna um score de 0.0 (baixo risco) a 1.0 (alto risco).
     */
    private double analisarComportamentoDispositivoRede(String ipOrigem, String userAgent) {
        double score = 0.0;
        Random random = new Random();

        // Simulação: IP conhecido por atividades fraudulentas (mock)
        if (ipOrigem.equals("192.168.1.100") || ipOrigem.equals("10.0.0.5")) {
            score += 0.4; // Exemplo de IP suspeito
        }

        // Simulação: User Agent incomum ou que indica bot/emulador
        if (userAgent.toLowerCase().contains("bot") || userAgent.toLowerCase().contains("emulator")) {
            score += 0.5;
        }

        // Simulação: Se o IP e o CEP fornecidos não "baterem" (requereria serviço de geolocalização de IP)
        // Por exemplo, se IP é do RJ mas o CEP do endereço é de SP.
        // Isso seria uma integração mais complexa, aqui é uma simulação.

        // Adiciona um ruído aleatório
        score += random.nextDouble() * 0.1; // Adiciona até 0.1 ao score

        return Math.min(score, 1.0); // Garante que o score não exceda 1.0
    }

    // Método para salvar o log de cada etapa da análise
    private void salvarLog(String cpf, String tipoAnalise, double scoreParcial, String detalhes, double scoreFinal) {
        AnaliseFraudeLog log = new AnaliseFraudeLog();
        log.setCpfAnalisado(cpf);
        log.setTipoAnalise(tipoAnalise);
        log.setScoreRiscoParcial(scoreParcial);
        log.setScoreRiscoFinal(scoreFinal); // Este será o score final da requisição
        log.setDetalhes(detalhes);
        
        if (tipoAnalise.equals("RESULTADO_FINAL")) {
            if (scoreFinal >= THRESHOLD_REPROVADO) {
                log.setResultadoAnalise("REPROVADO_FRAUDE");
            } else if (scoreFinal >= THRESHOLD_REVISAO) {
                log.setResultadoAnalise("REVISAO_MANUAL");
            } else {
                log.setResultadoAnalise("APROVADO");
            }
        } else {
            log.setResultadoAnalise(scoreParcial >= 0.5 ? "ALERTA" : "APROVADO"); // Lógica simples para logs parciais
        }
        analiseFraudeLogRepository.save(log);
    }
}
