package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FornecedorProdutoRepository extends JpaRepository<FornecedorProduto, Long> {
    Page<FornecedorProduto> findByFornecedorIdAndStatus(Long fornecedorId, StatusRegistro status, Pageable pageable);
    java.util.Optional<FornecedorProduto> findByFornecedorIdAndIngredienteId(Long fornecedorId, Long ingredienteId);
    @Query("select fp from FornecedorProduto fp where fp.ingrediente.id = :ingredienteId and fp.status = br.com.comandadigital.model.StatusRegistro.ATIVO and fp.fornecedor.status = br.com.comandadigital.model.StatusRegistro.ATIVO order by fp.preco asc")
    Page<FornecedorProduto> cotacao(@Param("ingredienteId") Long ingredienteId, Pageable pageable);
}
