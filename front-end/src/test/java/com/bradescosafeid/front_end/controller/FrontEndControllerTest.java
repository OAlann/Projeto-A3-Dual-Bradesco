package com.bradescosafeid.front_end.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Testes unitários para o FrontEndController.
 * A anotação @WebMvcTest foca apenas na camada web (o controller),
 * sem carregar todo o contexto da aplicação, tornando o teste mais rápido.
 */
@WebMvcTest(FrontEndController.class)
public class FrontEndControllerTest {

    @Autowired
    private MockMvc mockMvc; // Injeta o MockMvc para simular requisições HTTP.

    @Test
    @DisplayName("Deve retornar status 200 e a view 'index' ao acessar /home")
    public void whenGetHome_thenReturns200AndIndexView() throws Exception {
        // Simula uma requisição GET para o endpoint "/home"
        mockMvc.perform(get("/home"))
                // Verifica se o status da resposta é 200 OK
                .andExpect(status().isOk())
                // Verifica se o nome da view retornada pelo controller é "index"
                .andExpect(view().name("index"));
    }
}