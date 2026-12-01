package br.edu.ufersa.cinerex.features.auth.dto;

// Nunca devolve a senha
public record FuncionarioResponse(Long id, String email, String cargo) {}