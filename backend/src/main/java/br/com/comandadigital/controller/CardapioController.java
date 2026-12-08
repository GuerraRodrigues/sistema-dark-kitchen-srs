package br.com.comandadigital.controller;

import br.com.comandadigital.dto.CardapioDTOs.CategoriaResponse;
import br.com.comandadigital.dto.CardapioDTOs.PratoResponse;
import br.com.comandadigital.service.CategoriaService;
import br.com.comandadigital.service.PratoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

/** Cardápio público, sem login (RF-001/RF-002). Só pratos ATIVOS (RN09). */
@RestController
@RequestMapping("/api/cardapio")
public class CardapioController {

    private final PratoService pratoService;
    private final CategoriaService categoriaService;

    public CardapioController(PratoService pratoService, CategoriaService categoriaService) {
        this.pratoService = pratoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public Page<PratoResponse> listar(@RequestParam(required = false) Long categoriaId,
                                      @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return pratoService.cardapio(categoriaId, pageable);
    }

    @GetMapping("/categorias")
    public Page<CategoriaResponse> categorias(
            @PageableDefault(size = 50, sort = "ordem", direction = Sort.Direction.ASC) Pageable pageable) {
        return categoriaService.listarAtivas(pageable);
    }

    @GetMapping("/{id}")
    public PratoResponse detalhe(@PathVariable Long id) {
        return pratoService.detalheCardapio(id);
    }

    /** Foto enviada pelo painel (bytes no banco). URL versionada (?v=), cache longo. */
    @GetMapping("/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable Long id) {
        var foto = pratoService.buscarFoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(foto.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                .body(foto.dados());
    }
}
