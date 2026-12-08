package br.com.comandadigital.controller;

import br.com.comandadigital.dto.EstoqueDTOs.MovimentacaoRequest;
import br.com.comandadigital.dto.EstoqueDTOs.MovimentacaoResponse;
import br.com.comandadigital.dto.EstoqueDTOs.SaldoEstoqueResponse;
import br.com.comandadigital.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/estoque")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) { this.service = service; }

    @GetMapping("/saldo")
    public Page<SaldoEstoqueResponse> saldo(@PageableDefault(size = 50) Pageable pageable) {
        return service.saldos(pageable);
    }

    @GetMapping("/alertas")
    public Page<SaldoEstoqueResponse> alertas(@PageableDefault(size = 50) Pageable pageable) {
        return service.alertas(pageable);
    }

    @GetMapping("/movimentacoes")
    public Page<MovimentacaoResponse> movimentacoes(
            @RequestParam(required = false) Long ingredienteId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.movimentacoes(ingredienteId, pageable);
    }

    /** Entrada manual (COMPRA/AJUSTE) ou saída manual de perda (DESPERDICIO/VENCIMENTO/QUEBRA/USO_INTERNO/AJUSTE). */
    @PostMapping("/movimentacao")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse movimentacao(@Valid @RequestBody MovimentacaoRequest request) {
        return service.registrarManual(request);
    }
}
