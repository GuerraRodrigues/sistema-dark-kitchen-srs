package br.com.comandadigital.controller;

import br.com.comandadigital.dto.FornecedorDTOs.FornecedorProdutoResponse;
import br.com.comandadigital.dto.FornecedorDTOs.HistoricoPrecoResponse;
import br.com.comandadigital.service.FornecedorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cotacao")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class CotacaoController {

    private final FornecedorService service;

    public CotacaoController(FornecedorService service) { this.service = service; }

    /** Fornecedores que vendem o ingrediente, do mais barato ao mais caro (RF-023). */
    @GetMapping("/{ingredienteId}")
    public Page<FornecedorProdutoResponse> cotacao(@PathVariable Long ingredienteId,
                                                   @PageableDefault(size = 50) Pageable pageable) {
        return service.cotacao(ingredienteId, pageable);
    }

    @GetMapping("/{ingredienteId}/historico-precos")
    public Page<HistoricoPrecoResponse> historicoPrecos(@PathVariable Long ingredienteId,
                                                       @PageableDefault(size = 20) Pageable pageable) {
        return service.historicoPorIngrediente(ingredienteId, pageable);
    }
}
