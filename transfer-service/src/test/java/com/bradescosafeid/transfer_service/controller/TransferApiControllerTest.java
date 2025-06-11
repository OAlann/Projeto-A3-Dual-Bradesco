package com.bradescosafeid.transfer_service.controller;

import com.bradescosafeid.transfer_service.dto.ValidationRequest;
import com.bradescosafeid.transfer_service.dto.ValidationResponse;
import com.bradescosafeid.transfer_service.service.TransferLogService;
//import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferApiController.class)
class TransferApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferLogService transferLogService;

    @MockBean
    private RestTemplate restTemplate;

    //@Autowired
    //private ObjectMapper objectMapper;

    private final String AUTH_SERVICE_URL = "http://localhost:8080/api/auth/validate-code";
    private String transferRequestJson;

    @BeforeEach
    void setUp() {
        // Objeto de requisição padrão para os testes
        transferRequestJson = "{\"recipientKey\":\"pix-key@test.com\",\"amount\":1500.00,\"twoFactorCode\":\"123456\"}";
    }

    @Test
    void makeTransfer_Success_WhenAmountIsBelowMaxValue() throws Exception {
        String requestJson = "{\"recipientKey\":\"pix-key@test.com\",\"amount\":500.00}";

        mockMvc.perform(post("/api/transfers")
                        .header("X-Authenticated-User", "user-ok")
                        .header("X-User-Max-Value", "1000.00")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Transferência para pix-key@test.com processada com sucesso."));

        verify(transferLogService).logTransferAttempt("user-ok", "pix-key@test.com", new BigDecimal("1000.00"), new BigDecimal("500.00"), "CONCLUIDA_API");
    }

    @Test
    void makeTransfer_Error_When2faIsRequiredButMissing() throws Exception {
        String requestJson = "{\"recipientKey\":\"pix-key@test.com\",\"amount\":1500.00}"; // Sem 2FA

        mockMvc.perform(post("/api/transfers")
                        .header("X-Authenticated-User", "user-no-2fa")
                        .header("X-User-Max-Value", "1000.00")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Transferência acima do limite requer código 2FA."));

        verify(transferLogService).logTransferAttempt("user-no-2fa", "pix-key@test.com", new BigDecimal("1000.00"), new BigDecimal("1500.00"), "ERRO_2FA_AUSENTE");
    }

    @Test
    void makeTransfer_Success_WhenAmountIsAboveMaxAnd2faIsValid() throws Exception {
        ValidationResponse validationResponse = new ValidationResponse(true);
        when(restTemplate.postForEntity(eq(AUTH_SERVICE_URL), any(ValidationRequest.class), eq(ValidationResponse.class)))
                .thenReturn(new ResponseEntity<>(validationResponse, HttpStatus.OK));

        mockMvc.perform(post("/api/transfers")
                        .header("X-Authenticated-User", "user-valid-2fa")
                        .header("X-User-Max-Value", "1000.00")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(transferLogService).logTransferAttempt("user-valid-2fa", "pix-key@test.com", new BigDecimal("1000.00"), new BigDecimal("1500.00"), "CONCLUIDA_API");
    }

    @Test
    void makeTransfer_Error_WhenAmountIsAboveMaxAnd2faIsInvalid() throws Exception {
        ValidationResponse validationResponse = new ValidationResponse(false);
        when(restTemplate.postForEntity(eq(AUTH_SERVICE_URL), any(ValidationRequest.class), eq(ValidationResponse.class)))
                .thenReturn(new ResponseEntity<>(validationResponse, HttpStatus.OK));

        mockMvc.perform(post("/api/transfers")
                        .header("X-Authenticated-User", "user-invalid-2fa")
                        .header("X-User-Max-Value", "1000.00")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequestJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Código 2FA inválido."));

        verify(transferLogService).logTransferAttempt("user-invalid-2fa", "pix-key@test.com", new BigDecimal("1000.00"), new BigDecimal("1500.00"), "ERRO_2FA_INVALIDO");
    }
    
    @Test
    void makeTransfer_Error_WhenAuthServiceFails() throws Exception {
        when(restTemplate.postForEntity(eq(AUTH_SERVICE_URL), any(ValidationRequest.class), eq(ValidationResponse.class)))
                .thenThrow(new RestClientException("Auth service is down"));

        mockMvc.perform(post("/api/transfers")
                        .header("X-Authenticated-User", "user-auth-fail")
                        .header("X-User-Max-Value", "1000.00")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequestJson))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Erro interno ao validar o código 2FA. Tente novamente."));

        verify(transferLogService).logTransferAttempt("user-auth-fail", "pix-key@test.com", new BigDecimal("1000.00"), new BigDecimal("1500.00"), "ERRO_COMUNICACAO_AUTH");
    }
}