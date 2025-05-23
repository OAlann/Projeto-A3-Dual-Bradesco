package com.bradesco.safeid.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.bradesco.safeid.repository")
public class DatabaseConfig {
    // Configurações de banco de dados podem ser adicionadas aqui se necessário,
    // mas o application.properties já cuida da maioria das configurações básicas.
}
