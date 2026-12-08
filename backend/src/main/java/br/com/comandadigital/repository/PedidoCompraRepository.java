package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoCompraRepository extends JpaRepository<PedidoCompra, Long> {
    @Query("select pc from PedidoCompra pc where (:status is null or pc.status = :status) and (:fornecedorId is null or pc.fornecedor.id = :fornecedorId)")
    Page<PedidoCompra> buscar(@Param("status") StatusCompra status, @Param("fornecedorId") Long fornecedorId, Pageable pageable);
}
