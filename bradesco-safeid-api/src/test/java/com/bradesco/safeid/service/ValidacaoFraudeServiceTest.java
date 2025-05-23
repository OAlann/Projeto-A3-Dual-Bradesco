package com.bradesco.safeid.service;

import com.bradesco.safeid.dto.ValidacaoRequestDTO;
import com.bradesco.safeid.dto.ValidacaoResponseDTO;
import com.bradesco.safeid.entity.AnaliseFraudeLog;
import com.bradesco.safeid.entity.PerfilRiscoUsuario;
import com.bradesco.safeid.repository.AnaliseFraudeLogRepository;
import com.bradesco.safeid.repository.PerfilRiscoUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ValidacaoFraudeServiceTest {

    @Mock
    private AnaliseFraudeLogRepository analiseFraudeLogRepository;

    @Mock
    private PerfilRiscoUsuarioRepository perfilRiscoUsuarioRepository;

    @InjectMocks
    private ValidacaoFraudeService validacaoFraudeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnAprovadoForLowRisk() {
        // Given
        ValidacaoRequestDTO request = new ValidacaoRequestDTO(
                "12345678900", "Joao Silva", "1990-01-01",
                "normal_selfie_base64", "192.168.0.1", "Mozilla/5.0", "99999999999", "12345-678", "joao.silva@email.com"
        );
        when(perfilRiscoUsuarioRepository.findByCpf(anyString())).thenReturn(Optional.empty());
        when(analiseFraudeLogRepository.save(any(AnaliseFraudeLog.class))).thenReturn(new AnaliseFraudeLog());
        when(perfilRiscoUsuarioRepository.save(any(PerfilRiscoUsuario.class))).thenReturn(new PerfilRiscoUsuario());

        // When
        ValidacaoResponseDTO response = validacaoFraudeService.validar(request);

        // Then
        assertEquals(ValidacaoResponseDTO.StatusValidacao.APROVADO, response.getStatusValidacao());
        assertTrue(response.getScoreRisco() < 0.5); // Score deve ser baixo para aprovação
        verify(analiseFraudeLogRepository, atLeast(4)).save(any(AnaliseFraudeLog.class)); // 3 análises + 1 final
        verify(perfilRiscoUsuarioRepository, times(1)).save(any(PerfilRiscoUsuario.class));
    }

    @Test
    void shouldReturnReprovadoForHighRisk_DeepfakeSelfie() {
        // Given
        ValidacaoRequestDTO request = new ValidacaoRequestDTO(
                "12345678901", "Maria Souza", "1985-05-10",
                "selfie_with_FAKE_IMAGE_SIGNAL_base64", "192.168.0.2", "Chrome/90", "99999999999", "12345-678", "maria.souza@email.com"
        );
        when(perfilRiscoUsuarioRepository.findByCpf(anyString())).thenReturn(Optional.empty());
        when(analiseFraudeLogRepository.save(any(AnaliseFraudeLog.class))).thenReturn(new AnaliseFraudeLog());
        when(perfilRiscoUsuarioRepository.save(any(PerfilRiscoUsuario.class))).thenReturn(new PerfilRiscoUsuario());

        // When
        ValidacaoResponseDTO response = validacaoFraudeService.validar(request);

        // Then
        assertEquals(ValidacaoResponseDTO.StatusValidacao.REPROVADO_FRAUDE, response.getStatusValidacao());
        assertTrue(response.getScoreRisco() >= 0.8); // Score deve ser alto para reprovação
    }

    @Test
    void shouldReturnRevisaoManualForMediumRisk_InconsistentData() {
        // Given
        ValidacaoRequestDTO request = new ValidacaoRequestDTO(
                "11111111111", "A", "2050-12-31", // Dados inconsistentes
                "normal_selfie_base64", "192.168.0.3", "Safari/15", "99999999999", "12345-678", "contato@email.com"
        );
        when(perfilRiscoUsuarioRepository.findByCpf(anyString())).thenReturn(Optional.empty());
        when(analiseFraudeLogRepository.save(any(AnaliseFraudeLog.class))).thenReturn(new AnaliseFraudeLog());
        when(perfilRiscoUsuarioRepository.save(any(PerfilRiscoUsuario.class))).thenReturn(new PerfilRiscoUsuario());

        // When
        ValidacaoResponseDTO response = validacaoFraudeService.validar(request);

        // Then
        assertEquals(ValidacaoResponseDTO.StatusValidacao.REVISAO_MANUAL, response.getStatusValidacao());
        assertTrue(response.getScoreRisco() >= 0.5 && response.getScoreRisco() < 0.8); // Score deve estar na faixa de revisão
    }

    @Test
    void shouldReturnReprovadoIfUserIsAlreadyBlocked() {
        // Given
        String blockedCpf = "98765432100";
        ValidacaoRequestDTO request = new ValidacaoRequestDTO(
                blockedCpf, "Usuario Bloqueado", "1970-10-10",
                "normal_selfie_base64", "192.168.0.4", "Firefox/90", "99999999999", "12345-678", "bloqueado@email.com"
        );
        PerfilRiscoUsuario blockedPerfil = new PerfilRiscoUsuario();
        blockedPerfil.setCpf(blockedCpf);
        blockedPerfil.setStatusBloqueio(true);
        blockedPerfil.setScoreRiscoAtual(0.9); // Alto score de risco anterior
        when(perfilRiscoUsuarioRepository.findByCpf(blockedCpf)).thenReturn(Optional.of(blockedPerfil));

        // When
        ValidacaoResponseDTO response = validacaoFraudeService.validar(request);

        // Then
        assertEquals(ValidacaoResponseDTO.StatusValidacao.REPROVADO_FRAUDE, response.getStatusValidacao());
        assertEquals("Usuário bloqueado por histórico de fraude.", response.getMensagem());
        verify(analiseFraudeLogRepository, never()).save(any(AnaliseFraudeLog.class)); // Nenhuma análise deve ser feita se bloqueado
        verify(perfilRiscoUsuarioRepository, never()).save(any(PerfilRiscoUsuario.class)); // Nenhuma atualização se já bloqueado
    }
}
