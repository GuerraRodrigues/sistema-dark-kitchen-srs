package br.com.comandadigital.dto;

import br.com.comandadigital.model.Unidade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public final class FichaTecnicaDTOs {
    private FichaTecnicaDTOs() {}

    public record FichaItemRequest(
            @NotNull(message = "ingredienteId é obrigatório") Long ingredienteId,
            @NotNull(message = "quantidade é obrigatória") @DecimalMin(value = "0.001", message = "quantidade deve ser positiva") BigDecimal quantidade,
            @NotNull(message = "unidade é obrigatória") Unidade unidade,
            @NotNull(message = "fatorCorrecao é obrigatório") @DecimalMin(value = "1.0", message = "fatorCorrecao deve ser maior ou igual a 1.0") BigDecimal fatorCorrecao) {}

    public record FichaTecnicaRequest(
            @NotNull(message = "rendimento é obrigatório") @Min(value = 1, message = "rendimento deve ser ao menos 1") Integer rendimento,
            @Size(max = 5000) String modoPreparo,
            @NotEmpty(message = "a ficha técnica precisa de ao menos 1 ingrediente") @Valid List<FichaItemRequest> itens) {}

    public record FichaItemResponse(Long id, Long ingredienteId, String ingredienteNome, BigDecimal quantidade,
                                    Unidade unidade, BigDecimal fatorCorrecao, BigDecimal custoUnitarioIngrediente,
                                    BigDecimal custoItem) {}

    public record FichaTecnicaResponse(Long id, Long pratoId, String pratoNome, Integer rendimento, String modoPreparo,
                                       List<FichaItemResponse> itens, BigDecimal custo, BigDecimal precoVenda,
                                       BigDecimal foodCostPercentual, boolean alertaFoodCost, String aviso) {}
}
