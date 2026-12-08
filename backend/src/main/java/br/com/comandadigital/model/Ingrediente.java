package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ingrediente")
public class Ingrediente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String nome;
    @Column(unique = true, length = 60) private String sku;
    @Enumerated(EnumType.STRING) @Column(name = "unidade_padrao", nullable = false, length = 10) private Unidade unidadePadrao;
    @Column(name = "estoque_minimo", nullable = false, precision = 14, scale = 3) private BigDecimal estoqueMinimo = BigDecimal.ZERO;
    @Column(name = "custo_unitario", nullable = false, precision = 12, scale = 4) private BigDecimal custoUnitario = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusRegistro status = StatusRegistro.ATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getNome() { return nome; } public void setNome(String v) { nome = v; }
    public String getSku() { return sku; } public void setSku(String v) { sku = v; }
    public Unidade getUnidadePadrao() { return unidadePadrao; } public void setUnidadePadrao(Unidade v) { unidadePadrao = v; }
    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; } public void setEstoqueMinimo(BigDecimal v) { estoqueMinimo = v; }
    public BigDecimal getCustoUnitario() { return custoUnitario; } public void setCustoUnitario(BigDecimal v) { custoUnitario = v; }
    public StatusRegistro getStatus() { return status; } public void setStatus(StatusRegistro v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
