package br.com.comandadigital.service;

import br.com.comandadigital.model.FichaTecnica;
import br.com.comandadigital.model.FichaTecnicaItem;
import br.com.comandadigital.model.Ingrediente;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FichaTecnicaServiceTest {

    private FichaTecnicaItem item(String qtd, String fator, String custoUnitario) {
        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setCustoUnitario(new BigDecimal(custoUnitario));
        FichaTecnicaItem item = new FichaTecnicaItem();
        item.setIngrediente(ingrediente);
        item.setQuantidade(new BigDecimal(qtd));
        item.setFatorCorrecao(new BigDecimal(fator));
        return item;
    }

    @Test
    void calculaCustoComFatorDeCorrecaoERendimento() {
        FichaTecnica ficha = new FichaTecnica();
        ficha.setRendimento(2);
        ficha.getItens().add(item("180", "1.00", "0.045"));  // 8.10
        ficha.getItens().add(item("30", "1.40", "0.012"));   // 0.504
        assertEquals(0, new BigDecimal("4.3020").compareTo(FichaTecnicaService.calcularCusto(ficha)));
    }

    @Test
    void calculaFoodCostEClassificacao() {
        BigDecimal foodCost = FichaTecnicaService.calcularFoodCost(new BigDecimal("15.30"), new BigDecimal("39.90"));
        assertEquals(0, new BigDecimal("38.35").compareTo(foodCost));
        assertEquals("VERMELHO", FichaTecnicaService.classificar(foodCost));
        assertEquals("VERDE", FichaTecnicaService.classificar(new BigDecimal("30")));
        assertEquals("AMARELO", FichaTecnicaService.classificar(new BigDecimal("35")));
    }
}
