package br.com.comandadigital.service;

import br.com.comandadigital.dto.PedidoDTOs.*;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Pedidos do cliente e da cozinha (RF-006..RF-008, RF-015..RF-020).
 * - Criação valida estoque pela ficha técnica e retorna 422 com as faltas (RN03), sem baixar.
 * - Baixa automática transacional ao CONFIRMAR (SAIDA/VENDA) (RF-017).
 * - Cancelamento exige motivo, estorna se já baixado; após EM_PREPARO só GERENTE/ADMIN (RN04);
 *   SAIU_ENTREGA/FINALIZADO não cancelam. Cliente cancela o próprio antes de EM_PREPARO.
 * - COZINHEIRO só faz CONFIRMADO->EM_PREPARO->PRONTO.
 */
@Service
public class PedidoService {

    private static final Map<StatusPedido, Set<StatusPedido>> TRANSICOES = Map.of(
            StatusPedido.RECEBIDO, Set.of(StatusPedido.CONFIRMADO),
            StatusPedido.CONFIRMADO, Set.of(StatusPedido.EM_PREPARO),
            StatusPedido.EM_PREPARO, Set.of(StatusPedido.PRONTO),
            StatusPedido.PRONTO, Set.of(StatusPedido.SAIU_ENTREGA),
            StatusPedido.SAIU_ENTREGA, Set.of(StatusPedido.FINALIZADO),
            StatusPedido.FINALIZADO, Set.of(),
            StatusPedido.CANCELADO, Set.of());

    private final PedidoRepository pedidoRepository;
    private final PedidoStatusHistoricoRepository historicoRepository;
    private final EstoqueMovimentacaoRepository movimentacaoRepository;
    private final FichaTecnicaRepository fichaRepository;
    private final PratoService pratoService;
    private final EstoqueService estoqueService;
    private final UsuarioLogadoService usuarioLogado;

    public PedidoService(PedidoRepository pedidoRepository,
                         PedidoStatusHistoricoRepository historicoRepository,
                         EstoqueMovimentacaoRepository movimentacaoRepository,
                         FichaTecnicaRepository fichaRepository,
                         PratoService pratoService,
                         EstoqueService estoqueService,
                         UsuarioLogadoService usuarioLogado) {
        this.pedidoRepository = pedidoRepository;
        this.historicoRepository = historicoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.fichaRepository = fichaRepository;
        this.pratoService = pratoService;
        this.estoqueService = estoqueService;
        this.usuarioLogado = usuarioLogado;
    }

    // ---- Cliente ----
    @Transactional
    public PedidoResponse criar(PedidoRequest request) {
        Usuario cliente = usuarioLogado.atual();
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.RECEBIDO);
        pedido.setEnderecoEntrega(request.enderecoEntrega() != null && !request.enderecoEntrega().isBlank()
                ? request.enderecoEntrega() : cliente.getEndereco());
        pedido.setObservacoes(request.observacoes());
        pedido.setCanal(request.canal() == null ? CanalPedido.SITE : request.canal());
        pedido.setFormaPagamento(request.formaPagamento());
        // Pagamento simulado (RF-006): com forma informada, já nasce PAGO.
        pedido.setStatusPagamento(request.formaPagamento() == null ? StatusPagamento.PENDENTE : StatusPagamento.PAGO);

        BigDecimal total = BigDecimal.ZERO;
        for (PedidoItemRequest itemReq : request.itens()) {
            Prato prato = pratoService.obter(itemReq.pratoId());
            if (prato.getStatus() != StatusPrato.ATIVO) {
                throw NegocioException.regra("Prato indisponível no cardápio: " + prato.getNome());
            }
            PedidoItem item = new PedidoItem();
            item.setPedido(pedido);
            item.setPrato(prato);
            item.setQuantidade(itemReq.quantidade());
            item.setPrecoUnitario(prato.getPrecoVenda());
            item.setObservacoes(itemReq.observacoes());
            pedido.getItens().add(item);
            total = total.add(prato.getPrecoVenda().multiply(BigDecimal.valueOf(itemReq.quantidade())));
        }
        pedido.setValorTotal(total.setScale(2, RoundingMode.HALF_UP));

