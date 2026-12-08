package br.com.comandadigital.dto;

import br.com.comandadigital.model.MotivoMovimentacao;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.model.TipoMovimentacao;
import br.com.comandadigital.model.Unidade;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class EstoqueDTOs {
    private EstoqueDTOs() {}

    public record IngredienteRequest(
            @NotBlank(message = "nome é obrigatório") @Size(max = 120) String nome,
            @Size(max = 60) String sku,
            @NotNull(message = "unidadePadrao é obrigatória") Unidade unidadePadrao,
            @NotNull(message = "estoqueMinimo é obrigatório") @DecimalMin(value = "0", message = "estoqueMinimo não pode ser negativo") BigDecimal estoqueMinimo,
            @NotNull(message = "custoUnitario é obrigatório") @DecimalMin(value = "0", message = "custoUnitario não pode ser negativo") BigDecimal custoUnitario,
            StatusRegistro status) {}

    public record IngredienteResponse(Long id, String nome, String sku, Unidade unidadePadrao,
                                      BigDecimal estoqueMinimo, BigDecimal custoUnitario, StatusRegistro status,
                                      LocalDateTime createdAt) {}

    public record SaldoEstoqueResponse(Long ingredienteId, String ingredienteNome, String sku, Unidade unidadePadrao,
                                       BigDecimal saldo, BigDecimal estoqueMinimo, BigDecimal custoUnitario,
                                       boolean abaixoDoMinimo) {}

    public record MovimentacaoRequest(
            @NotNull(message = "ingredienteId é obrigatório") Long ingredienteId,
            @NotNull(message = "tipo é obrigatório (ENTRADA ou SAIDA)") TipoMovimentacao tipo,
            @NotNull(message = "quantidade é obrigatória") @DecimalMin(value = "0.001", message = "quantidade deve ser positiva") BigDecimal quantidade,
            @NotNull(message = "motivo é obrigatório") MotivoMovimentacao motivo,
            @Size(max = 80) String lote,
            LocalDate validade,
            @DecimalMin(value = "0", message = "custoUnitario não pode ser negativo") BigDecimal custoUnitario) {}

    public record MovimentacaoResponse(Long id, Long ingredienteId, String ingredienteNome, TipoMovimentacao tipo,
                                       BigDecimal quantidade, MotivoMovimentacao motivo, String lote, LocalDate validade,
                                       BigDecimal custoUnitario, Long pedidoId, Long pedidoCompraId,
                                       Long usuarioId, String usuarioNome, LocalDateTime createdAt) {}
}
