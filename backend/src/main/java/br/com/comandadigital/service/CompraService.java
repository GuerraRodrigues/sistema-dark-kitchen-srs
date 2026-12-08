package br.com.comandadigital.service;

import br.com.comandadigital.dto.CompraDTOs.*;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.EstoqueMovimentacaoRepository;
import br.com.comandadigital.repository.FornecedorProdutoRepository;
import br.com.comandadigital.repository.IngredienteRepository;
import br.com.comandadigital.repository.PedidoCompraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Pedidos de compra (RF-024/RF-025). Recebimento: entrada no estoque,
 * atualiza custo unitário do ingrediente (RN05) e grava histórico de preço.
 */
@Service
public class CompraService {

    private final PedidoCompraRepository compraRepository;
    private final EstoqueMovimentacaoRepository movimentacaoRepository;
    private final FornecedorProdutoRepository fornecedorProdutoRepository;
    private final IngredienteRepository ingredienteRepository;
    private final FornecedorService fornecedorService;
    private final IngredienteService ingredienteService;
    private final EstoqueService estoqueService;
    private final UsuarioLogadoService usuarioLogado;

    public CompraService(PedidoCompraRepository compraRepository,
                         EstoqueMovimentacaoRepository movimentacaoRepository,
                         FornecedorProdutoRepository fornecedorProdutoRepository,
                         IngredienteRepository ingredienteRepository,
                         FornecedorService fornecedorService,
                         IngredienteService ingredienteService,
                         EstoqueService estoqueService,
                         UsuarioLogadoService usuarioLogado) {
        this.compraRepository = compraRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.fornecedorProdutoRepository = fornecedorProdutoRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.fornecedorService = fornecedorService;
        this.ingredienteService = ingredienteService;
        this.estoqueService = estoqueService;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public Page<CompraResponse> listar(StatusCompra status, Long fornecedorId, Pageable pageable) {
        return compraRepository.buscar(status, fornecedorId, pageable).map(CompraService::paraResponse);
    }

    @Transactional(readOnly = true)
    public CompraResponse buscar(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public CompraResponse criar(CompraRequest request) {
        PedidoCompra compra = new PedidoCompra();
        compra.setFornecedor(fornecedorService.obter(request.fornecedorId()));
        compra.setUsuario(usuarioLogado.atual());
        compra.setStatus(validarStatusInicial(request.status()));
        aplicarItens(compra, request.itens());
        return paraResponse(compraRepository.save(compra));
    }

    @Transactional
    public CompraResponse atualizar(Long id, CompraRequest request) {
        PedidoCompra compra = obter(id);
        validarEditavel(compra);
        compra.setFornecedor(fornecedorService.obter(request.fornecedorId()));
        if (request.status() != null) compra.setStatus(validarStatusInicial(request.status()));
        aplicarItens(compra, request.itens());
        return paraResponse(compraRepository.save(compra));
    }

    @Transactional
    public CompraResponse alterarStatus(Long id, StatusCompra novoStatus) {
        PedidoCompra compra = obter(id);
        if (compra.getStatus() == StatusCompra.RECEBIDO || compra.getStatus() == StatusCompra.CANCELADO) {
            throw NegocioException.regra("Pedido de compra " + compra.getStatus() + " não pode mudar de status");
        }
        if (novoStatus == StatusCompra.RECEBIDO) {
            throw NegocioException.regra("Use POST /api/admin/compras/{id}/receber para registrar o recebimento");
        }
        compra.setStatus(novoStatus);
        return paraResponse(compraRepository.save(compra));
    }

    /** DELETE = soft delete: cancela a compra (RN06). Compra recebida não pode ser cancelada. */
    @Transactional
    public void cancelar(Long id) {
        PedidoCompra compra = obter(id);
        if (compra.getStatus() == StatusCompra.RECEBIDO) {
            throw NegocioException.regra("Pedido de compra já recebido não pode ser cancelado");
        }
        compra.setStatus(StatusCompra.CANCELADO);
        compraRepository.save(compra);
    }

    @Transactional
    public CompraResponse receber(Long id) {
        PedidoCompra compra = obter(id);
        if (compra.getStatus() == StatusCompra.RECEBIDO) {
            throw NegocioException.regra("Pedido de compra já foi recebido");
        }
        if (compra.getStatus() == StatusCompra.CANCELADO) {
            throw NegocioException.regra("Pedido de compra cancelado não pode ser recebido");
        }
        Usuario usuario = usuarioLogado.atual();
        for (PedidoCompraItem item : compra.getItens()) {
            Ingrediente ingrediente = item.getIngrediente();
            EstoqueMovimentacao mov = estoqueService.novaMovimentacao(ingrediente, TipoMovimentacao.ENTRADA,
                    item.getQuantidade(), MotivoMovimentacao.COMPRA, usuario);
            mov.setCustoUnitario(item.getPrecoUnitario());
            mov.setPedidoCompra(compra);
            movimentacaoRepository.save(mov);
            ingrediente.setCustoUnitario(item.getPrecoUnitario());
            ingredienteRepository.save(ingrediente);
            fornecedorProdutoRepository
                    .findByFornecedorIdAndIngredienteId(compra.getFornecedor().getId(), ingrediente.getId())
                    .ifPresent(produto -> {
                        produto.setPreco(item.getPrecoUnitario());
                        fornecedorProdutoRepository.save(produto);
                    });
            fornecedorService.registrarHistorico(compra.getFornecedor(), ingrediente,
                    item.getPrecoUnitario(), ingrediente.getUnidadePadrao(), "COMPRA");
        }
        compra.setStatus(StatusCompra.RECEBIDO);
        compra.setRecebidoEm(LocalDateTime.now());
        return paraResponse(compraRepository.save(compra));
    }

    private StatusCompra validarStatusInicial(StatusCompra status) {
        if (status == null) return StatusCompra.RASCUNHO;
        if (status == StatusCompra.RECEBIDO) {
            throw NegocioException.regra("Compra não nasce RECEBIDA; registre o recebimento pelo endpoint /receber");
        }
        return status;
    }

    private void validarEditavel(PedidoCompra compra) {
        if (compra.getStatus() == StatusCompra.RECEBIDO || compra.getStatus() == StatusCompra.CANCELADO) {
            throw NegocioException.regra("Pedido de compra " + compra.getStatus() + " não pode ser editado");
        }
    }

    private void aplicarItens(PedidoCompra compra, List<CompraItemRequest> itensReq) {
        compra.getItens().clear();
        BigDecimal total = BigDecimal.ZERO;
        for (CompraItemRequest itemReq : itensReq) {
            PedidoCompraItem item = new PedidoCompraItem();
            item.setPedidoCompra(compra);
            item.setIngrediente(ingredienteService.obter(itemReq.ingredienteId()));
            item.setQuantidade(itemReq.quantidade());
            item.setPrecoUnitario(itemReq.precoUnitario());
            item.setSubtotal(itemReq.quantidade().multiply(itemReq.precoUnitario())
                    .setScale(2, RoundingMode.HALF_UP));
            total = total.add(item.getSubtotal());
            compra.getItens().add(item);
        }
        compra.setValorTotal(total);
    }

    private PedidoCompra obter(Long id) {
        return compraRepository.findById(id)
                .orElseThrow(() -> NegocioException.naoEncontrado("Pedido de compra", id));
    }

    public static CompraResponse paraResponse(PedidoCompra c) {
        List<CompraItemResponse> itens = c.getItens().stream().map(i -> new CompraItemResponse(
                i.getId(), i.getIngrediente().getId(), i.getIngrediente().getNome(),
                i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal())).toList();
        return new CompraResponse(c.getId(), c.getFornecedor().getId(), c.getFornecedor().getRazaoSocial(),
                c.getStatus(), c.getValorTotal(), c.getUsuario().getId(), itens,
                c.getRecebidoEm(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