        validarEstoque(pedido); // RN03: 422 com faltas, antes de persistir
        pedidoRepository.save(pedido);
        registrarHistorico(pedido, null, StatusPedido.RECEBIDO, cliente, "Pedido criado pelo cliente");
        return paraResponse(pedido);
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> meusPedidos(Pageable pageable) {
        return pedidoRepository.findByClienteIdOrderByCreatedAtDesc(usuarioLogado.atual().getId(), pageable)
                .map(this::paraResponse);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarDoCliente(Long id) {
        return paraResponse(obterDoCliente(id));
    }

    @Transactional(readOnly = true)
    public StatusPedidoResponse statusDoCliente(Long id) {
        Pedido pedido = obterDoCliente(id);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus(),
                historico(pedido.getId()), pedido.getUpdatedAt());
    }

    @Transactional
    public PedidoResponse cancelarDoCliente(Long id, String motivo) {
        Pedido pedido = obterDoCliente(id);
        if (pedido.getStatus() == StatusPedido.EM_PREPARO || pedido.getStatus() == StatusPedido.PRONTO
                || pedido.getStatus() == StatusPedido.SAIU_ENTREGA || pedido.getStatus() == StatusPedido.FINALIZADO) {
            throw NegocioException.regra("Cliente só pode cancelar antes do preparo (EM_PREPARO); fale com a cozinha");
        }
        return cancelar(pedido, motivo, usuarioLogado.atual());
    }

