package com.bradescosafeid.auth_service.service;

import com.amdelamar.jotp.OTP;
import com.amdelamar.jotp.type.Type;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TwoFactorServiceTest {

    private final TwoFactorService twoFactorService = new TwoFactorService();

    @Test
    void isCodeValid_shouldReturnTrue_forValidCode() throws Exception {
        String secret = OTP.randomBase32(20);
        String code = OTP.create(secret, OTP.timeInHex(System.currentTimeMillis()), 6, Type.TOTP);
        assertTrue(twoFactorService.isCodeValid(secret, code));
    }

    @Test
    void isCodeValid_shouldReturnFalse_forInvalidCode() {
        String secret = OTP.randomBase32(20);
        assertFalse(twoFactorService.isCodeValid(secret, "000000"));
    }
}