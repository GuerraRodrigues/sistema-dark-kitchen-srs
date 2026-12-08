package br.com.comandadigital.repository;

import br.com.comandadigital.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {
    java.util.Optional<FichaTecnica> findByPratoId(Long pratoId);
    boolean existsByPratoId(Long pratoId);
    @Query("select f from FichaTecnica f join fetch f.itens i join fetch i.ingrediente where f.prato.id = :pratoId")
    java.util.Optional<FichaTecnica> buscarComItens(@Param("pratoId") Long pratoId);
}
