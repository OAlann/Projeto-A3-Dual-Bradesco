package com.bradesco.safeid.repository;

import com.bradesco.safeid.entity.PerfilRiscoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PerfilRiscoUsuarioRepository extends JpaRepository<PerfilRiscoUsuario, Long> {
    Optional<PerfilRiscoUsuario> findByCpf(String cpf);
}
