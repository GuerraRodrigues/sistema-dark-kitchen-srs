package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PratoRepository extends JpaRepository<Prato, Long> {
    @Query("select p from Prato p where p.status = :status and (:categoriaId is null or p.categoria.id = :categoriaId) and p.categoria.status = br.com.comandadigital.model.StatusRegistro.ATIVO")
    Page<Prato> buscarCardapio(@Param("status") StatusPrato status, @Param("categoriaId") Long categoriaId, Pageable pageable);
    java.util.List<Prato> findByStatus(StatusPrato status);
}