    // ---- Admin / cozinha ----
    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarAdmin(LocalDate dataInicio, LocalDate dataFim,
                                            StatusPedido status, CanalPedido canal, Pageable pageable) {
        // Specification dinâmica: só entram predicados dos filtros informados.
        // A JPQL anterior com parâmetros anuláveis ("(:status is null or ...)")
        // quebrava no PostgreSQL com bind sem tipo (42P18) e retornava 500.
        org.springframework.data.jpa.domain.Specification<Pedido> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicados = new ArrayList<>();
            if (status != null) predicados.add(cb.equal(root.get("status"), status));
            if (canal != null) predicados.add(cb.equal(root.get("canal"), canal));
            if (dataInicio != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.get("createdAt"), dataInicio.atStartOfDay()));
            }
            if (dataFim != null) {
                predicados.add(cb.lessThan(root.get("createdAt"), dataFim.plusDays(1).atStartOfDay()));
            }
            return cb.and(predicados.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return pedidoRepository.findAll(spec, pageable).map(this::paraResponse);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarAdmin(Long id) {
        return paraResponse(obter(id));
    }

    @Transactional
    public PedidoResponse alterarStatus(Long id, StatusPedido novoStatus) {
        Usuario usuario = usuarioLogado.atual();
        Pedido pedido = obter(id);
        if (novoStatus == StatusPedido.CANCELADO) {
            throw NegocioException.regra("Para cancelar use PATCH /cancelar informando o motivo");
        }
        StatusPedido atual = pedido.getStatus();
        if (!TRANSICOES.getOrDefault(atual, Set.of()).contains(novoStatus)) {
            throw NegocioException.regra("Transição de status inválida: " + atual + " -> " + novoStatus);
        }
        if (usuario.getPerfil() == Perfil.COZINHEIRO
                && !((atual == StatusPedido.CONFIRMADO && novoStatus == StatusPedido.EM_PREPARO)
                     || (atual == StatusPedido.EM_PREPARO && novoStatus == StatusPedido.PRONTO))) {
            throw NegocioException.proibido("Cozinheiro só pode mover CONFIRMADO -> EM_PREPARO -> PRONTO");
        }
        if (novoStatus == StatusPedido.CONFIRMADO) {
            baixarEstoque(pedido, usuario); // valida de novo e baixa, na mesma transação
        }
        pedido.setStatus(novoStatus);
        pedidoRepository.save(pedido);
        registrarHistorico(pedido, atual, novoStatus, usuario, null);
        return paraResponse(pedido);
    }

    @Transactional
    public PedidoResponse cancelarAdmin(Long id, String motivo) {
        Usuario usuario = usuarioLogado.atual();
        Pedido pedido = obter(id);
        boolean aposPreparo = pedido.getStatus() == StatusPedido.EM_PREPARO || pedido.getStatus() == StatusPedido.PRONTO;
        if (aposPreparo && usuario.getPerfil() != Perfil.GERENTE && usuario.getPerfil() != Perfil.ADMIN) {
            throw NegocioException.proibido("Após EM_PREPARO, só GERENTE ou ADMIN pode cancelar");
        }
        return cancelar(pedido, motivo, usuario);
    }

    // ---- Regras internas ----
    private PedidoResponse cancelar(Pedido pedido, String motivo, Usuario usuario) {
        if (motivo == null || motivo.isBlank()) {
            throw NegocioException.regra("Motivo do cancelamento é obrigatório");
        }
        if (pedido.getStatus() == StatusPedido.SAIU_ENTREGA || pedido.getStatus() == StatusPedido.FINALIZADO) {
            throw NegocioException.regra("Pedido " + pedido.getStatus() + " não pode ser cancelado");
        }
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw NegocioException.regra("Pedido já está cancelado");
        }
        StatusPedido anterior = pedido.getStatus();
        if (Boolean.TRUE.equals(pedido.getEstoqueBaixado())) {
            estornarEstoque(pedido, usuario);
            pedido.setEstoqueBaixado(false);
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setMotivoCancelamento(motivo.trim());
        if (pedido.getStatusPagamento() == StatusPagamento.PAGO) {
            pedido.setStatusPagamento(StatusPagamento.ESTORNADO);
        }
        pedidoRepository.save(pedido);
        registrarHistorico(pedido, anterior, StatusPedido.CANCELADO, usuario, motivo.trim());
        return paraResponse(pedido);
    }

    /** Necessidade de cada ingrediente: ficha (qtd x fator / rendimento) x quantidade do item. */
    private Map<Ingrediente, BigDecimal> necessidade(Pedido pedido) {
        Map<Long, Ingrediente> ingredientes = new LinkedHashMap<>();
        Map<Long, BigDecimal> quantidades = new LinkedHashMap<>();
        for (PedidoItem item : pedido.getItens()) {
            FichaTecnica ficha = fichaRepository.buscarComItens(item.getPrato().getId())
                    .filter(f -> !f.getItens().isEmpty())
                    .orElseThrow(() -> NegocioException.regra(
                            "Prato sem ficha técnica não pode ser pedido: " + item.getPrato().getNome()));
            int rendimento = ficha.getRendimento() == null || ficha.getRendimento() < 1 ? 1 : ficha.getRendimento();
            for (FichaTecnicaItem fichaItem : ficha.getItens()) {
                BigDecimal necessario = fichaItem.getQuantidade()
                        .multiply(fichaItem.getFatorCorrecao())
                        .multiply(BigDecimal.valueOf(item.getQuantidade()))
                        .divide(BigDecimal.valueOf(rendimento), 3, RoundingMode.HALF_UP);
                ingredientes.put(fichaItem.getIngrediente().getId(), fichaItem.getIngrediente());
                quantidades.merge(fichaItem.getIngrediente().getId(), necessario, BigDecimal::add);
            }
        }
        Map<Ingrediente, BigDecimal> resultado = new LinkedHashMap<>();
        quantidades.forEach((id, qtd) -> resultado.put(ingredientes.get(id), qtd));
        return resultado;
    }

    private void validarEstoque(Pedido pedido) {
        List<String> faltas = new ArrayList<>();
        necessidade(pedido).forEach((ingrediente, necessario) -> {
            BigDecimal saldo = estoqueService.saldo(ingrediente.getId());
            if (saldo.compareTo(necessario) < 0) {
                faltas.add(ingrediente.getNome() + ": necessário " + necessario.toPlainString()
                        + " " + ingrediente.getUnidadePadrao() + ", disponível " + saldo.toPlainString());
            }
        });
        if (!faltas.isEmpty()) {
            throw new NegocioException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Estoque insuficiente para este pedido", faltas);
        }
    }

    private void baixarEstoque(Pedido pedido, Usuario usuario) {
        validarEstoque(pedido);
        necessidade(pedido).forEach((ingrediente, quantidade) -> {
            EstoqueMovimentacao mov = estoqueService.novaMovimentacao(ingrediente, TipoMovimentacao.SAIDA,
                    quantidade, MotivoMovimentacao.VENDA, usuario);
            mov.setCustoUnitario(ingrediente.getCustoUnitario());
            mov.setPedido(pedido);
            movimentacaoRepository.save(mov);
        });
        pedido.setEstoqueBaixado(true);
    }

    private void estornarEstoque(Pedido pedido, Usuario usuario) {
        movimentacaoRepository
                .findByPedidoIdAndTipoAndMotivo(pedido.getId(), TipoMovimentacao.SAIDA, MotivoMovimentacao.VENDA)
                .forEach(saida -> {
                    EstoqueMovimentacao estorno = estoqueService.novaMovimentacao(saida.getIngrediente(),
                            TipoMovimentacao.ESTORNO, saida.getQuantidade(), MotivoMovimentacao.ESTORNO, usuario);
                    estorno.setCustoUnitario(saida.getCustoUnitario());
                    estorno.setPedido(pedido);
                    movimentacaoRepository.save(estorno);
                });
    }

    private void registrarHistorico(Pedido pedido, StatusPedido anterior, StatusPedido novo,
                                    Usuario usuario, String observacao) {
        PedidoStatusHistorico h = new PedidoStatusHistorico();
        h.setPedido(pedido);
        h.setStatusAnterior(anterior);
        h.setStatusNovo(novo);
        h.setUsuario(usuario);
        h.setObservacao(observacao);
        historicoRepository.save(h);
    }

    private Pedido obter(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> NegocioException.naoEncontrado("Pedido", id));
    }

    private Pedido obterDoCliente(Long id) {
        Pedido pedido = obter(id);
        if (!pedido.getCliente().getId().equals(usuarioLogado.atual().getId())) {
            throw NegocioException.naoEncontrado("Pedido", id);
        }
        return pedido;
    }

    private List<HistoricoStatusResponse> historico(Long pedidoId) {
        return historicoRepository.findByPedidoIdOrderByCreatedAtAsc(pedidoId).stream()
                .map(h -> new HistoricoStatusResponse(h.getStatusAnterior(), h.getStatusNovo(),
                        h.getUsuario() == null ? null : h.getUsuario().getId(),
                        h.getUsuario() == null ? null : h.getUsuario().getNome(),
                        h.getObservacao(), h.getCreatedAt()))
                .toList();
    }

    public PedidoResponse paraResponse(Pedido p) {
        List<PedidoItemResponse> itens = p.getItens().stream().map(i -> new PedidoItemResponse(
                i.getId(), i.getPrato().getId(), i.getPrato().getNome(), i.getQuantidade(),
                i.getPrecoUnitario(),
                i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())).setScale(2, RoundingMode.HALF_UP),
                i.getObservacoes())).toList();
        return new PedidoResponse(p.getId(), p.getCliente().getId(), p.getCliente().getNome(),
                p.getCliente().getEmail(), p.getStatus(), p.getValorTotal(), p.getEnderecoEntrega(),
                p.getObservacoes(), p.getMotivoCancelamento(), p.getCanal(), p.getFormaPagamento(),
                p.getStatusPagamento(), itens, historico(p.getId()), p.getCreatedAt(), p.getUpdatedAt());
    }
}
