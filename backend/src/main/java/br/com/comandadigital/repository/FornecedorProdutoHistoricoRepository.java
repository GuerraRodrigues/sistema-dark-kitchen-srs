package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FornecedorProdutoHistoricoRepository extends JpaRepository<FornecedorProdutoHistorico, Long> {
    Page<FornecedorProdutoHistorico> findByFornecedorIdOrderByCreatedAtDesc(Long fornecedorId, Pageable pageable);
    Page<FornecedorProdutoHistorico> findByIngredienteIdOrderByCreatedAtDesc(Long ingredienteId, Pageable pageable);
}
