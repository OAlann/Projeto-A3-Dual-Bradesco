package com.bradescosafeid.auth_service.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.math.BigDecimal;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserTest {

    @Test
    public void testConstructor_NullUserDto_ShouldThrowException() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new User(null));
        assertEquals("O usuário não pode ser nulo!", exception.getMessage());
    }

    @Test
    public void testUserFields() {
        // Mock do UserDto
        UserDto mockUserDto = mock(UserDto.class);
        when(mockUserDto.getUsername()).thenReturn("usuario_teste");
        when(mockUserDto.getPassword()).thenReturn("senha123");
        when(mockUserDto.getBalance()).thenReturn(new BigDecimal("500.00"));
        when(mockUserDto.getMaxValue()).thenReturn(new BigDecimal("1000.00"));

        User user = new User(mockUserDto);

        assertEquals("usuario_teste", user.getUsername());
        assertEquals("senha123", user.getPassword());
        assertEquals(new BigDecimal("500.00"), user.getBalance());
        assertEquals(new BigDecimal("1000.00"), user.getMaxValue());
        assertSame(mockUserDto, user.getUserDto());
    }

    @Test
    public void testAuthorities_ShouldReturnUserRole() {
        UserDto mockUserDto = mock(UserDto.class);
        User user = new User(mockUserDto);

        Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
        assertEquals(1, authorities.size());
        assertEquals("USER", authorities.iterator().next().getAuthority());
    }

    @Test
    public void testAccountStatus_ShouldBeAllTrue() {
        UserDto mockUserDto = mock(UserDto.class);
        User user = new User(mockUserDto);

        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }
}
