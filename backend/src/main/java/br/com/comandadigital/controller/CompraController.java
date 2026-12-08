package br.com.comandadigital.controller;

import br.com.comandadigital.dto.CompraDTOs.*;
import br.com.comandadigital.model.StatusCompra;
import br.com.comandadigital.service.CompraService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/compras")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) { this.service = service; }

    @GetMapping
    public Page<CompraResponse> listar(@RequestParam(required = false) StatusCompra status,
                                       @RequestParam(required = false) Long fornecedorId,
                                       @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(status, fornecedorId, pageable);
    }

    @GetMapping("/{id}")
    public CompraResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompraResponse criar(@Valid @RequestBody CompraRequest request) { return service.criar(request); }

    @PutMapping("/{id}")
    public CompraResponse atualizar(@PathVariable Long id, @Valid @RequestBody CompraRequest request) {
        return service.atualizar(id, request);
    }

    @PatchMapping("/{id}/status")
    public CompraResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody CompraStatusRequest request) {
        return service.alterarStatus(id, request.status());
    }

    @PostMapping("/{id}/receber")
    public CompraResponse receber(@PathVariable Long id) { return service.receber(id); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.cancelar(id); }
}
