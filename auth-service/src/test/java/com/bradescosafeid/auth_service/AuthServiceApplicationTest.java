package com.bradescosafeid.auth_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceApplicationTest {

    // Mock para a instância do Dotenv que será retornada.
    @Mock
    private Dotenv dotenv;

    // Controladores de mock estático para as classes Dotenv e SpringApplication.
    private MockedStatic<Dotenv> dotenvMockedStatic;
    private MockedStatic<SpringApplication> springApplicationMockedStatic;

    @BeforeEach
    void setUp() {
        // Antes de cada teste, iniciamos o mock estático para as classes.
        // Isso nos permite interceptar as chamadas aos seus métodos estáticos.
        dotenvMockedStatic = Mockito.mockStatic(Dotenv.class);
        springApplicationMockedStatic = Mockito.mockStatic(SpringApplication.class);
    }

    @AfterEach
    void tearDown() {
        // Após cada teste, fechamos os mocks estáticos para limpar o estado
        // e evitar que os mocks interfiram em outros testes.
        dotenvMockedStatic.close();
        springApplicationMockedStatic.close();
        
        // Limpa as propriedades do sistema que foram definidas durante o teste.
        System.clearProperty("spring.datasource.url");
        System.clearProperty("spring.datasource.username");
        System.clearProperty("spring.datasource.password");
    }

    @Test
    @DisplayName("main - Deve carregar variáveis do .env, definir propriedades de sistema e iniciar a aplicação")
    void main_shouldLoadEnvAndRunApplication() {
        // --- Cenário ---
        // 1. Configuramos o mock estático para que, quando Dotenv.load() for chamado,
        //    ele retorne a nossa instância de mock `dotenv`.
        dotenvMockedStatic.when(Dotenv::load).thenReturn(dotenv);

        // 2. Definimos o que o nosso mock `dotenv` deve retornar quando o método get() for chamado
        //    com as chaves específicas.
        when(dotenv.get("DB_URL")).thenReturn("jdbc:postgresql://localhost:5432/testdb");
        when(dotenv.get("DB_USERNAME")).thenReturn("testuser");
        when(dotenv.get("DB_PASSWORD")).thenReturn("testpass");
        
        // 3. Configuramos o mock do SpringApplication para não fazer nada quando `run` for chamado.
        //    Isso evita que a aplicação Spring seja realmente iniciada.
        springApplicationMockedStatic.when(() -> SpringApplication.run(AuthServiceApplication.class, new String[]{}))
                .thenReturn(null);

        // --- Ação ---
        // Chamamos o método main da nossa aplicação para ser testado.
        AuthServiceApplication.main(new String[]{});

        // --- Verificação ---
        // 1. Verificamos se as propriedades do sistema foram definidas com os valores
        //    que configuramos no mock do Dotenv.
        assertEquals("jdbc:postgresql://localhost:5432/testdb", System.getProperty("spring.datasource.url"));
        assertEquals("testuser", System.getProperty("spring.datasource.username"));
        assertEquals("testpass", System.getProperty("spring.datasource.password"));
        
        // 2. Verificamos se o método SpringApplication.run() foi chamado exatamente uma vez
        //    com os argumentos corretos.
        springApplicationMockedStatic.verify(() -> SpringApplication.run(AuthServiceApplication.class, new String[]{}));
    }
}
