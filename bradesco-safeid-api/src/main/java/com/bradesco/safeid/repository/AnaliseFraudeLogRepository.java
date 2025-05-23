package com.bradesco.safeid.repository;

import com.bradesco.safeid.entity.AnaliseFraudeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnaliseFraudeLogRepository extends JpaRepository<AnaliseFraudeLog, Long> {
    List<AnaliseFraudeLog> findByCpfAnalisadoOrderByDataHoraAnaliseDesc(String cpf);
}
