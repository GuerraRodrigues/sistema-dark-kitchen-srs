package br.com.comandadigital.service;

import br.com.comandadigital.dto.EstoqueDTOs.IngredienteRequest;
import br.com.comandadigital.dto.EstoqueDTOs.IngredienteResponse;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Ingrediente;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.repository.IngredienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IngredienteService {

    private final IngredienteRepository repository;

    public IngredienteService(IngredienteRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public Page<IngredienteResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(IngredienteService::paraResponse);
    }

    @Transactional(readOnly = true)
    public IngredienteResponse buscar(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public IngredienteResponse criar(IngredienteRequest request) {
        validarSkuUnico(request.sku(), null);
        Ingrediente i = new Ingrediente();
        aplicar(i, request);
        return paraResponse(repository.save(i));
    }

    @Transactional
    public IngredienteResponse atualizar(Long id, IngredienteRequest request) {
        Ingrediente i = obter(id);
        validarSkuUnico(request.sku(), i.getSku());
        aplicar(i, request);
        return paraResponse(repository.save(i));
    }

    @Transactional
    public void desativar(Long id) {
        Ingrediente i = obter(id);
        i.setStatus(StatusRegistro.INATIVO);
        repository.save(i);
    }

    public Ingrediente obter(Long id) {
        return repository.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Ingrediente", id));
    }

    private void validarSkuUnico(String sku, String skuAtual) {
        if (sku != null && !sku.isBlank() && !sku.equalsIgnoreCase(skuAtual)
                && repository.existsBySkuIgnoreCase(sku.trim())) {
            throw NegocioException.conflito("Já existe ingrediente com este SKU");
        }
    }

    private void aplicar(Ingrediente i, IngredienteRequest r) {
        i.setNome(r.nome().trim());
        i.setSku(r.sku() == null || r.sku().isBlank() ? null : r.sku().trim());
        i.setUnidadePadrao(r.unidadePadrao());
        i.setEstoqueMinimo(r.estoqueMinimo());
        i.setCustoUnitario(r.custoUnitario());
        if (r.status() != null) i.setStatus(r.status());
    }

    public static IngredienteResponse paraResponse(Ingrediente i) {
        return new IngredienteResponse(i.getId(), i.getNome(), i.getSku(), i.getUnidadePadrao(),
                i.getEstoqueMinimo(), i.getCustoUnitario(), i.getStatus(), i.getCreatedAt());
    }
}
