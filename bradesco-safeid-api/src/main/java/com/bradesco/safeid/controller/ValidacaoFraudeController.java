package com.bradesco.safeid.controller;

import com.bradesco.safeid.dto.ValidacaoRequestDTO;
import com.bradesco.safeid.dto.ValidacaoResponseDTO;
import com.bradesco.safeid.service.ValidacaoFraudeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/validar-identidade")
public class ValidacaoFraudeController {

    @Autowired
    private ValidacaoFraudeService validacaoFraudeService;

    @PostMapping
    public ResponseEntity<ValidacaoResponseDTO> validarIdentidade(@Valid @RequestBody ValidacaoRequestDTO requestDTO) {
        ValidacaoResponseDTO response = validacaoFraudeService.validar(requestDTO);
        // Retorna 200 OK para todos os casos, e o status da validação está dentro do corpo da resposta.
        return ResponseEntity.ok(response);
    }
}
