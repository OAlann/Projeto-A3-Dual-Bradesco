package com.bradescosafeid.transfer_service.repository;

import com.bradescosafeid.transfer_service.model.TransferLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferLogRepository extends JpaRepository<TransferLog, Long> {
}