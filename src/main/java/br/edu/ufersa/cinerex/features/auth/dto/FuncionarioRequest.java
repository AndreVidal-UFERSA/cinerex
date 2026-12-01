package br.edu.ufersa.cinerex.features.auth.dto;

import br.edu.ufersa.cinerex.features.auth.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// senha: obrigatória na criação; na edição, se vier vazia mantém a atual.
// nome: opcional (o front não envia); se vazio usa a parte do email antes do "@".
public record FuncionarioRequest(
        @NotBlank(message = "O email é obrigatório") @Email(message = "Email inválido") String email,
        String senha,
        String nome,
        @NotNull(message = "O cargo é obrigatório") UserRole cargo) {}
