package br.com.comandadigital.service;

import br.com.comandadigital.dto.CardapioDTOs.CustoPratoResponse;
import br.com.comandadigital.dto.FichaTecnicaDTOs.*;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.FichaTecnicaRepository;
import br.com.comandadigital.repository.IngredienteRepository;
import br.com.comandadigital.repository.PratoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Ficha técnica e custo do prato (RF-011/RF-012/RF-013).
 * custo = SUM(quantidade x fator_correcao x custo_unitario) / rendimento.
 * Food cost > 35% gera alerta no response, sem bloquear (RN02).
 */
@Service
public class FichaTecnicaService {

    public static final BigDecimal LIMITE_FOOD_COST = new BigDecimal("35");

    private final FichaTecnicaRepository fichaRepository;
    private final PratoRepository pratoRepository;
    private final IngredienteRepository ingredienteRepository;

    public FichaTecnicaService(FichaTecnicaRepository fichaRepository, PratoRepository pratoRepository,
                               IngredienteRepository ingredienteRepository) {
        this.fichaRepository = fichaRepository;
        this.pratoRepository = pratoRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    @Transactional(readOnly = true)
    public FichaTecnicaResponse buscarPorPrato(Long pratoId) {
        obterPrato(pratoId);
        FichaTecnica ficha = fichaRepository.buscarComItens(pratoId)
                .orElseThrow(() -> NegocioException.naoEncontrado("Ficha técnica do prato", pratoId));
        return paraResponse(ficha);
    }

    @Transactional
    public FichaTecnicaResponse criar(Long pratoId, FichaTecnicaRequest request) {
        Prato prato = obterPrato(pratoId);
        if (fichaRepository.existsByPratoId(pratoId)) {
            throw NegocioException.conflito("Este prato já possui ficha técnica; use PUT para atualizar");
        }
        FichaTecnica ficha = new FichaTecnica();
        ficha.setPrato(prato);
        aplicar(ficha, request);
        return paraResponse(fichaRepository.save(ficha));
    }

    @Transactional
    public FichaTecnicaResponse atualizar(Long pratoId, FichaTecnicaRequest request) {
        obterPrato(pratoId);
        FichaTecnica ficha = fichaRepository.buscarComItens(pratoId)
                .orElseThrow(() -> NegocioException.naoEncontrado("Ficha técnica do prato", pratoId));
        aplicar(ficha, request);
        return paraResponse(fichaRepository.save(ficha));
    }

    @Transactional(readOnly = true)
    public CustoPratoResponse custoDoPrato(Long pratoId) {
        Prato prato = obterPrato(pratoId);
        FichaTecnica ficha = fichaRepository.buscarComItens(pratoId).orElse(null);
        BigDecimal custo = ficha == null ? BigDecimal.ZERO : calcularCusto(ficha);
        BigDecimal foodCost = calcularFoodCost(custo, prato.getPrecoVenda());
        boolean alerta = foodCost.compareTo(LIMITE_FOOD_COST) > 0;
        return new CustoPratoResponse(prato.getId(), prato.getNome(), prato.getPrecoVenda(), custo, foodCost,
                classificar(foodCost), alerta,
                alerta ? "Food cost acima de 35%: revise preço ou ficha técnica" : null);
    }

    public boolean pratoTemFichaComItens(Long pratoId) {
        return fichaRepository.buscarComItens(pratoId).map(f -> !f.getItens().isEmpty()).orElse(false);
    }

    public static BigDecimal calcularCusto(FichaTecnica ficha) {
        BigDecimal total = ficha.getItens().stream()
                .map(i -> i.getQuantidade().multiply(i.getFatorCorrecao())
                        .multiply(i.getIngrediente().getCustoUnitario()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int rendimento = ficha.getRendimento() == null || ficha.getRendimento() < 1 ? 1 : ficha.getRendimento();
        return total.divide(BigDecimal.valueOf(rendimento), 4, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcularFoodCost(BigDecimal custo, BigDecimal precoVenda) {
        if (precoVenda == null || precoVenda.signum() == 0) return BigDecimal.ZERO;
        return custo.multiply(BigDecimal.valueOf(100)).divide(precoVenda, 2, RoundingMode.HALF_UP);
    }

    public static String classificar(BigDecimal foodCost) {
        if (foodCost.compareTo(new BigDecimal("30")) <= 0) return "VERDE";
        if (foodCost.compareTo(LIMITE_FOOD_COST) <= 0) return "AMARELO";
        return "VERMELHO";
    }

    private void aplicar(FichaTecnica ficha, FichaTecnicaRequest request) {
        ficha.setRendimento(request.rendimento());
        ficha.setModoPreparo(request.modoPreparo());
        ficha.getItens().clear();
        for (FichaItemRequest itemReq : request.itens()) {
            Ingrediente ingrediente = ingredienteRepository.findById(itemReq.ingredienteId())
                    .orElseThrow(() -> NegocioException.naoEncontrado("Ingrediente", itemReq.ingredienteId()));
            FichaTecnicaItem item = new FichaTecnicaItem();
            item.setFichaTecnica(ficha);
            item.setIngrediente(ingrediente);
            item.setQuantidade(itemReq.quantidade());
            item.setUnidade(itemReq.unidade());
            item.setFatorCorrecao(itemReq.fatorCorrecao());
            ficha.getItens().add(item);
        }
    }

    private Prato obterPrato(Long pratoId) {
        return pratoRepository.findById(pratoId)
                .orElseThrow(() -> NegocioException.naoEncontrado("Prato", pratoId));
    }

    private FichaTecnicaResponse paraResponse(FichaTecnica ficha) {
        BigDecimal custo = calcularCusto(ficha);
        BigDecimal preco = ficha.getPrato().getPrecoVenda();
        BigDecimal foodCost = calcularFoodCost(custo, preco);
        boolean alerta = foodCost.compareTo(LIMITE_FOOD_COST) > 0;
        List<FichaItemResponse> itens = ficha.getItens().stream().map(i -> new FichaItemResponse(
                i.getId(), i.getIngrediente().getId(), i.getIngrediente().getNome(), i.getQuantidade(),
                i.getUnidade(), i.getFatorCorrecao(), i.getIngrediente().getCustoUnitario(),
                i.getQuantidade().multiply(i.getFatorCorrecao()).multiply(i.getIngrediente().getCustoUnitario())
                        .setScale(4, RoundingMode.HALF_UP))).toList();
        return new FichaTecnicaResponse(ficha.getId(), ficha.getPrato().getId(), ficha.getPrato().getNome(),
                ficha.getRendimento(), ficha.getModoPreparo(), itens, custo, preco, foodCost, alerta,
                alerta ? "Food cost acima de 35%: revise preço ou ficha técnica" : null);
    }
}
