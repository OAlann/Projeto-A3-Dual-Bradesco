package com.bradescosafeid.transfer_service.controller;

import com.bradescosafeid.transfer_service.dto.ApiResponse;
import com.bradescosafeid.transfer_service.dto.TransferRequest;
import com.bradescosafeid.transfer_service.service.TransferLogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.RestTemplate;
import com.bradescosafeid.transfer_service.dto.ValidationRequest;
import com.bradescosafeid.transfer_service.dto.ValidationResponse;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/transfers")
public class TransferApiController {

    @Autowired
    private TransferLogService transferLogService;

    @Autowired
    private RestTemplate restTemplate;

    private final String AUTH_SERVICE_URL = "http://localhost:8080/api/auth/validate-code";

    @PostMapping
    public ResponseEntity<ApiResponse> makeTransfer(
            @RequestHeader("X-Authenticated-User") String username,
            @RequestHeader("X-User-Max-Value") String userMaxValue,
            @Valid @RequestBody TransferRequest transferRequest) {

        BigDecimal amount = transferRequest.amount();
        BigDecimal maxValue = new BigDecimal(userMaxValue);

        if (amount.compareTo(maxValue) > 0) {
            if (transferRequest.twoFactorCode() == null || transferRequest.twoFactorCode().isBlank()) {
                transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "ERRO_2FA_AUSENTE");
                return ResponseEntity.status(400).body(new ApiResponse(false, "Transferência acima do limite requer código 2FA."));
            }

            ValidationRequest validationRequest = new ValidationRequest(username, transferRequest.twoFactorCode());
            try {
                ResponseEntity<ValidationResponse> response = restTemplate.postForEntity(AUTH_SERVICE_URL, validationRequest, ValidationResponse.class);
                
                // ✔️ LÓGICA CORRIGIDA E MAIS SEGURA
                ValidationResponse validationBody = response.getBody();
                if (validationBody == null || !validationBody.isValid()) {
                    transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "ERRO_2FA_INVALIDO");
                    return ResponseEntity.status(401).body(new ApiResponse(false, "Código 2FA inválido."));
                }

            } catch (Exception e) {
                transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "ERRO_COMUNICACAO_AUTH");
                return ResponseEntity.status(500).body(new ApiResponse(false, "Erro interno ao validar o código 2FA. Tente novamente."));
            }
        }

        transferLogService.logTransferAttempt(username, transferRequest.recipientKey(), maxValue, amount, "CONCLUIDA_API");
        return ResponseEntity.ok(new ApiResponse(true, "Transferência para " + transferRequest.recipientKey() + " processada com sucesso."));
    }
}