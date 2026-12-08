package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120) private String nome;
    @Column(nullable = false, unique = true, length = 160) private String email;
    @Column(name = "senha_hash", nullable = false, length = 100) private String senhaHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Perfil perfil;
    @Column(length = 30) private String telefone;
    @Column(length = 255) private String endereco;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusRegistro status = StatusRegistro.ATIVO;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;

    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getNome() { return nome; } public void setNome(String v) { nome = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getSenhaHash() { return senhaHash; } public void setSenhaHash(String v) { senhaHash = v; }
    public Perfil getPerfil() { return perfil; } public void setPerfil(Perfil v) { perfil = v; }
    public String getTelefone() { return telefone; } public void setTelefone(String v) { telefone = v; }
    public String getEndereco() { return endereco; } public void setEndereco(String v) { endereco = v; }
    public StatusRegistro getStatus() { return status; } public void setStatus(StatusRegistro v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
