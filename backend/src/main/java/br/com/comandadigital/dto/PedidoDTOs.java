package br.com.comandadigital.dto;

import br.com.comandadigital.model.CanalPedido;
import br.com.comandadigital.model.FormaPagamento;
import br.com.comandadigital.model.StatusPagamento;
import br.com.comandadigital.model.StatusPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PedidoDTOs {
    private PedidoDTOs() {}

    public record PedidoItemRequest(
            @NotNull(message = "pratoId é obrigatório") Long pratoId,
            @NotNull(message = "quantidade é obrigatória") @Min(value = 1, message = "quantidade deve ser ao menos 1") Integer quantidade,
            @Size(max = 255) String observacoes) {}

    public record PedidoRequest(
            @NotEmpty(message = "o pedido precisa de ao menos 1 item") @Valid List<PedidoItemRequest> itens,
            @Size(max = 255) String enderecoEntrega,
            @Size(max = 500) String observacoes,
            CanalPedido canal,
            FormaPagamento formaPagamento) {}

    public record PedidoStatusRequest(@NotNull(message = "status é obrigatório") StatusPedido status) {}

    public record CancelamentoRequest(
            @NotBlank(message = "motivo do cancelamento é obrigatório") @Size(max = 500) String motivo) {}

    public record PedidoItemResponse(Long id, Long pratoId, String pratoNome, Integer quantidade,
                                     BigDecimal precoUnitario, BigDecimal subtotal, String observacoes) {}

    public record HistoricoStatusResponse(StatusPedido statusAnterior, StatusPedido statusNovo,
                                          Long usuarioId, String usuarioNome, String observacao,
                                          LocalDateTime createdAt) {}

    public record PedidoResponse(Long id, Long clienteId, String clienteNome, String clienteEmail,
                                 StatusPedido status, BigDecimal valorTotal, String enderecoEntrega,
                                 String observacoes, String motivoCancelamento, CanalPedido canal,
                                 FormaPagamento formaPagamento, StatusPagamento statusPagamento,
                                 List<PedidoItemResponse> itens, List<HistoricoStatusResponse> historicoStatus,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {}

    public record StatusPedidoResponse(Long pedidoId, StatusPedido status, List<HistoricoStatusResponse> historicoStatus,
                                       LocalDateTime updatedAt) {}
}
