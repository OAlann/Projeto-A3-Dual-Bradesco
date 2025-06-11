package com.bradescosafeid.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchange -> exchange
                .pathMatchers(HttpMethod.GET, "/**").permitAll() // Permitiria acesso a todas as páginas do frontend
                // Rotas públicas são permitidas
                .pathMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // A rota de transferências também é permitida AQUI.
                // Isso delega a responsabilidade da autenticação para o filtro customizado
                // que é aplicado na camada de roteamento (GatewayConfig).
                .pathMatchers("/api/transfers/**").permitAll()

                // Qualquer outra requisição que não foi mapeada acima será negada.
                .anyExchange().denyAll()
            );

        return http.build();
    }
}