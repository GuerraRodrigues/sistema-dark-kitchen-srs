package br.com.comandadigital.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ficha_tecnica_item")
public class FichaTecnicaItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ficha_tecnica_id", nullable = false)
    private FichaTecnica fichaTecnica;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;
    @Column(nullable = false, precision = 14, scale = 3) private BigDecimal quantidade;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Unidade unidade;
    @Column(name = "fator_correcao", nullable = false, precision = 6, scale = 2) private BigDecimal fatorCorrecao = BigDecimal.ONE;
    public Long getId() { return id; }
    public FichaTecnica getFichaTecnica() { return fichaTecnica; } public void setFichaTecnica(FichaTecnica v) { fichaTecnica = v; }
    public Ingrediente getIngrediente() { return ingrediente; } public void setIngrediente(Ingrediente v) { ingrediente = v; }
    public BigDecimal getQuantidade() { return quantidade; } public void setQuantidade(BigDecimal v) { quantidade = v; }
    public Unidade getUnidade() { return unidade; } public void setUnidade(Unidade v) { unidade = v; }
    public BigDecimal getFatorCorrecao() { return fatorCorrecao; } public void setFatorCorrecao(BigDecimal v) { fatorCorrecao = v; }
}
