package com.bradescosafeid.front_end;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes para a classe principal da aplicação, FrontEndApplication.
 * A anotação @SpringBootTest carrega o contexto completo da aplicação para os testes.
 */
@SpringBootTest
class FrontEndApplicationTests {

    /**
     * Este teste, conhecido como teste de fumaça (smoke test), verifica se o contexto
     * da aplicação Spring consegue ser carregado com sucesso.
     * Se houver qualquer problema de configuração de beans ou dependências, este teste falhará.
     * @param context O contexto da aplicação injetado pelo Spring.
     */
    @Test
    @DisplayName("Deve carregar o contexto da aplicação sem erros")
    void contextLoads(ApplicationContext context) {
        // Verifica se o contexto não é nulo, o que confirma que ele foi carregado.
        assertThat(context).isNotNull();
    }

    /**
     * Este teste executa o método main da aplicação para garantir que
     * a inicialização ocorra sem lançar exceções. É útil para aumentar a cobertura
     * de código na classe principal.
     */
    @Test
    @DisplayName("Deve executar o método main sem lançar exceções")
    void applicationMainMethodRuns() {
        // Chama o método main com um array de argumentos vazio.
        // O teste passará se nenhuma exceção for lançada durante a execução.
        FrontEndApplication.main(new String[]{});
    }
}