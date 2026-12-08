package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Foto do prato enviada por upload no painel; bytes guardados no banco. */
@Entity
@Table(name = "prato_foto")
public class PratoFoto {
    @Id private Long pratoId;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId @JoinColumn(name = "prato_id")
    private Prato prato;
    @Column(name = "content_type", nullable = false, length = 50) private String contentType;
    @Column(nullable = false, columnDefinition = "bytea") private byte[] dados;
    @Column(name = "atualizado_em", nullable = false) private LocalDateTime atualizadoEm;

    @PrePersist @PreUpdate void prePersist() { atualizadoEm = LocalDateTime.now(); }

    public Long getPratoId() { return pratoId; }
    public Prato getPrato() { return prato; } public void setPrato(Prato v) { prato = v; }
    public String getContentType() { return contentType; } public void setContentType(String v) { contentType = v; }
    public byte[] getDados() { return dados; } public void setDados(byte[] v) { dados = v; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
