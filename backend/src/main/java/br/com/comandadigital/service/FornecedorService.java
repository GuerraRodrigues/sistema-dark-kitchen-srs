package br.com.comandadigital.service;

import br.com.comandadigital.dto.FornecedorDTOs.*;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.FornecedorProdutoHistoricoRepository;
import br.com.comandadigital.repository.FornecedorProdutoRepository;
import br.com.comandadigital.repository.FornecedorRepository;
import br.com.comandadigital.validation.CnpjValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Fornecedores, catálogo, cotação comparativa e histórico de preços (RF-021..RF-026). */
@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final FornecedorProdutoRepository produtoRepository;
    private final FornecedorProdutoHistoricoRepository historicoRepository;
    private final IngredienteService ingredienteService;

    public FornecedorService(FornecedorRepository fornecedorRepository,
                             FornecedorProdutoRepository produtoRepository,
                             FornecedorProdutoHistoricoRepository historicoRepository,
                             IngredienteService ingredienteService) {
        this.fornecedorRepository = fornecedorRepository;
        this.produtoRepository = produtoRepository;
        this.historicoRepository = historicoRepository;
        this.ingredienteService = ingredienteService;
    }

    @Transactional(readOnly = true)
    public Page<FornecedorResponse> listar(Pageable pageable) {
        return fornecedorRepository.findAll(pageable).map(FornecedorService::paraResponse);
    }

    @Transactional(readOnly = true)
    public FornecedorResponse buscar(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public FornecedorResponse criar(FornecedorRequest request) {
        String cnpj = CnpjValidator.somenteDigitos(request.cnpj());
        if (fornecedorRepository.existsByCnpj(cnpj)) {
            throw NegocioException.conflito("Já existe fornecedor com este CNPJ");
        }
        Fornecedor f = new Fornecedor();
        aplicar(f, request, cnpj);
        return paraResponse(fornecedorRepository.save(f));
    }

    @Transactional
    public FornecedorResponse atualizar(Long id, FornecedorRequest request) {
        Fornecedor f = obter(id);
        String cnpj = CnpjValidator.somenteDigitos(request.cnpj());
        if (!f.getCnpj().equals(cnpj) && fornecedorRepository.existsByCnpj(cnpj)) {
            throw NegocioException.conflito("Já existe fornecedor com este CNPJ");
        }
        aplicar(f, request, cnpj);
        return paraResponse(fornecedorRepository.save(f));
    }

    @Transactional
    public void desativar(Long id) {
        Fornecedor f = obter(id);
        f.setStatus(StatusRegistro.INATIVO);
        fornecedorRepository.save(f);
    }

    // ---- Catálogo do fornecedor ----
    @Transactional(readOnly = true)
    public Page<FornecedorProdutoResponse> listarProdutos(Long fornecedorId, Pageable pageable) {
        obter(fornecedorId);
        return produtoRepository.findByFornecedorIdAndStatus(fornecedorId, StatusRegistro.ATIVO, pageable)
                .map(FornecedorService::paraProdutoResponse);
    }

    @Transactional
    public FornecedorProdutoResponse adicionarProduto(Long fornecedorId, FornecedorProdutoRequest request) {
        Fornecedor fornecedor = obter(fornecedorId);
        Ingrediente ingrediente = ingredienteService.obter(request.ingredienteId());
        FornecedorProduto produto = produtoRepository
                .findByFornecedorIdAndIngredienteId(fornecedorId, request.ingredienteId())
                .orElseGet(FornecedorProduto::new);
        if (produto.getId() != null && produto.getStatus() == StatusRegistro.ATIVO) {
            throw NegocioException.conflito("Este ingrediente já está no catálogo do fornecedor; use PUT para atualizar o preço");
        }
        produto.setFornecedor(fornecedor);
        produto.setIngrediente(ingrediente);
        produto.setPreco(request.preco());
        produto.setUnidadeVenda(request.unidadeVenda());
        produto.setStatus(StatusRegistro.ATIVO);
        produtoRepository.save(produto);
        registrarHistorico(fornecedor, ingrediente, request.preco(), request.unidadeVenda(), "CATALOGO");
        return paraProdutoResponse(produto);
    }

    @Transactional
    public FornecedorProdutoResponse atualizarProduto(Long fornecedorId, Long produtoId, FornecedorProdutoRequest request) {
        FornecedorProduto produto = obterProduto(fornecedorId, produtoId);
        Ingrediente ingrediente = ingredienteService.obter(request.ingredienteId());
        boolean precoMudou = produto.getPreco().compareTo(request.preco()) != 0;
        produto.setIngrediente(ingrediente);
        produto.setPreco(request.preco());
        produto.setUnidadeVenda(request.unidadeVenda());
        if (request.status() != null) produto.setStatus(request.status());
        produtoRepository.save(produto);
        if (precoMudou) {
            registrarHistorico(produto.getFornecedor(), ingrediente, request.preco(), request.unidadeVenda(), "CATALOGO");
        }
        return paraProdutoResponse(produto);
    }

    @Transactional
    public void removerProduto(Long fornecedorId, Long produtoId) {
        FornecedorProduto produto = obterProduto(fornecedorId, produtoId);
        produto.setStatus(StatusRegistro.INATIVO);
        produtoRepository.save(produto);
    }

    // ---- Cotação e histórico ----
    @Transactional(readOnly = true)
    public Page<FornecedorProdutoResponse> cotacao(Long ingredienteId, Pageable pageable) {
        ingredienteService.obter(ingredienteId);
        return produtoRepository.cotacao(ingredienteId, pageable).map(FornecedorService::paraProdutoResponse);
    }

    @Transactional(readOnly = true)
    public Page<HistoricoPrecoResponse> historicoPorFornecedor(Long fornecedorId, Pageable pageable) {
        obter(fornecedorId);
        return historicoRepository.findByFornecedorIdOrderByCreatedAtDesc(fornecedorId, pageable)
                .map(FornecedorService::paraHistoricoResponse);
    }

    @Transactional(readOnly = true)
    public Page<HistoricoPrecoResponse> historicoPorIngrediente(Long ingredienteId, Pageable pageable) {
        ingredienteService.obter(ingredienteId);
        return historicoRepository.findByIngredienteIdOrderByCreatedAtDesc(ingredienteId, pageable)
                .map(FornecedorService::paraHistoricoResponse);
    }

    public void registrarHistorico(Fornecedor fornecedor, Ingrediente ingrediente,
                                   java.math.BigDecimal preco, Unidade unidade, String origem) {
        FornecedorProdutoHistorico h = new FornecedorProdutoHistorico();
        h.setFornecedor(fornecedor);
        h.setIngrediente(ingrediente);
        h.setPreco(preco);
        h.setUnidadeVenda(unidade);
        h.setOrigem(origem);
        historicoRepository.save(h);
    }

    public Fornecedor obter(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> NegocioException.naoEncontrado("Fornecedor", id));
    }

    private FornecedorProduto obterProduto(Long fornecedorId, Long produtoId) {
        FornecedorProduto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> NegocioException.naoEncontrado("Produto do fornecedor", produtoId));
        if (!produto.getFornecedor().getId().equals(fornecedorId)) {
            throw NegocioException.naoEncontrado("Produto do fornecedor", produtoId);
        }
        return produto;
    }

    private void aplicar(Fornecedor f, FornecedorRequest r, String cnpj) {
        f.setRazaoSocial(r.razaoSocial().trim());
        f.setCnpj(cnpj);
        f.setTelefone(r.telefone());
        f.setEmail(r.email());
        f.setCategoriasProdutos(r.categoriasProdutos());
        if (r.status() != null) f.setStatus(r.status());
    }

    public static FornecedorResponse paraResponse(Fornecedor f) {
        return new FornecedorResponse(f.getId(), f.getRazaoSocial(), f.getCnpj(), f.getTelefone(), f.getEmail(),
                f.getCategoriasProdutos(), f.getStatus(), f.getCreatedAt());
    }

    public static FornecedorProdutoResponse paraProdutoResponse(FornecedorProduto p) {
        return new FornecedorProdutoResponse(p.getId(), p.getFornecedor().getId(), p.getFornecedor().getRazaoSocial(),
                p.getIngrediente().getId(), p.getIngrediente().getNome(), p.getPreco(), p.getUnidadeVenda(),
                p.getStatus(), p.getUpdatedAt());
    }

    public static HistoricoPrecoResponse paraHistoricoResponse(FornecedorProdutoHistorico h) {
        return new HistoricoPrecoResponse(h.getId(), h.getFornecedor().getId(), h.getFornecedor().getRazaoSocial(),
                h.getIngrediente().getId(), h.getIngrediente().getNome(), h.getPreco(), h.getUnidadeVenda(),
                h.getOrigem(), h.getCreatedAt());
    }
}
