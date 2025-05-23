package com.bradesco.safeid.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "perfil_risco_usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerfilRiscoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String cpf;

    @Column(nullable = false)
    private double scoreRiscoAtual;

    @Column(nullable = false)
    private boolean statusBloqueio; // True se o usuário está bloqueado por alto risco de fraude

    @Column(nullable = false)
    private LocalDateTime ultimaAtualizacao;

    @PrePersist
    protected void onCreate() {
        this.ultimaAtualizacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.ultimaAtualizacao = LocalDateTime.now();
    }
}
