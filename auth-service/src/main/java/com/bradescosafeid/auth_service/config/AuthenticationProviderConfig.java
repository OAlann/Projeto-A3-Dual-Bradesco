package com.bradescosafeid.auth_service.config;

import com.amdelamar.jotp.OTP;
import com.amdelamar.jotp.type.Type;
import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.repository.UserDtoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

public class AuthenticationProviderConfig extends DaoAuthenticationProvider {

    @Autowired
    private UserDtoRepository userDtoRepository;
    
    // Este construtor é chamado pelo @Bean na WebSecurityConfig
    public AuthenticationProviderConfig(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        super();
        setUserDetailsService(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }
    
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String name = authentication.getName();
        String credentials = authentication.getCredentials().toString();
        
        // Separa a senha e o código 2FA que combinamos no AuthController
        String[] parts = credentials.split(":", 2);
        if (parts.length != 2) {
            throw new BadCredentialsException("Password and 2FA code must be provided.");
        }
        String password = parts[0];
        String twoFactorCode = parts[1];
        
        // Deixa o DaoAuthenticationProvider padrão validar o username e a senha
        super.retrieveUser(name, new UsernamePasswordAuthenticationToken(name, password));

        // Se a senha estiver correta, agora validamos o código 2FA
        UserDto userDto = userDtoRepository.findByUsername(name);
        if (userDto == null) {
            throw new BadCredentialsException("Invalid credentials");
        }

        try {
            String serverCode = OTP.create(userDto.getMfaSecret(), OTP.timeInHex(System.currentTimeMillis()), 6, Type.TOTP);
            if (!serverCode.equals(twoFactorCode)) {
                throw new BadCredentialsException("Invalid 2FA code");
            }
        } catch (Exception ex) {
            throw new AuthenticationServiceException("Error verifying 2FA code", ex);
        }

        // Se tudo estiver certo, retorna o principal autenticado
        return super.createSuccessAuthentication(userDtoRepository.findByUsername(name), authentication, getUserDetailsService().loadUserByUsername(name));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}