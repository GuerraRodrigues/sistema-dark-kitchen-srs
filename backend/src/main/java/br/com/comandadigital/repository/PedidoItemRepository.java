package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {
    @Query("select pi.prato.id, pi.prato.nome, sum(pi.quantidade), sum(pi.quantidade * pi.precoUnitario) from PedidoItem pi where pi.pedido.status <> br.com.comandadigital.model.StatusPedido.CANCELADO and pi.pedido.createdAt >= :inicio and pi.pedido.createdAt < :fim group by pi.prato.id, pi.prato.nome order by sum(pi.quantidade) desc")
    java.util.List<Object[]> topPratos(@Param("inicio") java.time.LocalDateTime inicio, @Param("fim") java.time.LocalDateTime fim, Pageable pageable);
}
