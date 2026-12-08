package br.com.comandadigital.service;

import br.com.comandadigital.dto.CardapioDTOs.PratoRequest;
import br.com.comandadigital.dto.CardapioDTOs.PratoResponse;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Categoria;
import br.com.comandadigital.model.Prato;
import br.com.comandadigital.model.StatusPrato;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.repository.PratoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cardápio público (só ATIVO, RN09) e CRUD admin de pratos. ATIVO exige ficha técnica (RN01). */
@Service
public class PratoService {

    private final PratoRepository repository;
    private final CategoriaService categoriaService;
    private final FichaTecnicaService fichaService;

    public PratoService(PratoRepository repository, CategoriaService categoriaService,
                        FichaTecnicaService fichaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
        this.fichaService = fichaService;
    }

    @Transactional(readOnly = true)
    public Page<PratoResponse> cardapio(Long categoriaId, Pageable pageable) {
        return repository.buscarCardapio(StatusPrato.ATIVO, categoriaId, pageable).map(PratoService::paraResponse);
    }

    @Transactional(readOnly = true)
    public PratoResponse detalheCardapio(Long id) {
        Prato prato = obter(id);
        if (prato.getStatus() != StatusPrato.ATIVO || prato.getCategoria().getStatus() != StatusRegistro.ATIVO) {
            throw NegocioException.naoEncontrado("Prato", id);
        }
        return paraResponse(prato);
    }

    @Transactional(readOnly = true)
    public Page<PratoResponse> listarAdmin(Pageable pageable) {
        return repository.findAll(pageable).map(PratoService::paraResponse);
    }

    @Transactional(readOnly = true)
    public PratoResponse buscarAdmin(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public PratoResponse criar(PratoRequest request) {
        Prato prato = new Prato();
        aplicar(prato, request);
        validarAtivoComFicha(prato);
        return paraResponse(repository.save(prato));
    }

    @Transactional
    public PratoResponse atualizar(Long id, PratoRequest request) {
        Prato prato = obter(id);
        aplicar(prato, request);
        validarAtivoComFicha(prato);
        return paraResponse(repository.save(prato));
    }

    @Transactional
    public void desativar(Long id) {
        Prato prato = obter(id);
        prato.setStatus(StatusPrato.INATIVO);
        repository.save(prato);
    }

    public Prato obter(Long id) {
        return repository.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Prato", id));
    }

    private void validarAtivoComFicha(Prato prato) {
        if (prato.getStatus() == StatusPrato.ATIVO
                && (prato.getId() == null || !fichaService.pratoTemFichaComItens(prato.getId()))) {
            throw NegocioException.regra(
                    "Prato só pode ficar ATIVO com ficha técnica de ao menos 1 ingrediente (crie como INATIVO, monte a ficha e ative)");
        }
    }

    private void aplicar(Prato prato, PratoRequest r) {
        Categoria categoria = categoriaService.obter(r.categoriaId());
        prato.setCategoria(categoria);
        prato.setNome(r.nome().trim());
        prato.setDescricao(r.descricao());
        prato.setFotoUrl(r.fotoUrl());
        prato.setPrecoVenda(r.precoVenda());
        prato.setTempoPreparoMin(r.tempoPreparoMin());
        prato.setStatus(r.status() == null ? StatusPrato.INATIVO : r.status());
    }

    public static PratoResponse paraResponse(Prato p) {
        return new PratoResponse(p.getId(), p.getCategoria().getId(), p.getCategoria().getNome(), p.getNome(),
                p.getDescricao(), p.getFotoUrl(), p.getPrecoVenda(), p.getTempoPreparoMin(),
                p.getStatus(), p.getCreatedAt());
    }
}
