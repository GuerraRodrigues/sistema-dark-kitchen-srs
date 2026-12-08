package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "estoque_movimentacao")
public class EstoqueMovimentacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private TipoMovimentacao tipo;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal quantidade;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private MotivoMovimentacao motivo;
    @Column(length = 80) private String lote;
    private LocalDate validade;
    @Column(name = "custo_unitario", precision = 12, scale = 4) private BigDecimal custoUnitario;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "pedido_compra_id") private PedidoCompra pedidoCompra;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "pedido_id") private Pedido pedido;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Ingrediente getIngrediente() { return ingrediente; } public void setIngrediente(Ingrediente v) { ingrediente = v; }
    public TipoMovimentacao getTipo() { return tipo; } public void setTipo(TipoMovimentacao v) { tipo = v; }
    public BigDecimal getQuantidade() { return quantidade; } public void setQuantidade(BigDecimal v) { quantidade = v; }
    public MotivoMovimentacao getMotivo() { return motivo; } public void setMotivo(MotivoMovimentacao v) { motivo = v; }
    public String getLote() { return lote; } public void setLote(String v) { lote = v; }
    public LocalDate getValidade() { return validade; } public void setValidade(LocalDate v) { validade = v; }
    public BigDecimal getCustoUnitario() { return custoUnitario; } public void setCustoUnitario(BigDecimal v) { custoUnitario = v; }
    public PedidoCompra getPedidoCompra() { return pedidoCompra; } public void setPedidoCompra(PedidoCompra v) { pedidoCompra = v; }
    public Pedido getPedido() { return pedido; } public void setPedido(Pedido v) { pedido = v; }
    public Usuario getUsuario() { return usuario; } public void setUsuario(Usuario v) { usuario = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
