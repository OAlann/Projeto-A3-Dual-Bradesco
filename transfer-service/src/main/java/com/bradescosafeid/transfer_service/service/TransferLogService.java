package com.bradescosafeid.transfer_service.service;

import com.bradescosafeid.transfer_service.model.TransferLog;
import com.bradescosafeid.transfer_service.repository.TransferLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferLogService {

    @Autowired
    private TransferLogRepository transferLogRepository;

    public void logTransferAttempt(String username, String recipientKey, BigDecimal userMaxValue, BigDecimal transferAmount, String status) {
        TransferLog log = new TransferLog();
        log.setUsername(username);
        log.setRecipientKey(recipientKey);
        log.setUserMaxValue(userMaxValue);
        log.setTransferAmount(transferAmount);
        log.setStatus(status);
        log.setTimestamp(LocalDateTime.now());

        transferLogRepository.save(log);
    }
}