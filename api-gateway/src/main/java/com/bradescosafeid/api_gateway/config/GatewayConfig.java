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
                .route("static_service_route", r -> r.path("/**")
                        .uri("http://localhost:8082"))
                // ROTA PÚBLICA: para registro e login. SEM o filtro de autenticação.
                .route("auth_service_route", r -> r.path("/api/auth/**")
                        .uri("http://localhost:8080"))

                // ROTA PROTEGIDA: para transferências. COM o filtro de autenticação.
                .route("transfer_service_route", r -> r.path("/api/transfers/**")
                        .filters(f -> f.filter(filter))
                        .uri("http://localhost:8081"))
                .build();
    }
}