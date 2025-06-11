package com.bradescosafeid.transfer_service.service;

import com.bradescosafeid.transfer_service.model.TransferLog;
import com.bradescosafeid.transfer_service.repository.TransferLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TransferLogServiceTest {

    @Mock
    private TransferLogRepository transferLogRepository;

    @InjectMocks
    private TransferLogService transferLogService;

    @Test
    void logTransferAttempt_ShouldBuildAndSaveLogCorrectly() {
        // Dados de entrada
        String username = "user-test";
        String recipientKey = "key-test";
        BigDecimal userMaxValue = new BigDecimal("1000.00");
        BigDecimal transferAmount = new BigDecimal("500.00");
        String status = "CONCLUIDA_TESTE";

        // Capturador de argumento para verificar o objeto salvo
        ArgumentCaptor<TransferLog> logCaptor = ArgumentCaptor.forClass(TransferLog.class);

        // Chama o método a ser testado
        transferLogService.logTransferAttempt(username, recipientKey, userMaxValue, transferAmount, status);

        // Verifica se o método save do repositório foi chamado uma vez
        verify(transferLogRepository).save(logCaptor.capture());

        // Obtém o log capturado
        TransferLog capturedLog = logCaptor.getValue();

        // Valida se os campos do log estão corretos
        assertNotNull(capturedLog);
        assertEquals(username, capturedLog.getUsername());
        assertEquals(recipientKey, capturedLog.getRecipientKey());
        assertEquals(userMaxValue, capturedLog.getUserMaxValue());
        assertEquals(transferAmount, capturedLog.getTransferAmount());
        assertEquals(status, capturedLog.getStatus());
        assertNotNull(capturedLog.getTimestamp());
        assertTrue(capturedLog.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }
}