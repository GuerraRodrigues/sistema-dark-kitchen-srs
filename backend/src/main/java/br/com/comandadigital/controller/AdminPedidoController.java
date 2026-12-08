package br.com.comandadigital.controller;

import br.com.comandadigital.dto.PedidoDTOs.*;
import br.com.comandadigital.model.CanalPedido;
import br.com.comandadigital.model.StatusPedido;
import br.com.comandadigital.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** Fila da cozinha/admin. COZINHEIRO vê pedidos e só move CONFIRMADO->EM_PREPARO->PRONTO (service). */
@RestController
@RequestMapping("/api/admin/pedidos")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
public class AdminPedidoController {

    private final PedidoService service;

    public AdminPedidoController(PedidoService service) { this.service = service; }

    @GetMapping
    public Page<PedidoResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) StatusPedido status,
            @RequestParam(required = false) CanalPedido canal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listarAdmin(dataInicio, dataFim, status, canal, pageable);
    }

    @GetMapping("/{id}")
    public PedidoResponse detalhe(@PathVariable Long id) {
        return service.buscarAdmin(id);
    }

    @PatchMapping("/{id}/status")
    public PedidoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody PedidoStatusRequest request) {
        return service.alterarStatus(id, request.status());
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public PedidoResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest request) {
        return service.cancelarAdmin(id, request.motivo());
    }
}
