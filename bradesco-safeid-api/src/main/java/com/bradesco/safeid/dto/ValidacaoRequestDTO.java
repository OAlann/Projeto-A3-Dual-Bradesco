package com.bradesco.safeid.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidacaoRequestDTO {

    @NotBlank(message = "CPF não pode estar em branco")
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos numéricos")
    private String cpf;

    @NotBlank(message = "Nome completo não pode estar em branco")
    @Size(min = 3, max = 255, message = "Nome completo deve ter entre 3 e 255 caracteres")
    private String nomeCompleto;

    @NotBlank(message = "Data de nascimento não pode estar em branco")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Data de nascimento deve estar no formato YYYY-MM-DD")
    private String dataNascimento;

    @NotBlank(message = "Selfie em Base64 não pode estar em branco")
    private String selfieBase64;

    @NotBlank(message = "IP de origem não pode estar em branco")
    private String ipOrigem;

    @NotBlank(message = "User Agent não pode estar em branco")
    private String userAgent;

    // Campos adicionais que podem ser úteis para a análise
    private String telefoneContato;
    private String cepEndereco;
    private String email;
}
