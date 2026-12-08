package br.com.comandadigital.dto;

import br.com.comandadigital.model.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class DashboardDTOs {
    private DashboardDTOs() {}

    public record ResumoDashboardResponse(LocalDate data, BigDecimal faturamentoDia, long totalPedidosDia,
                                          BigDecimal ticketMedio, BigDecimal foodCostMedioPercentual,
                                          long alertasEstoque, Map<StatusPedido, Long> pedidosPorStatus) {}

    public record TopPratoResponse(Long pratoId, String pratoNome, long quantidadeVendida, BigDecimal valorTotal) {}

    public record VendaPeriodoResponse(LocalDate data, BigDecimal faturamento, long totalPedidos) {}

    public record VendasPeriodoResponse(LocalDate dataInicio, LocalDate dataFim, BigDecimal faturamentoTotal,
                                        long totalPedidos, List<VendaPeriodoResponse> dias) {}
}
