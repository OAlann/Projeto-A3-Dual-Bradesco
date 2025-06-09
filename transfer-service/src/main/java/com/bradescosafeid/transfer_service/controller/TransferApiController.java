package com.bradescosafeid.transfer_service.controller;

import com.bradescosafeid.transfer_service.dto.ApiResponse;
import com.bradescosafeid.transfer_service.dto.TransferRequest;
import com.bradescosafeid.transfer_service.service.TransferLogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/transfers")
// @CrossOrigin
public class TransferApiController {

    @Autowired
    private TransferLogService transferLogService;

    // NOTA: A lógica de validação 2FA e de limite de usuário será adicionada depois,
    // quando implementarmos a comunicação entre serviços.
    @PostMapping
    public ResponseEntity<ApiResponse> makeTransfer(
            // O @RequestHeader nos permitirá pegar informações do usuário passadas pelo API Gateway
            @RequestHeader("X-Authenticated-User") String username,
            @RequestHeader("X-User-Max-Value") String userMaxValue,
            @Valid @RequestBody TransferRequest transferRequest) {

        BigDecimal amount = transferRequest.amount();
        BigDecimal maxValue = new BigDecimal(userMaxValue);

        // Lógica simplificada por enquanto
        if (amount.compareTo(maxValue) > 0) {
             // Futuramente, aqui validaremos o código 2FA
            transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "PENDENTE_2FA_API");
            return ResponseEntity.status(400).body(new ApiResponse(false, "Transferência acima do limite requer validação 2FA."));
        }

        transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "CONCLUIDA_API");
        return ResponseEntity.ok(new ApiResponse(true, "Transferência para " + transferRequest.recipientKey() + " processada."));
    }
}