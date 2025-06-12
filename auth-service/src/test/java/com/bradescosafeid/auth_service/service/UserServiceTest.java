package com.bradescosafeid.auth_service.service;

import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.repository.UserDtoRepository;
import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserDtoRepository userDtoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserDto userDto;

    @BeforeEach
    void setUp() {
        userDto = new UserDto();
        userDto.setUsername("testuser");
        userDto.setPassword("password");
    }

    @Test
    void createUser_shouldSaveUser() {
        when(userDtoRepository.findByUsername(anyString())).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userDtoRepository.save(any(UserDto.class))).thenReturn(userDto);

        userService.createUser(userDto);

        assertNotNull(userDto.getMfaSecret());
        assertEquals("encodedPassword", userDto.getPassword());
    }

    @Test
    void createUser_shouldThrowException_whenUserExists() {
        when(userDtoRepository.findByUsername(anyString())).thenReturn(userDto);
        assertThrows(EntityExistsException.class, () -> userService.createUser(userDto));
    }

    @Test
    void loadUserByUsername_shouldReturnUserDetails() {
        when(userDtoRepository.findByUsername(anyString())).thenReturn(userDto);
        UserDetails userDetails = userService.loadUserByUsername("testuser");
        assertEquals("testuser", userDetails.getUsername());
    }

    @Test
    void loadUserByUsername_shouldThrowException_whenUserNotFound() {
        when(userDtoRepository.findByUsername(anyString())).thenReturn(null);
        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("testuser"));
    }
}