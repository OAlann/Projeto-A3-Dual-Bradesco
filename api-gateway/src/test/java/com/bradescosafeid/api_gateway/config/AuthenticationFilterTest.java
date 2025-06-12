package com.bradescosafeid.api_gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AuthenticationFilterTest {

    @Mock
    private JwtTokenUtil jwtUtil;

    @InjectMocks
    private AuthenticationFilter authenticationFilter;

    @Mock
    private GatewayFilterChain filterChain;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFilter_whenAuthHeaderIsMissing_shouldReturnUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/transfers").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        StepVerifier.create(authenticationFilter.filter(exchange, filterChain))
                .expectComplete()
                .verify();

        // The assertion is now cleaner and safer
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void testFilter_whenTokenIsInvalid_shouldReturnUnauthorized() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/transfers")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.getAllClaimsFromToken("invalid-token")).thenThrow(new RuntimeException("Invalid token"));

        StepVerifier.create(authenticationFilter.filter(exchange, filterChain))
                .expectComplete()
                .verify();

        // The assertion is now cleaner and safer
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void testFilter_whenTokenIsValid_shouldProceed() {
        Claims claims = Jwts.claims().setSubject("user");
        claims.put("maxValue", "123");

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/transfers")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        when(jwtUtil.getAllClaimsFromToken("valid-token")).thenReturn(claims);
        when(filterChain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());

        StepVerifier.create(authenticationFilter.filter(exchange, filterChain))
                .expectComplete()
                .verify();

        // In the success case, the status code is never set, so it should be null.
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void testFilter_whenPathIsAuth_shouldSkipFilter() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/auth/login").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        when(filterChain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(authenticationFilter.filter(exchange, filterChain))
            .expectComplete()
            .verify();
    }
}