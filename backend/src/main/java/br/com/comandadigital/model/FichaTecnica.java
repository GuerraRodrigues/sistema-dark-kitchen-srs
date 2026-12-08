package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ficha_tecnica")
public class FichaTecnica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "prato_id", nullable = false, unique = true)
    private Prato prato;
    @Column(nullable = false) private Integer rendimento = 1;
    @Column(name = "modo_preparo", columnDefinition = "TEXT") private String modoPreparo;
    @OneToMany(mappedBy = "fichaTecnica", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FichaTecnicaItem> itens = new ArrayList<>();
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Prato getPrato() { return prato; } public void setPrato(Prato v) { prato = v; }
    public Integer getRendimento() { return rendimento; } public void setRendimento(Integer v) { rendimento = v; }
    public String getModoPreparo() { return modoPreparo; } public void setModoPreparo(String v) { modoPreparo = v; }
    public List<FichaTecnicaItem> getItens() { return itens; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
