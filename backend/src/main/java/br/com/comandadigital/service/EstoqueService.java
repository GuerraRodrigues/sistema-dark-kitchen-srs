package br.com.comandadigital.service;

import br.com.comandadigital.dto.EstoqueDTOs.MovimentacaoRequest;
import br.com.comandadigital.dto.EstoqueDTOs.MovimentacaoResponse;
import br.com.comandadigital.dto.EstoqueDTOs.SaldoEstoqueResponse;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.EstoqueMovimentacaoRepository;
import br.com.comandadigital.repository.IngredienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Saldo = soma(ENTRADA+ESTORNO) - soma(SAIDA). Alertas abaixo do mínimo (RF-031/RF-032). */
@Service
public class EstoqueService {

    private final EstoqueMovimentacaoRepository movimentacaoRepository;
    private final IngredienteRepository ingredienteRepository;
    private final IngredienteService ingredienteService;
    private final UsuarioLogadoService usuarioLogado;

    public EstoqueService(EstoqueMovimentacaoRepository movimentacaoRepository,
                          IngredienteRepository ingredienteRepository,
                          IngredienteService ingredienteService,
                          UsuarioLogadoService usuarioLogado) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.ingredienteService = ingredienteService;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public BigDecimal saldo(Long ingredienteId) {
        BigDecimal saldo = movimentacaoRepository.saldo(ingredienteId);
        return saldo == null ? BigDecimal.ZERO : saldo;
    }

    @Transactional(readOnly = true)
    public Page<SaldoEstoqueResponse> saldos(Pageable pageable) {
        return paginar(saldosDeTodos(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<SaldoEstoqueResponse> alertas(Pageable pageable) {
        List<SaldoEstoqueResponse> criticos = saldosDeTodos().stream()
                .filter(SaldoEstoqueResponse::abaixoDoMinimo).toList();
        return paginar(criticos, pageable);
    }

    @Transactional(readOnly = true)
    public long totalAlertas() {
        return saldosDeTodos().stream().filter(SaldoEstoqueResponse::abaixoDoMinimo).count();
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoResponse> movimentacoes(Long ingredienteId, Pageable pageable) {
        Page<EstoqueMovimentacao> pagina = ingredienteId == null
                ? movimentacaoRepository.findAll(pageable)
                : movimentacaoRepository.findByIngredienteId(ingredienteId, pageable);
        return pagina.map(EstoqueService::paraResponse);
    }

    /** Entrada manual (COMPRA/AJUSTE) ou saída manual de perda (RF-028/RF-030). */
    @Transactional
    public MovimentacaoResponse registrarManual(MovimentacaoRequest request) {
        Ingrediente ingrediente = ingredienteService.obter(request.ingredienteId());
        validarTipoMotivo(request.tipo(), request.motivo());
        if (request.tipo() == TipoMovimentacao.SAIDA
                && saldo(ingrediente.getId()).compareTo(request.quantidade()) < 0) {
            throw NegocioException.regra("Saldo insuficiente de " + ingrediente.getNome()
                    + " para esta saída (saldo atual: " + saldo(ingrediente.getId()) + ")");
        }
        EstoqueMovimentacao mov = novaMovimentacao(ingrediente, request.tipo(), request.quantidade(),
                request.motivo(), usuarioLogado.atual());
        mov.setLote(request.lote());
        mov.setValidade(request.validade());
        mov.setCustoUnitario(request.custoUnitario());
        movimentacaoRepository.save(mov);
        if (request.tipo() == TipoMovimentacao.ENTRADA && request.custoUnitario() != null) {
            ingrediente.setCustoUnitario(request.custoUnitario());
            ingredienteRepository.save(ingrediente);
        }
        return paraResponse(mov);
    }

    public EstoqueMovimentacao novaMovimentacao(Ingrediente ingrediente, TipoMovimentacao tipo,
                                                BigDecimal quantidade, MotivoMovimentacao motivo, Usuario usuario) {
        EstoqueMovimentacao mov = new EstoqueMovimentacao();
        mov.setIngrediente(ingrediente);
        mov.setTipo(tipo);
        mov.setQuantidade(quantidade);
        mov.setMotivo(motivo);
        mov.setUsuario(usuario);
        return mov;
    }

    private void validarTipoMotivo(TipoMovimentacao tipo, MotivoMovimentacao motivo) {
        boolean ok = switch (tipo) {
            case ENTRADA -> motivo == MotivoMovimentacao.COMPRA || motivo == MotivoMovimentacao.AJUSTE;
            case SAIDA -> motivo == MotivoMovimentacao.DESPERDICIO || motivo == MotivoMovimentacao.VENCIMENTO
                    || motivo == MotivoMovimentacao.QUEBRA || motivo == MotivoMovimentacao.USO_INTERNO
                    || motivo == MotivoMovimentacao.AJUSTE;
            case ESTORNO -> false;
        };
        if (!ok) {
            throw NegocioException.regra("Motivo " + motivo + " não é válido para movimentação " + tipo
                    + " manual (ESTORNO é gerado apenas pelo cancelamento de pedido)");
        }
    }

    private List<SaldoEstoqueResponse> saldosDeTodos() {
        Map<Long, BigDecimal> saldos = movimentacaoRepository.saldos().stream()
                .collect(Collectors.toMap(l -> (Long) l[0], l -> (BigDecimal) l[1]));
        return ingredienteRepository.findByStatusOrderByNomeAsc(StatusRegistro.ATIVO).stream()
                .map(i -> {
                    BigDecimal saldo = saldos.getOrDefault(i.getId(), BigDecimal.ZERO);
                    return new SaldoEstoqueResponse(i.getId(), i.getNome(), i.getSku(), i.getUnidadePadrao(),
                            saldo, i.getEstoqueMinimo(), i.getCustoUnitario(),
                            saldo.compareTo(i.getEstoqueMinimo()) < 0);
                }).toList();
    }

    private Page<SaldoEstoqueResponse> paginar(List<SaldoEstoqueResponse> lista, Pageable pageable) {
        int inicio = (int) Math.min(pageable.getOffset(), lista.size());
        int fim = Math.min(inicio + pageable.getPageSize(), lista.size());
        return new PageImpl<>(lista.subList(inicio, fim), pageable, lista.size());
    }

    public static MovimentacaoResponse paraResponse(EstoqueMovimentacao m) {
        return new MovimentacaoResponse(m.getId(), m.getIngrediente().getId(), m.getIngrediente().getNome(),
                m.getTipo(), m.getQuantidade(), m.getMotivo(), m.getLote(), m.getValidade(), m.getCustoUnitario(),
                m.getPedido() == null ? null : m.getPedido().getId(),
                m.getPedidoCompra() == null ? null : m.getPedidoCompra().getId(),
                m.getUsuario().getId(), m.getUsuario().getNome(), m.getCreatedAt());
    }
}
