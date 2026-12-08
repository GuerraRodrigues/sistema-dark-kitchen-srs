package br.com.comandadigital.dto;

import br.com.comandadigital.model.StatusCompra;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class CompraDTOs {
    private CompraDTOs() {}

    public record CompraItemRequest(
            @NotNull(message = "ingredienteId é obrigatório") Long ingredienteId,
            @NotNull(message = "quantidade é obrigatória") @DecimalMin(value = "0.001", message = "quantidade deve ser positiva") BigDecimal quantidade,
            @NotNull(message = "precoUnitario é obrigatório") @DecimalMin(value = "0", message = "precoUnitario não pode ser negativo") BigDecimal precoUnitario) {}

    public record CompraRequest(
            @NotNull(message = "fornecedorId é obrigatório") Long fornecedorId,
            StatusCompra status,
            @NotEmpty(message = "o pedido de compra precisa de ao menos 1 item") @Valid List<CompraItemRequest> itens) {}

    public record CompraStatusRequest(@NotNull(message = "status é obrigatório") StatusCompra status) {}

    public record CompraItemResponse(Long id, Long ingredienteId, String ingredienteNome, BigDecimal quantidade,
                                     BigDecimal precoUnitario, BigDecimal subtotal) {}

    public record CompraResponse(Long id, Long fornecedorId, String fornecedorRazaoSocial, StatusCompra status,
                                 BigDecimal valorTotal, Long usuarioId, List<CompraItemResponse> itens,
                                 LocalDateTime recebidoEm, LocalDateTime createdAt, LocalDateTime updatedAt) {}
}
