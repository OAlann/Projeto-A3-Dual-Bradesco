package com.bradescosafeid.transfer_service.dto;

public record ValidationRequest(String username, String twoFactorCode) {}