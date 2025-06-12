package com.bradescosafeid.auth_service.config;

import com.amdelamar.jotp.OTP;
//import com.amdelamar.jotp.type.Type;
import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.repository.UserDtoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AuthenticationProviderConfigTest {

    // Mocks para as dependências injetadas na classe de configuração.
    @Mock
    private UserDtoRepository userDtoRepository;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private PasswordEncoder passwordEncoder;

    // Mock para a classe Authentication que representa a tentativa de login.
    @Mock
    private Authentication authentication;

    // A instância da classe que estamos testando.
    // @InjectMocks não funciona aqui porque precisamos chamar o construtor explicitamente.
    private AuthenticationProviderConfig authenticationProvider;

    // Mock estático para a classe OTP, que gera os códigos 2FA.
    private MockedStatic<OTP> otpMockedStatic;

    // Constantes para os dados de teste
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_2FA_CODE = "123456";
    private static final String TEST_MFA_SECRET = "SECRETKEY";

    @BeforeEach
    void setUp() {
        // Inicializa a classe a ser testada, injetando os mocks manualmente no construtor.
        authenticationProvider = new AuthenticationProviderConfig(userDetailsService, passwordEncoder);
        // Anexa o mock do repositório, que é injetado via @Autowired na classe original.
        //authenticationProvider.userDtoRepository = userDtoRepository;

        // Inicia o mock estático para a classe OTP antes de cada teste.
        otpMockedStatic = Mockito.mockStatic(OTP.class);
    }

    @AfterEach
    void tearDown() {
        // Fecha o mock estático após cada teste para evitar vazamento de estado entre testes.
        otpMockedStatic.close();
    }

    @Test
    @DisplayName("Deve autenticar com sucesso quando todas as credenciais são válidas")
    void authenticate_Success() throws Exception {
        // --- Cenário ---
        String credentials = TEST_PASSWORD + ":" + TEST_2FA_CODE;
        UserDto mockUserDto = new UserDto();
        mockUserDto.setUsername(TEST_USERNAME);
        mockUserDto.setMfaSecret(TEST_MFA_SECRET);

        UserDetails mockUserDetails = new User(TEST_USERNAME, "encodedPassword", Collections.emptyList());

        // Configura os mocks para o caminho de sucesso
        when(authentication.getName()).thenReturn(TEST_USERNAME);
        when(authentication.getCredentials()).thenReturn(credentials);
        when(userDetailsService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
        when(passwordEncoder.matches(TEST_PASSWORD, "encodedPassword")).thenReturn(true);
        when(userDtoRepository.findByUsername(TEST_USERNAME)).thenReturn(mockUserDto);
        
        // Mocka a chamada estática para OTP.create() para retornar o código 2FA correto.
        //otpMockedStatic.when(() -> OTP.create(anyString(), any(long.class), any(int.class), any(Type.class)))
                //.thenReturn(TEST_2FA_CODE);
        
        // --- Ação ---
        Authentication result = authenticationProvider.authenticate(authentication);

        // --- Verificação ---
        assertNotNull(result, "A autenticação não deveria ser nula");
        assertTrue(result.isAuthenticated(), "O usuário deveria estar autenticado");
        assertEquals(TEST_USERNAME, ((UserDetails) result.getPrincipal()).getUsername(), "O principal deveria ser o usuário correto");
    }
    
    @Test
    @DisplayName("Deve lançar BadCredentialsException se a senha e o código 2FA não forem fornecidos")
    void authenticate_ThrowsBadCredentials_WhenCredentialFormatIsInvalid() {
        // --- Cenário ---
        when(authentication.getCredentials()).thenReturn("justpassword"); // Formato inválido

        // --- Ação e Verificação ---
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            authenticationProvider.authenticate(authentication);
        }, "Deveria lançar BadCredentialsException para formato de credencial inválido");

        assertEquals("Password and 2FA code must be provided.", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar BadCredentialsException se a senha estiver incorreta")
    void authenticate_ThrowsBadCredentials_WhenPasswordIsIncorrect() {
        // --- Cenário ---
        String credentials = TEST_PASSWORD + ":" + TEST_2FA_CODE;
        UserDetails mockUserDetails = new User(TEST_USERNAME, "encodedPassword", Collections.emptyList());

        when(authentication.getName()).thenReturn(TEST_USERNAME);
        when(authentication.getCredentials()).thenReturn(credentials);
        when(userDetailsService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
        // Simula a falha na verificação da senha
        when(passwordEncoder.matches(TEST_PASSWORD, "encodedPassword")).thenReturn(false);

        // --- Ação e Verificação ---
        assertThrows(BadCredentialsException.class, () -> {
            authenticationProvider.authenticate(authentication);
        }, "Deveria lançar BadCredentialsException para senha incorreta");
    }

    @Test
    @DisplayName("Deve lançar BadCredentialsException se o usuário não for encontrado no repositório após a validação da senha")
    void authenticate_ThrowsBadCredentials_WhenUserDtoNotFound() {
        // --- Cenário ---
        String credentials = TEST_PASSWORD + ":" + TEST_2FA_CODE;
        UserDetails mockUserDetails = new User(TEST_USERNAME, "encodedPassword", Collections.emptyList());

        when(authentication.getName()).thenReturn(TEST_USERNAME);
        when(authentication.getCredentials()).thenReturn(credentials);
        when(userDetailsService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
        when(passwordEncoder.matches(TEST_PASSWORD, "encodedPassword")).thenReturn(true);
        // Simula que o usuário não foi encontrado no repositório UserDto
        when(userDtoRepository.findByUsername(TEST_USERNAME)).thenReturn(null);

        // --- Ação e Verificação ---
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            authenticationProvider.authenticate(authentication);
        });
        
        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar BadCredentialsException se o código 2FA for inválido")
    void authenticate_ThrowsBadCredentials_When2faCodeIsInvalid() throws Exception {
        // --- Cenário ---
        String credentials = TEST_PASSWORD + ":" + "WRONG_CODE"; // Código 2FA incorreto
        UserDto mockUserDto = new UserDto();
        mockUserDto.setUsername(TEST_USERNAME);
        mockUserDto.setMfaSecret(TEST_MFA_SECRET);

        UserDetails mockUserDetails = new User(TEST_USERNAME, "encodedPassword", Collections.emptyList());

        when(authentication.getName()).thenReturn(TEST_USERNAME);
        when(authentication.getCredentials()).thenReturn(credentials);
        when(userDetailsService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
        when(passwordEncoder.matches(TEST_PASSWORD, "encodedPassword")).thenReturn(true);
        when(userDtoRepository.findByUsername(TEST_USERNAME)).thenReturn(mockUserDto);
        
        // Mocka a chamada estática para OTP.create() para retornar o código 2FA correto, que será diferente do "WRONG_CODE"
        //otpMockedStatic.when(() -> OTP.create(anyString(), any(long.class), any(int.class), any(Type.class)))
                //.thenReturn(TEST_2FA_CODE);

        // --- Ação e Verificação ---
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () -> {
            authenticationProvider.authenticate(authentication);
        });

        assertEquals("Invalid 2FA code", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar AuthenticationServiceException se ocorrer um erro na geração do código 2FA")
    void authenticate_ThrowsAuthenticationServiceException_WhenOtpLibFails() {
        // --- Cenário ---
        String credentials = TEST_PASSWORD + ":" + TEST_2FA_CODE;
        UserDto mockUserDto = new UserDto();
        mockUserDto.setUsername(TEST_USERNAME);
        mockUserDto.setMfaSecret(TEST_MFA_SECRET);

        UserDetails mockUserDetails = new User(TEST_USERNAME, "encodedPassword", Collections.emptyList());

        when(authentication.getName()).thenReturn(TEST_USERNAME);
        when(authentication.getCredentials()).thenReturn(credentials);
        when(userDetailsService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
        when(passwordEncoder.matches(TEST_PASSWORD, "encodedPassword")).thenReturn(true);
        when(userDtoRepository.findByUsername(TEST_USERNAME)).thenReturn(mockUserDto);
        
        // Simula uma exceção sendo lançada pela biblioteca JOTP.
        //otpMockedStatic.when(() -> OTP.create(anyString(), any(long.class), any(int.class), any(Type.class)))
                //.thenThrow(new RuntimeException("JOTP library error"));

        // --- Ação e Verificação ---
        AuthenticationServiceException exception = assertThrows(AuthenticationServiceException.class, () -> {
            authenticationProvider.authenticate(authentication);
        });

        assertEquals("Error verifying 2FA code", exception.getMessage());
        assertInstanceOf(RuntimeException.class, exception.getCause());
    }
    
    @Test
    @DisplayName("O método 'supports' deve retornar true para UsernamePasswordAuthenticationToken")
    void supports_ReturnsTrue_ForCorrectAuthenticationType() {
        // --- Ação e Verificação ---
        assertTrue(authenticationProvider.supports(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("O método 'supports' deve retornar false para outros tipos de Authentication")
    void supports_ReturnsFalse_ForIncorrectAuthenticationType() {
        // --- Ação e Verificação ---
        assertFalse(authenticationProvider.supports(Object.class));
    }
}
