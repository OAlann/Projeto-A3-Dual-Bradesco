package com.bradescosafeid.auth_service.config;

import com.bradescosafeid.auth_service.model.User;
import com.bradescosafeid.auth_service.model.UserDto;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenUtilTest {

    private final JwtTokenUtil jwtTokenUtil = new JwtTokenUtil();
    private UserDetails userDetails;
    private UserDto userDto;
    private final String secret = "suaChaveSecretaSuperSeguraNaoUseEssaEmProducaoMudeParaAlgoLongoEAleatorio";
    private final long expiration = 86400000;

    @BeforeEach
    void setUp() {
        userDto = new UserDto();
        userDto.setUsername("testuser");
        userDto.setMaxValue(new BigDecimal("1000"));
        userDetails = new User(userDto);
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", secret);
        ReflectionTestUtils.setField(jwtTokenUtil, "jwtExpirationInMs", expiration);
    }

    @Test
    void generateToken_shouldContainUsernameAndClaims() {
        String token = jwtTokenUtil.generateToken(userDetails, userDto);
        assertEquals("testuser", jwtTokenUtil.getUsernameFromToken(token));
        assertEquals("1000", jwtTokenUtil.getClaimFromToken(token, claims -> claims.get("maxValue", String.class)));
    }

    @Test
    void validateToken_shouldReturnTrue_forValidToken() {
        String token = jwtTokenUtil.generateToken(userDetails, userDto);
        assertTrue(jwtTokenUtil.validateToken(token, userDetails));
    }

    @Test
    void validateToken_shouldReturnFalse_forExpiredToken() {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        Map<String, Object> claims = new HashMap<>();
        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject("testuser")
                .setIssuedAt(new Date(System.currentTimeMillis() - expiration * 2))
                .setExpiration(new Date(System.currentTimeMillis() - expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        assertFalse(jwtTokenUtil.validateToken(token, userDetails));
    }
}