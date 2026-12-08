package br.com.comandadigital.dto;

import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.model.Unidade;
import br.com.comandadigital.validation.CnpjValido;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class FornecedorDTOs {
    private FornecedorDTOs() {}

    public record FornecedorRequest(
            @NotBlank(message = "razaoSocial é obrigatória") @Size(max = 160) String razaoSocial,
            @NotBlank(message = "cnpj é obrigatório") @CnpjValido String cnpj,
            @Size(max = 30) String telefone,
            @Email(message = "email inválido") @Size(max = 160) String email,
            @Size(max = 255) String categoriasProdutos,
            StatusRegistro status) {}

    public record FornecedorResponse(Long id, String razaoSocial, String cnpj, String telefone, String email,
                                     String categoriasProdutos, StatusRegistro status, LocalDateTime createdAt) {}

    public record FornecedorProdutoRequest(
            @NotNull(message = "ingredienteId é obrigatório") Long ingredienteId,
            @NotNull(message = "preco é obrigatório") @DecimalMin(value = "0", message = "preco não pode ser negativo") BigDecimal preco,
            @NotNull(message = "unidadeVenda é obrigatória") Unidade unidadeVenda,
            StatusRegistro status) {}

    public record FornecedorProdutoResponse(Long id, Long fornecedorId, String fornecedorRazaoSocial,
                                            Long ingredienteId, String ingredienteNome, BigDecimal preco,
                                            Unidade unidadeVenda, StatusRegistro status, LocalDateTime updatedAt) {}

    public record HistoricoPrecoResponse(Long id, Long fornecedorId, String fornecedorRazaoSocial,
                                         Long ingredienteId, String ingredienteNome, BigDecimal preco,
                                         Unidade unidadeVenda, String origem, LocalDateTime createdAt) {}
}
