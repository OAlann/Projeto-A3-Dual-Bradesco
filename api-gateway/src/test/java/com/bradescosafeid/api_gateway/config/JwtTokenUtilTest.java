package com.bradescosafeid.api_gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

    private JwtTokenUtil jwtTokenUtil;

    private final String secret = "suaChaveSecretaSuperSeguraNaoUseEssaEmProducaoMudeParaAlgoLongoEAleatorio";

    @BeforeEach
    void setUp() {
        jwtTokenUtil = new JwtTokenUtil();
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", secret);
    }

    private String generateToken(String subject, Date expiration, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(expiration)
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    @Test
    void testGetClaimFromToken() {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + 1000 * 60 * 60); // 1 hour
        Map<String, Object> claims = new HashMap<>();
        claims.put("maxValue", 1000);
        String token = generateToken("user", expiration, claims);

        String subject = jwtTokenUtil.getClaimFromToken(token, Claims::getSubject);
        assertEquals("user", subject);
    }

    @Test
    void testIsTokenExpired() {
        // Test with a valid token
        String validToken = generateToken("user", Date.from(Instant.now().plus(1, ChronoUnit.HOURS)), new HashMap<>());
        assertFalse(jwtTokenUtil.isTokenExpired(validToken));

        // Test with an expired token
        String expiredToken = generateToken("user", Date.from(Instant.now().minus(1, ChronoUnit.HOURS)), new HashMap<>());
        assertTrue(jwtTokenUtil.isTokenExpired(expiredToken));
    }

    @Test
    void testGetAllClaimsFromToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("testClaim", "testValue");
        String token = generateToken("testUser", Date.from(Instant.now().plus(1, ChronoUnit.HOURS)), claims);

        Claims extractedClaims = jwtTokenUtil.getAllClaimsFromToken(token);

        assertEquals("testUser", extractedClaims.getSubject());
        assertEquals("testValue", extractedClaims.get("testClaim"));
    }
}