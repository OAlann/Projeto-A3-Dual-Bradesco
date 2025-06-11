package com.bradescosafeid.auth_service.dto;

import jakarta.validation.constraints.NotEmpty;

public record ValidationRequest(@NotEmpty String username, @NotEmpty String twoFactorCode) {}
