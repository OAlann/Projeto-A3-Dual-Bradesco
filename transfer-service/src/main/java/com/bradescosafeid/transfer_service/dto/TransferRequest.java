package com.bradescosafeid.transfer_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// Usando um 'record', o Java cria automaticamente os construtores e os métodos
// de acesso (como .amount() e .recipientKey()) para nós.
public record TransferRequest(
    @NotEmpty String recipientKey,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    String twoFactorCode
) {}