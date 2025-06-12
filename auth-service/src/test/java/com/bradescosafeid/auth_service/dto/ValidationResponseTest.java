package com.bradescosafeid.auth_service.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidationResponseTest {

    @Test
    public void testValidationResponseTrue() {
        ValidationResponse response = new ValidationResponse(true);

        assertTrue(response.isValid());
    }

    @Test
    public void testValidationResponseFalse() {
        ValidationResponse response = new ValidationResponse(false);

        assertFalse(response.isValid());
    }
}
