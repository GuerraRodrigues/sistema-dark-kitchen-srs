package br.com.comandadigital.controller;

import br.com.comandadigital.dto.CardapioDTOs.CustoPratoResponse;
import br.com.comandadigital.dto.CardapioDTOs.PratoRequest;
import br.com.comandadigital.dto.CardapioDTOs.PratoResponse;
import br.com.comandadigital.dto.FichaTecnicaDTOs.FichaTecnicaRequest;
import br.com.comandadigital.dto.FichaTecnicaDTOs.FichaTecnicaResponse;
import br.com.comandadigital.service.FichaTecnicaService;
import br.com.comandadigital.service.PratoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/pratos")
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class PratoController {

    private final PratoService pratoService;
    private final FichaTecnicaService fichaService;

    public PratoController(PratoService pratoService, FichaTecnicaService fichaService) {
        this.pratoService = pratoService;
        this.fichaService = fichaService;
    }

    @GetMapping
    public Page<PratoResponse> listar(@PageableDefault(size = 20) Pageable pageable) {
        return pratoService.listarAdmin(pageable);
    }

    @GetMapping("/{id}")
    public PratoResponse buscar(@PathVariable Long id) { return pratoService.buscarAdmin(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PratoResponse criar(@Valid @RequestBody PratoRequest request) { return pratoService.criar(request); }

    @PutMapping("/{id}")
    public PratoResponse atualizar(@PathVariable Long id, @Valid @RequestBody PratoRequest request) {
        return pratoService.atualizar(id, request);
    }

    /** Upload de foto do prato (JPEG/PNG/WebP, até 5 MB); guardada no banco. */
    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PratoResponse enviarFoto(@PathVariable Long id, @RequestParam("arquivo") MultipartFile arquivo) {
        return pratoService.salvarFoto(id, arquivo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { pratoService.desativar(id); }

    @GetMapping("/{id}/custo")
    public CustoPratoResponse custo(@PathVariable Long id) { return fichaService.custoDoPrato(id); }

    @GetMapping("/{id}/ficha")
    public FichaTecnicaResponse ficha(@PathVariable Long id) { return fichaService.buscarPorPrato(id); }

    @PostMapping("/{id}/ficha")
    @ResponseStatus(HttpStatus.CREATED)
    public FichaTecnicaResponse criarFicha(@PathVariable Long id, @Valid @RequestBody FichaTecnicaRequest request) {
        return fichaService.criar(id, request);
    }

    @PutMapping("/{id}/ficha")
    public FichaTecnicaResponse atualizarFicha(@PathVariable Long id, @Valid @RequestBody FichaTecnicaRequest request) {
        return fichaService.atualizar(id, request);
    }
}
