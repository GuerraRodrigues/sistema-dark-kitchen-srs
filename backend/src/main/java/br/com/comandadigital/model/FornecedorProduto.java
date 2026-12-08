package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fornecedor_produto", uniqueConstraints = @UniqueConstraint(columnNames = {"fornecedor_id", "ingrediente_id"}))
public class FornecedorProduto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;
    @Column(nullable = false, precision = 12, scale = 4) private BigDecimal preco;
    @Enumerated(EnumType.STRING) @Column(name = "unidade_venda", nullable = false, length = 10) private Unidade unidadeVenda;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusRegistro status = StatusRegistro.ATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Fornecedor getFornecedor() { return fornecedor; } public void setFornecedor(Fornecedor v) { fornecedor = v; }
    public Ingrediente getIngrediente() { return ingrediente; } public void setIngrediente(Ingrediente v) { ingrediente = v; }
    public BigDecimal getPreco() { return preco; } public void setPreco(BigDecimal v) { preco = v; }
    public Unidade getUnidadeVenda() { return unidadeVenda; } public void setUnidadeVenda(Unidade v) { unidadeVenda = v; }
    public StatusRegistro getStatus() { return status; } public void setStatus(StatusRegistro v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
