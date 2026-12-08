package br.com.comandadigital.service;

import br.com.comandadigital.dto.DashboardDTOs.*;
import br.com.comandadigital.dto.EstoqueDTOs.SaldoEstoqueResponse;
import br.com.comandadigital.model.StatusPedido;
import br.com.comandadigital.model.StatusPrato;
import br.com.comandadigital.repository.PedidoItemRepository;
import br.com.comandadigital.repository.PedidoRepository;
import br.com.comandadigital.repository.PratoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** KPIs, top pratos, vendas por período e alertas (RF-034..RF-037). */
@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final PratoRepository pratoRepository;
    private final FichaTecnicaService fichaService;
    private final EstoqueService estoqueService;

    public DashboardService(PedidoRepository pedidoRepository, PedidoItemRepository pedidoItemRepository,
                            PratoRepository pratoRepository, FichaTecnicaService fichaService,
                            EstoqueService estoqueService) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoItemRepository = pedidoItemRepository;
        this.pratoRepository = pratoRepository;
        this.fichaService = fichaService;
        this.estoqueService = estoqueService;
    }

    @Transactional(readOnly = true)
    public ResumoDashboardResponse resumo() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicio = hoje.atStartOfDay();
        LocalDateTime fim = hoje.plusDays(1).atStartOfDay();
        Object[] linha = pedidoRepository.faturamentoPeriodo(inicio, fim).get(0);
        BigDecimal faturamento = paraBigDecimal(linha[0]);
        long totalPedidos = ((Number) linha[1]).longValue();
        BigDecimal ticketMedio = totalPedidos == 0 ? BigDecimal.ZERO
                : faturamento.divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP);
        Map<StatusPedido, Long> porStatus = new EnumMap<>(StatusPedido.class);
        pedidoRepository.pedidosPorStatus(inicio, fim)
                .forEach(l -> porStatus.put((StatusPedido) l[0], ((Number) l[1]).longValue()));
        return new ResumoDashboardResponse(hoje, faturamento, totalPedidos, ticketMedio,
                foodCostMedio(), estoqueService.totalAlertas(), porStatus);
    }

    @Transactional(readOnly = true)
    public List<TopPratoResponse> topPratos(LocalDate dataInicio, LocalDate dataFim, int limite) {
        LocalDateTime[] periodo = periodo(dataInicio, dataFim);
        int limiteSeguro = Math.max(1, Math.min(limite, 50));
        return pedidoItemRepository.topPratos(periodo[0], periodo[1], PageRequest.of(0, limiteSeguro)).stream()
                .map(l -> new TopPratoResponse((Long) l[0], (String) l[1],
                        ((Number) l[2]).longValue(), paraBigDecimal(l[3])))
                .toList();
    }

    @Transactional(readOnly = true)
    public VendasPeriodoResponse vendasPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate inicio = dataInicio == null ? LocalDate.now().minusDays(6) : dataInicio;
        LocalDate fim = dataFim == null ? LocalDate.now() : dataFim;
        List<VendaPeriodoResponse> dias = pedidoRepository
                .vendasPorDia(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay()).stream()
                .map(l -> new VendaPeriodoResponse(paraLocalDate(l[0]), paraBigDecimal(l[1]),
                        ((Number) l[2]).longValue()))
                .toList();
        BigDecimal total = dias.stream().map(VendaPeriodoResponse::faturamento)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pedidos = dias.stream().mapToLong(VendaPeriodoResponse::totalPedidos).sum();
        return new VendasPeriodoResponse(inicio, fim, total, pedidos, dias);
    }

    @Transactional(readOnly = true)
    public Page<SaldoEstoqueResponse> alertas(Pageable pageable) {
        return estoqueService.alertas(pageable);
    }

    private BigDecimal foodCostMedio() {
        List<BigDecimal> foodCosts = pratoRepository.findByStatus(StatusPrato.ATIVO).stream()
                .map(p -> fichaService.custoDoPrato(p.getId()).foodCostPercentual())
                .toList();
        if (foodCosts.isEmpty()) return BigDecimal.ZERO;
        return foodCosts.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(foodCosts.size()), 2, RoundingMode.HALF_UP);
    }

    private LocalDateTime[] periodo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate inicio = dataInicio == null ? LocalDate.now().minusDays(29) : dataInicio;
        LocalDate fim = dataFim == null ? LocalDate.now() : dataFim;
        return new LocalDateTime[]{inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay()};
    }

    private BigDecimal paraBigDecimal(Object valor) {
        if (valor == null) return BigDecimal.ZERO;
        if (valor instanceof BigDecimal bd) return bd;
        return new BigDecimal(valor.toString());
    }

    private LocalDate paraLocalDate(Object valor) {
        if (valor instanceof LocalDate ld) return ld;
        if (valor instanceof Date d) return d.toLocalDate();
        return LocalDate.parse(valor.toString());
    }
}
