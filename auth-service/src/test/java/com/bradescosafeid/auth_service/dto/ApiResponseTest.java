package com.bradescosafeid.auth_service.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ApiResponseTest {

    @Test
    public void testApiResponseSuccess() {
        ApiResponse response = new ApiResponse(true, "Operação realizada com sucesso");

        assertTrue(response.success());
        assertEquals("Operação realizada com sucesso", response.message());
    }

    @Test
    public void testApiResponseFailure() {
        ApiResponse response = new ApiResponse(false, "Falha na operação");

        assertFalse(response.success());
        assertEquals("Falha na operação", response.message());
    }

    @Test
    public void testApiResponseNullMessage() {
        ApiResponse response = new ApiResponse(true, null);

        assertTrue(response.success());
        assertNull(response.message());
    }
}
