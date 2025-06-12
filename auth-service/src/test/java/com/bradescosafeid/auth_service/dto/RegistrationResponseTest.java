package com.bradescosafeid.auth_service.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegistrationResponseTest {

    @Test
    public void testRegistrationResponseFields() {
        String username = "usuario123";
        String qrCode = "base64stringAqui";
        String manualCode = "ABC123DEF";

        RegistrationResponse response = new RegistrationResponse(username, qrCode, manualCode);

        assertEquals(username, response.username());
        assertEquals(qrCode, response.qrCodeBase64());
        assertEquals(manualCode, response.manualCode());
    }

    @Test
    public void testRegistrationResponseWithNullFields() {
        RegistrationResponse response = new RegistrationResponse(null, null, null);

        assertNull(response.username());
        assertNull(response.qrCodeBase64());
        assertNull(response.manualCode());
    }
}
