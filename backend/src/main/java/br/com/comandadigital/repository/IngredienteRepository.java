package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {
    java.util.List<Ingrediente> findByStatusOrderByNomeAsc(StatusRegistro status);
    boolean existsBySkuIgnoreCase(String sku);
}
