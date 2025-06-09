package com.bradescosafeid.auth_service.model;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class User implements UserDetails {

    private UserDto userDto;

    public User(UserDto userDto) {
        if (userDto == null)
            throw new NullPointerException("O usuário não pode ser nulo!");
        this.userDto = userDto;
    }

    // MÉTODO ADICIONADO PARA CORRIGIR O ERRO
    public UserDto getUserDto() {
        return this.userDto;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("USER"));
    }

    @Override
    public String getPassword() {
        return this.userDto.getPassword();
    }

    @Override
    public String getUsername() {
        return this.userDto.getUsername();
    }

    public BigDecimal getBalance() {
        return this.userDto.getBalance();
    }

    public BigDecimal getMaxValue() {
        return this.userDto.getMaxValue();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}