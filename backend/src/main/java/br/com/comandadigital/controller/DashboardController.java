package br.com.comandadigital.controller;

import br.com.comandadigital.dto.DashboardDTOs.*;
import br.com.comandadigital.dto.EstoqueDTOs.SaldoEstoqueResponse;
import br.com.comandadigital.service.DashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) { this.service = service; }

    @GetMapping("/resumo")
    public ResumoDashboardResponse resumo() { return service.resumo(); }

    @GetMapping("/top-pratos")
    public List<TopPratoResponse> topPratos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "5") int limite) {
        return service.topPratos(dataInicio, dataFim, limite);
    }

    @GetMapping("/vendas-periodo")
    public VendasPeriodoResponse vendasPeriodo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return service.vendasPeriodo(dataInicio, dataFim);
    }

    @GetMapping("/alertas")
    public Page<SaldoEstoqueResponse> alertas(@PageableDefault(size = 50) Pageable pageable) {
        return service.alertas(pageable);
    }
}
