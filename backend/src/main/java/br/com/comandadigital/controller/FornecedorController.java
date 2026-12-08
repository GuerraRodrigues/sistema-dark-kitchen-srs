package br.com.comandadigital.controller;

import br.com.comandadigital.dto.FornecedorDTOs.*;
import br.com.comandadigital.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Fornecedores + catálogo. COZINHEIRO não acessa (RF-043). */
@RestController
@RequestMapping("/api/admin/fornecedores")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class FornecedorController {

    private final FornecedorService service;

    public FornecedorController(FornecedorService service) { this.service = service; }

    @GetMapping
    public Page<FornecedorResponse> listar(@PageableDefault(size = 20) Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    public FornecedorResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse criar(@Valid @RequestBody FornecedorRequest request) { return service.criar(request); }

    @PutMapping("/{id}")
    public FornecedorResponse atualizar(@PathVariable Long id, @Valid @RequestBody FornecedorRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.desativar(id); }

    @GetMapping("/{id}/produtos")
    public Page<FornecedorProdutoResponse> produtos(@PathVariable Long id,
                                                    @PageableDefault(size = 50) Pageable pageable) {
        return service.listarProdutos(id, pageable);
    }

    @PostMapping("/{id}/produtos")
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorProdutoResponse adicionarProduto(@PathVariable Long id,
                                                      @Valid @RequestBody FornecedorProdutoRequest request) {
        return service.adicionarProduto(id, request);
    }

    @PutMapping("/{id}/produtos/{produtoId}")
    public FornecedorProdutoResponse atualizarProduto(@PathVariable Long id, @PathVariable Long produtoId,
                                                      @Valid @RequestBody FornecedorProdutoRequest request) {
        return service.atualizarProduto(id, produtoId, request);
    }

    @DeleteMapping("/{id}/produtos/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerProduto(@PathVariable Long id, @PathVariable Long produtoId) {
        service.removerProduto(id, produtoId);
    }

    @GetMapping("/{id}/historico-precos")
    public Page<HistoricoPrecoResponse> historicoPrecos(@PathVariable Long id,
                                                        @PageableDefault(size = 20) Pageable pageable) {
        return service.historicoPorFornecedor(id, pageable);
    }
}
