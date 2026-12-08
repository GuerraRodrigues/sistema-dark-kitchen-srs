package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fornecedor_produto_historico")
public class FornecedorProdutoHistorico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;
    @Column(nullable = false, precision = 12, scale = 4) private BigDecimal preco;
    @Enumerated(EnumType.STRING) @Column(name = "unidade_venda", length = 10) private Unidade unidadeVenda;
    @Column(length = 60) private String origem;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Fornecedor getFornecedor() { return fornecedor; } public void setFornecedor(Fornecedor v) { fornecedor = v; }
    public Ingrediente getIngrediente() { return ingrediente; } public void setIngrediente(Ingrediente v) { ingrediente = v; }
    public BigDecimal getPreco() { return preco; } public void setPreco(BigDecimal v) { preco = v; }
    public Unidade getUnidadeVenda() { return unidadeVenda; } public void setUnidadeVenda(Unidade v) { unidadeVenda = v; }
    public String getOrigem() { return origem; } public void setOrigem(String v) { origem = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
