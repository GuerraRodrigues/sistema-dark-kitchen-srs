package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedido_item")
public class PedidoItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "prato_id", nullable = false)
    private Prato prato;
    @Column(nullable = false) private Integer quantidade;
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2) private BigDecimal precoUnitario;
    @Column(length = 255) private String observacoes;
    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; } public void setPedido(Pedido v) { pedido = v; }
    public Prato getPrato() { return prato; } public void setPrato(Prato v) { prato = v; }
    public Integer getQuantidade() { return quantidade; } public void setQuantidade(Integer v) { quantidade = v; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; } public void setPrecoUnitario(BigDecimal v) { precoUnitario = v; }
    public String getObservacoes() { return observacoes; } public void setObservacoes(String v) { observacoes = v; }
}
