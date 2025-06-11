package com.bradescosafeid.transfer_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferServiceApplicationMainTest {

    private MockedStatic<Dotenv> dotenvMockedStatic;
    private MockedStatic<SpringApplication> springApplicationMockedStatic;
    private Dotenv dotenvMock;

    @BeforeEach
    void setUp() {
        // 1. Mock para o método estático Dotenv.load()
        dotenvMockedStatic = mockStatic(Dotenv.class);
        dotenvMock = mock(Dotenv.class);
        when(Dotenv.load()).thenReturn(dotenvMock);

        // 2. Mock para o método estático SpringApplication.run()
        // Evita que a aplicação Spring realmente inicie, o que tornaria o teste lento.
        springApplicationMockedStatic = mockStatic(SpringApplication.class);
        when(SpringApplication.run(any(Class.class), any(String[].class)))
                .thenReturn(mock(ConfigurableApplicationContext.class));
    }

    @AfterEach
    void tearDown() {
        // É crucial fechar os mocks estáticos para não afetar outros testes.
        dotenvMockedStatic.close();
        springApplicationMockedStatic.close();

        // Limpa as propriedades do sistema para garantir o isolamento dos testes.
        System.clearProperty("spring.datasource.url");
        System.clearProperty("spring.datasource.username");
        System.clearProperty("spring.datasource.password");
    }

    @Test
    void main_shouldLoadDotenvAndRunSpringApplication() {
        // Configura o que o mock do Dotenv deve retornar
        when(dotenvMock.get("DB_URL")).thenReturn("jdbc:test-url");
        when(dotenvMock.get("DB_USERNAME")).thenReturn("test-user");
        when(dotenvMock.get("DB_PASSWORD")).thenReturn("test-pass");

        // Executa o método main para ser testado
        TransferServiceApplication.main(new String[]{});

        // Verificações (Asserts)
        // Garante que Dotenv.load() foi chamado
        dotenvMockedStatic.verify(Dotenv::load);

        // Garante que as propriedades do sistema foram definidas com os valores do mock
        assertEquals("jdbc:test-url", System.getProperty("spring.datasource.url"));
        assertEquals("test-user", System.getProperty("spring.datasource.username"));
        assertEquals("test-pass", System.getProperty("spring.datasource.password"));

        // Garante que a aplicação Spring foi iniciada com a classe e argumentos corretos
        springApplicationMockedStatic.verify(() -> SpringApplication.run(
                eq(TransferServiceApplication.class),
                any(String[].class)
        ));
    }
}