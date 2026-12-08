package br.com.comandadigital.dto;

import br.com.comandadigital.model.Perfil;
import br.com.comandadigital.model.StatusRegistro;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class UsuarioDTOs {
    private UsuarioDTOs() {}

    public record UsuarioRequest(
            @NotBlank(message = "nome é obrigatório") @Size(max = 120) String nome,
            @NotBlank(message = "email é obrigatório") @Email(message = "email inválido") String email,
            @Size(min = 6, max = 72, message = "senha deve ter ao menos 6 caracteres") String senha,
            @NotNull(message = "perfil é obrigatório") Perfil perfil,
            @Size(max = 30) String telefone,
            @Size(max = 255) String endereco,
            StatusRegistro status) {}
}
