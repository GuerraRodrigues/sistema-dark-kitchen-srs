package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 80) private String nome;
    @Column(length = 255) private String descricao;
    @Column(nullable = false) private Integer ordem = 0;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusRegistro status = StatusRegistro.ATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getNome() { return nome; } public void setNome(String v) { nome = v; }
    public String getDescricao() { return descricao; } public void setDescricao(String v) { descricao = v; }
    public Integer getOrdem() { return ordem; } public void setOrdem(Integer v) { ordem = v; }
    public StatusRegistro getStatus() { return status; } public void setStatus(StatusRegistro v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
