package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusPedido status = StatusPedido.RECEBIDO;
    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2) private BigDecimal valorTotal = BigDecimal.ZERO;
    @Column(name = "endereco_entrega", length = 255) private String enderecoEntrega;
    @Column(length = 500) private String observacoes;
    @Column(name = "motivo_cancelamento", length = 500) private String motivoCancelamento;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private CanalPedido canal = CanalPedido.SITE;
    @Enumerated(EnumType.STRING) @Column(name = "forma_pagamento", length = 20) private FormaPagamento formaPagamento;
    @Enumerated(EnumType.STRING) @Column(name = "status_pagamento", nullable = false, length = 20) private StatusPagamento statusPagamento = StatusPagamento.PENDENTE;
    @Column(name = "estoque_baixado", nullable = false) private Boolean estoqueBaixado = false;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoItem> itens = new ArrayList<>();
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Usuario getCliente() { return cliente; } public void setCliente(Usuario v) { cliente = v; }
    public StatusPedido getStatus() { return status; } public void setStatus(StatusPedido v) { status = v; }
    public BigDecimal getValorTotal() { return valorTotal; } public void setValorTotal(BigDecimal v) { valorTotal = v; }
    public String getEnderecoEntrega() { return enderecoEntrega; } public void setEnderecoEntrega(String v) { enderecoEntrega = v; }
    public String getObservacoes() { return observacoes; } public void setObservacoes(String v) { observacoes = v; }
    public String getMotivoCancelamento() { return motivoCancelamento; } public void setMotivoCancelamento(String v) { motivoCancelamento = v; }
    public CanalPedido getCanal() { return canal; } public void setCanal(CanalPedido v) { canal = v; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; } public void setFormaPagamento(FormaPagamento v) { formaPagamento = v; }
    public StatusPagamento getStatusPagamento() { return statusPagamento; } public void setStatusPagamento(StatusPagamento v) { statusPagamento = v; }
    public Boolean getEstoqueBaixado() { return estoqueBaixado; } public void setEstoqueBaixado(Boolean v) { estoqueBaixado = v; }
    public List<PedidoItem> getItens() { return itens; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
