package com.bradesco.safeid.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidacaoResponseDTO {
    public enum StatusValidacao {
        APROVADO,
        REPROVADO_FRAUDE,
        REVISAO_MANUAL,
        ERRO_PROCESSAMENTO
    }

    private StatusValidacao statusValidacao;
    private double scoreRisco;
    private String mensagem;
    private String detalheRisco; // Mais detalhes sobre o porquê do risco
}
