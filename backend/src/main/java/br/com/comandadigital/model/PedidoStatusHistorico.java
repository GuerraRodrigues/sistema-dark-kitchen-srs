package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedido_status_historico")
public class PedidoStatusHistorico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;
    @Enumerated(EnumType.STRING) @Column(name = "status_anterior", length = 20) private StatusPedido statusAnterior;
    @Enumerated(EnumType.STRING) @Column(name = "status_novo", nullable = false, length = 20) private StatusPedido statusNovo;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "usuario_id") private Usuario usuario;
    @Column(length = 500) private String observacao;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; } public void setPedido(Pedido v) { pedido = v; }
    public StatusPedido getStatusAnterior() { return statusAnterior; } public void setStatusAnterior(StatusPedido v) { statusAnterior = v; }
    public StatusPedido getStatusNovo() { return statusNovo; } public void setStatusNovo(StatusPedido v) { statusNovo = v; }
    public Usuario getUsuario() { return usuario; } public void setUsuario(Usuario v) { usuario = v; }
    public String getObservacao() { return observacao; } public void setObservacao(String v) { observacao = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
