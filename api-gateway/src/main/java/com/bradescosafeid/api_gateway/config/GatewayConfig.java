package com.bradescosafeid.api_gateway.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    AuthenticationFilter filter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 1. ROTA PÚBLICA (MAIS ESPECÍFICA)
                .route("auth_service_route", r -> r.path("/api/auth/**")
                        .uri("http://localhost:8080"))

                // 2. ROTA PROTEGIDA (MAIS ESPECÍFICA)
                .route("transfer_service_route", r -> r.path("/api/transfers/**")
                        .filters(f -> f.filter(filter))
                        .uri("http://localhost:8081"))
                        
                // 3. ROTA DO FRONTEND (GENÉRICA - DEVE SER A ÚLTIMA)
                .route("static_service_route", r -> r.path("/**")
                        .uri("http://localhost:8082"))
                .build();
    }
}