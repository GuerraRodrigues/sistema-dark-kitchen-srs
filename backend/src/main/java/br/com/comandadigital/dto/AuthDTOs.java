package br.com.comandadigital.dto;

import br.com.comandadigital.model.Perfil;
import br.com.comandadigital.model.StatusRegistro;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDTOs {
    private AuthDTOs() {}

    public record LoginRequest(
            @NotBlank(message = "email é obrigatório") @Email(message = "email inválido") String email,
            @NotBlank(message = "senha é obrigatória") String senha) {}

    public record RegistroClienteRequest(
            @NotBlank(message = "nome é obrigatório") @Size(max = 120) String nome,
            @NotBlank(message = "email é obrigatório") @Email(message = "email inválido") String email,
            @NotBlank(message = "senha é obrigatória") @Size(min = 6, max = 72, message = "senha deve ter ao menos 6 caracteres") String senha,
            @Size(max = 30) String telefone,
            @Size(max = 255) String endereco) {}

    public record UsuarioResponse(Long id, String nome, String email, Perfil perfil, String telefone,
                                  String endereco, StatusRegistro status, LocalDateTime createdAt) {}

    public record LoginResponse(String token, String tipo, long expiraEmSegundos, UsuarioResponse usuario) {}
}
