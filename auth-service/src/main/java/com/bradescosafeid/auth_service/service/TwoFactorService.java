package com.bradescosafeid.auth_service.service;

import com.amdelamar.jotp.OTP;
import com.amdelamar.jotp.type.Type;
import org.springframework.stereotype.Service;

@Service
public class TwoFactorService {

    /**
     * Verifica se um código 2FA fornecido é válido para um dado segredo.
     * @param secret A chave secreta Base32 do usuário.
     * @param code O código 2FA de 6 dígitos fornecido pelo usuário.
     * @return true se o código for válido, false caso contrário.
     */
    public boolean isCodeValid(String secret, String code) {
        try {
            // Gera o código esperado no servidor
            String serverCode = OTP.create(secret, OTP.timeInHex(System.currentTimeMillis()), 6, Type.TOTP);
            // Compara com o código fornecido pelo usuário
            return serverCode.equals(code);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}