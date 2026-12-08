package br.com.comandadigital.dto;

import br.com.comandadigital.model.StatusPrato;
import br.com.comandadigital.model.StatusRegistro;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class CardapioDTOs {
    private CardapioDTOs() {}

    public record CategoriaRequest(
            @NotBlank(message = "nome é obrigatório") @Size(max = 80) String nome,
            @Size(max = 255) String descricao,
            @Min(value = 0, message = "ordem não pode ser negativa") Integer ordem,
            StatusRegistro status) {}

    public record CategoriaResponse(Long id, String nome, String descricao, Integer ordem,
                                    StatusRegistro status, LocalDateTime createdAt) {}

    public record PratoRequest(
            @NotNull(message = "categoriaId é obrigatório") Long categoriaId,
            @NotBlank(message = "nome é obrigatório") @Size(max = 120) String nome,
            @Size(max = 500) String descricao,
            @Size(max = 500) String fotoUrl,
            @NotNull(message = "precoVenda é obrigatório") @DecimalMin(value = "0.01", message = "precoVenda deve ser positivo") BigDecimal precoVenda,
            @Min(value = 1, message = "tempoPreparoMin deve ser positivo") Integer tempoPreparoMin,
            StatusPrato status) {}

    public record PratoResponse(Long id, Long categoriaId, String categoriaNome, String nome, String descricao,
                                String fotoUrl, BigDecimal precoVenda, Integer tempoPreparoMin,
                                StatusPrato status, LocalDateTime createdAt) {}

    /** Custo calculado da ficha técnica + food cost (RN02: alerta acima de 35%, sem bloquear). */
    public record CustoPratoResponse(Long pratoId, String pratoNome, BigDecimal precoVenda, BigDecimal custo,
                                     BigDecimal foodCostPercentual, String classificacaoFoodCost,
                                     boolean alertaFoodCost, String aviso) {}
}
