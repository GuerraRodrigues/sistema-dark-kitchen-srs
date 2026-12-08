package br.com.comandadigital.service;

import br.com.comandadigital.dto.CardapioDTOs.CategoriaRequest;
import br.com.comandadigital.dto.CardapioDTOs.CategoriaResponse;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Categoria;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.repository.CategoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public Page<CategoriaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(CategoriaService::paraResponse);
    }

    @Transactional(readOnly = true)
    public Page<CategoriaResponse> listarAtivas(Pageable pageable) {
        return repository.findByStatus(StatusRegistro.ATIVO, pageable).map(CategoriaService::paraResponse);
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        Categoria c = new Categoria();
        aplicar(c, request);
        return paraResponse(repository.save(c));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        Categoria c = obter(id);
        aplicar(c, request);
        return paraResponse(repository.save(c));
    }

    @Transactional
    public void desativar(Long id) {
        Categoria c = obter(id);
        c.setStatus(StatusRegistro.INATIVO);
        repository.save(c);
    }

    public Categoria obter(Long id) {
        return repository.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Categoria", id));
    }

    private void aplicar(Categoria c, CategoriaRequest r) {
        c.setNome(r.nome().trim());
        c.setDescricao(r.descricao());
        c.setOrdem(r.ordem() == null ? 0 : r.ordem());
        if (r.status() != null) c.setStatus(r.status());
    }

    public static CategoriaResponse paraResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getDescricao(), c.getOrdem(),
                c.getStatus(), c.getCreatedAt());
    }
}
