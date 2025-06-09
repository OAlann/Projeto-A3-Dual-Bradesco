package com.bradescosafeid.auth_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@Entity
public class UserDto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull
    @NotEmpty
    private String username;

    @NotNull
    @NotEmpty
    private String password;

    @Column(name = "mfa_secret")
    private String mfaSecret;

    @Column(name = "mfa_description")
    private String mfaDescription;

    public String getMfaDescription() {
        return this.mfaDescription == null ? "conarf-2fa-demo" : this.mfaDescription;
    }

    @NotNull
    private BigDecimal balance = BigDecimal.ZERO;

    @NotNull
    @Column(name = "max_value")
    private BigDecimal maxValue;
}
