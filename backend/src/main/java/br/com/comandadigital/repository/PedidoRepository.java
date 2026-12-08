package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {
    Page<Pedido> findByClienteIdOrderByCreatedAtDesc(Long clienteId, Pageable pageable);
    // Listagem admin usa Specification dinâmica (PedidoService.listarAdmin):
    // a JPQL com "(:param is null or ...)" gerava bind sem tipo no
    // PostgreSQL (42P18: could not determine data type of parameter) e a
    // rota retornava 500 mesmo com todos os filtros preenchidos.
    @Query("select coalesce(sum(p.valorTotal),0), count(p) from Pedido p where p.status <> br.com.comandadigital.model.StatusPedido.CANCELADO and p.createdAt >= :inicio and p.createdAt < :fim")
    java.util.List<Object[]> faturamentoPeriodo(@Param("inicio") java.time.LocalDateTime inicio, @Param("fim") java.time.LocalDateTime fim);
    @Query("select p.status, count(p) from Pedido p where p.createdAt >= :inicio and p.createdAt < :fim group by p.status")
    java.util.List<Object[]> pedidosPorStatus(@Param("inicio") java.time.LocalDateTime inicio, @Param("fim") java.time.LocalDateTime fim);
    @Query(value = "select cast(p.created_at as date) as dia, coalesce(sum(p.valor_total),0) as total, count(*) as qtd from pedido p where p.status <> 'CANCELADO' and p.created_at >= :inicio and p.created_at < :fim group by cast(p.created_at as date) order by dia", nativeQuery = true)
    java.util.List<Object[]> vendasPorDia(@Param("inicio") java.time.LocalDateTime inicio, @Param("fim") java.time.LocalDateTime fim);
}
