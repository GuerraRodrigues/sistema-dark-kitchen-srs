package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prato")
public class Prato {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
    @Column(nullable = false, length = 120) private String nome;
    @Column(length = 500) private String descricao;
    @Column(name = "foto_url", length = 500) private String fotoUrl;
    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2) private BigDecimal precoVenda;
    @Column(name = "tempo_preparo_min") private Integer tempoPreparoMin;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusPrato status = StatusPrato.INATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; } public void setCategoria(Categoria v) { categoria = v; }
    public String getNome() { return nome; } public void setNome(String v) { nome = v; }
    public String getDescricao() { return descricao; } public void setDescricao(String v) { descricao = v; }
    public String getFotoUrl() { return fotoUrl; } public void setFotoUrl(String v) { fotoUrl = v; }
    public BigDecimal getPrecoVenda() { return precoVenda; } public void setPrecoVenda(BigDecimal v) { precoVenda = v; }
    public Integer getTempoPreparoMin() { return tempoPreparoMin; } public void setTempoPreparoMin(Integer v) { tempoPreparoMin = v; }
    public StatusPrato getStatus() { return status; } public void setStatus(StatusPrato v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
