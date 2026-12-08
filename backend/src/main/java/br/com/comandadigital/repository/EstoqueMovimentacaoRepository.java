package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EstoqueMovimentacaoRepository extends JpaRepository<EstoqueMovimentacao, Long> {
    Page<EstoqueMovimentacao> findByIngredienteId(Long ingredienteId, Pageable pageable);
    java.util.List<EstoqueMovimentacao> findByPedidoIdAndTipoAndMotivo(Long pedidoId, TipoMovimentacao tipo, MotivoMovimentacao motivo);
    @Query("select coalesce(sum(case when m.tipo = br.com.comandadigital.model.TipoMovimentacao.SAIDA then -m.quantidade else m.quantidade end), 0) from EstoqueMovimentacao m where m.ingrediente.id = :ingredienteId")
    java.math.BigDecimal saldo(@Param("ingredienteId") Long ingredienteId);
    @Query("select m.ingrediente.id, coalesce(sum(case when m.tipo = br.com.comandadigital.model.TipoMovimentacao.SAIDA then -m.quantidade else m.quantidade end), 0) from EstoqueMovimentacao m group by m.ingrediente.id")
    java.util.List<Object[]> saldos();
}
