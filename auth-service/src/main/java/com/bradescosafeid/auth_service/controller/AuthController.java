package com.bradescosafeid.auth_service.controller;

import com.amdelamar.jotp.OTP;
import com.amdelamar.jotp.type.Type;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.bradescosafeid.auth_service.config.JwtTokenUtil;
import com.bradescosafeid.auth_service.dto.LoginRequest;
import com.bradescosafeid.auth_service.dto.LoginResponse;
import com.bradescosafeid.auth_service.dto.RegistrationResponse;
import com.bradescosafeid.auth_service.dto.ValidationRequest;
import com.bradescosafeid.auth_service.dto.ValidationResponse;
import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.service.TwoFactorService;
import com.bradescosafeid.auth_service.service.UserService;
import jakarta.persistence.EntityExistsException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private TwoFactorService twoFactorService;

    @PostMapping("/validate-code")
    public ResponseEntity<ValidationResponse> validateCode(@Valid @RequestBody ValidationRequest validationRequest) {
        UserDto userDto = userService.getUserDtoByUsername(validationRequest.username());
    if (userDto == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }

    boolean isValid = twoFactorService.isCodeValid(userDto.getMfaSecret(), validationRequest.twoFactorCode());
    
    return ResponseEntity.ok(new ValidationResponse(isValid));
}

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerUser(@Valid @RequestBody UserDto userDto) {
        try {
            userService.createUser(userDto);

            String otpUrl = OTP.getURL(userDto.getMfaSecret(), 6, Type.TOTP, "BradescoSafeID", userDto.getUsername());
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(otpUrl, BarcodeFormat.QR_CODE, 250, 250);
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

            String qrCodeBase64 = Base64.getEncoder().encodeToString(pngOutputStream.toByteArray());
            RegistrationResponse response = new RegistrationResponse(userDto.getUsername(), qrCodeBase64, userDto.getMfaSecret());

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (EntityExistsException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists", e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating QR code", e);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> createAuthenticationToken(@Valid @RequestBody LoginRequest loginRequest) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    loginRequest.username(),
                    // Combinamos a senha e o código 2FA para o nosso provider customizado processar
                    loginRequest.password() + ":" + loginRequest.twoFactorCode()
            ));
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username, password, or 2FA code", e);
        }

        final UserDetails userDetails = userService.loadUserByUsername(loginRequest.username());
        final UserDto userDto = userService.getUserDtoByUsername(loginRequest.username()); // Pega o UserDto
        final String token = jwtTokenUtil.generateToken(userDetails, userDto); // Passa o userDto para gerar o token

        return ResponseEntity.ok(new LoginResponse(token));

    }
}