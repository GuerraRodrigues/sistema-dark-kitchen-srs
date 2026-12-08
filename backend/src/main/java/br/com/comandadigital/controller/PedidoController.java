package br.com.comandadigital.controller;

import br.com.comandadigital.dto.PedidoDTOs.*;
import br.com.comandadigital.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Pedidos do cliente logado: ele só enxerga os próprios. */
@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasRole('CLIENTE')")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest request) {
        return service.criar(request);
    }

    @GetMapping("/meus")
    public Page<PedidoResponse> meus(@PageableDefault(size = 20) Pageable pageable) {
        return service.meusPedidos(pageable);
    }

    @GetMapping("/{id}")
    public PedidoResponse detalhe(@PathVariable Long id) {
        return service.buscarDoCliente(id);
    }

    @GetMapping("/{id}/status")
    public StatusPedidoResponse status(@PathVariable Long id) {
        return service.statusDoCliente(id);
    }

    @PatchMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest request) {
        return service.cancelarDoCliente(id, request.motivo());
    }
}
