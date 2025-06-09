package com.bradescosafeid.auth_service.dto;

// DTO para enviar a resposta após um registro bem-sucedido
public record RegistrationResponse(String username, String qrCodeBase64, String manualCode) {}