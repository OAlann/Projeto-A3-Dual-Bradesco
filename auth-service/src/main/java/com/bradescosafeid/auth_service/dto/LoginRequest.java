package com.bradescosafeid.auth_service.dto;

import jakarta.validation.constraints.NotEmpty;

// DTO para receber os dados de login via JSON
public record LoginRequest(@NotEmpty String username, @NotEmpty String password, @NotEmpty String twoFactorCode) {}