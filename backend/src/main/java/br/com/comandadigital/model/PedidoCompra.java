package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_compra")
public class PedidoCompra {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusCompra status = StatusCompra.RASCUNHO;
    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2) private BigDecimal valorTotal = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(name = "recebido_em") private LocalDateTime recebidoEm;
    @OneToMany(mappedBy = "pedidoCompra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoCompraItem> itens = new ArrayList<>();
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Fornecedor getFornecedor() { return fornecedor; } public void setFornecedor(Fornecedor v) { fornecedor = v; }
    public StatusCompra getStatus() { return status; } public void setStatus(StatusCompra v) { status = v; }
    public BigDecimal getValorTotal() { return valorTotal; } public void setValorTotal(BigDecimal v) { valorTotal = v; }
    public Usuario getUsuario() { return usuario; } public void setUsuario(Usuario v) { usuario = v; }
    public LocalDateTime getRecebidoEm() { return recebidoEm; } public void setRecebidoEm(LocalDateTime v) { recebidoEm = v; }
    public List<PedidoCompraItem> getItens() { return itens; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
