package com.bradescosafeid.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Teste de integração para a classe principal ApiGatewayApplication.
 * Este teste verifica se o contexto da aplicação Spring Boot pode ser carregado com sucesso.
 */
@SpringBootTest
public class ApiGatewayApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * Verifica se o contexto da aplicação foi carregado com sucesso.
     */
    @Test
    void contextLoads() {
        assertNotNull(applicationContext, "O contexto da aplicação não deve ser nulo. Indica falha ao carregar.");
        System.out.println("Contexto da aplicação carregado com sucesso!");
    }
}