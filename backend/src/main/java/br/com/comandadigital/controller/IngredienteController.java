package br.com.comandadigital.controller;

import br.com.comandadigital.service.IngredienteService;
import br.com.comandadigital.dto.EstoqueDTOs.IngredienteRequest;
import br.com.comandadigital.dto.EstoqueDTOs.IngredienteResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/ingredientes")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class IngredienteController {

    private final IngredienteService service;

    public IngredienteController(IngredienteService service) { this.service = service; }

    @GetMapping
    public Page<IngredienteResponse> listar(@PageableDefault(size = 20) Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    public IngredienteResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredienteResponse criar(@Valid @RequestBody IngredienteRequest request) { return service.criar(request); }

    @PutMapping("/{id}")
    public IngredienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody IngredienteRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.desativar(id); }

}
