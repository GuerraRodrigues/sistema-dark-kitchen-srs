package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fornecedor")
public class Fornecedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "razao_social", nullable = false, length = 160) private String razaoSocial;
    @Column(nullable = false, unique = true, length = 14) private String cnpj;
    @Column(length = 30) private String telefone;
    @Column(length = 160) private String email;
    @Column(name = "categorias_produtos", length = 255) private String categoriasProdutos;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusRegistro status = StatusRegistro.ATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getRazaoSocial() { return razaoSocial; } public void setRazaoSocial(String v) { razaoSocial = v; }
    public String getCnpj() { return cnpj; } public void setCnpj(String v) { cnpj = v; }
    public String getTelefone() { return telefone; } public void setTelefone(String v) { telefone = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getCategoriasProdutos() { return categoriasProdutos; } public void setCategoriasProdutos(String v) { categoriasProdutos = v; }
    public StatusRegistro getStatus() { return status; } public void setStatus(StatusRegistro v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
