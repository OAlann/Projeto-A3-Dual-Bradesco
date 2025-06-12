package com.bradescosafeid.auth_service.controller;

import com.bradescosafeid.auth_service.config.JwtTokenUtil;
import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.service.TwoFactorService;
import com.bradescosafeid.auth_service.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private UserService userService;

    @MockBean
    private TwoFactorService twoFactorService;

    private UserDto userDto;

    @BeforeEach
    void setup() {
        userDto = new UserDto();
        userDto.setUsername("usuario");
        userDto.setPassword("senha123");
        userDto.setMfaSecret("SECRET123");
        userDto.setBalance(BigDecimal.TEN);
        userDto.setMaxValue(new BigDecimal("1000"));
    }

    @Test
    @WithMockUser(username = "usuario", roles = {"USER"})
    public void testValidateCodeSuccess() throws Exception {
        when(userService.getUserDtoByUsername("usuario")).thenReturn(userDto);
        when(twoFactorService.isCodeValid("SECRET123", "123456")).thenReturn(true);

        String json = """
                {
                  "username": "usuario",
                  "twoFactorCode": "123456"
                }
                """;

        mockMvc.perform(post("/api/auth/validate-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));
    }

    @Test
    @WithMockUser(username = "usuario", roles = {"USER"})
    public void testRegisterUserSuccess() throws Exception {
        Mockito.doNothing().when(userService).createUser(any());

        String json = """
                {
                  "username": "usuario",
                  "password": "senha123",
                  "mfaSecret": "SECRET123",
                  "balance": 10,
                  "maxValue": 1000
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("usuario"))
                .andExpect(jsonPath("$.manualCode").value("SECRET123"));
    }

    @Test
    @WithMockUser(username = "usuario", roles = {"USER"})
    public void testLoginSuccess() throws Exception {
        when(userService.loadUserByUsername("usuario")).thenReturn(
                new User("usuario", "senha123", Collections.emptyList()));
        when(userService.getUserDtoByUsername("usuario")).thenReturn(userDto);
        when(jwtTokenUtil.generateToken(any(UserDetails.class), any(UserDto.class)))
                .thenReturn("token.jwt.aqui");

        String json = """
                {
                  "username": "usuario",
                  "password": "senha123",
                  "twoFactorCode": "123456"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").value("token.jwt.aqui"));
    }
}
