package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedido_compra_item")
public class PedidoCompraItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "pedido_compra_id", nullable = false)
    private PedidoCompra pedidoCompra;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal quantidade;
    @Column(name = "preco_unitario", nullable = false, precision = 12, scale = 4) private BigDecimal precoUnitario;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal subtotal;
    public Long getId() { return id; }
    public PedidoCompra getPedidoCompra() { return pedidoCompra; } public void setPedidoCompra(PedidoCompra v) { pedidoCompra = v; }
    public Ingrediente getIngrediente() { return ingrediente; } public void setIngrediente(Ingrediente v) { ingrediente = v; }
    public BigDecimal getQuantidade() { return quantidade; } public void setQuantidade(BigDecimal v) { quantidade = v; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; } public void setPrecoUnitario(BigDecimal v) { precoUnitario = v; }
    public BigDecimal getSubtotal() { return subtotal; } public void setSubtotal(BigDecimal v) { subtotal = v; }
}
