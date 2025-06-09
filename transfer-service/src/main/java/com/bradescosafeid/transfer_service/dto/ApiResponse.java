package com.bradescosafeid.transfer_service.dto;

// DTO genérico para respostas simples de sucesso ou falha
public record ApiResponse(boolean success, String message) {}