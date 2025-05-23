package com.bradesco.safeid.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "analise_fraude_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnaliseFraudeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cpfAnalisado;

    @Column(nullable = false)
    private String tipoAnalise; // Ex: CONSISTENCIA_DADOS, DEEPFAKE_SELFIE, COMPORTAMENTO_DISPOSITIVO

    @Column(nullable = false)
    private String resultadoAnalise; // Ex: APROVADO, REPROVADO, ALERTA

    @Column(nullable = false)
    private double scoreRiscoParcial;

    @Column(nullable = false)
    private double scoreRiscoFinal; // Score final da requisição

    @Column(columnDefinition = "TEXT")
    private String detalhes; // JSON ou texto com mais informações sobre a análise

    @Column(nullable = false)
    private LocalDateTime dataHoraAnalise;

    @PrePersist
    protected void onCreate() {
        this.dataHoraAnalise = LocalDateTime.now();
    }
}
