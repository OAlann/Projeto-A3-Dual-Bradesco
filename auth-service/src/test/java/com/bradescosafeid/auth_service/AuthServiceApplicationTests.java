package com.bradescosafeid.auth_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
// O caminho agora aponta para a raiz do classpath de teste
@TestPropertySource(locations = "classpath:application-test.properties")
class AuthServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}