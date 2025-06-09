package com.bradescosafeid.auth_service.dto;

// DTO para enviar o token JWT como resposta do login
public record LoginResponse(String token) {}