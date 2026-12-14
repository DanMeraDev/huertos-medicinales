package com.huertos.repository;

import com.huertos.model.CategoriaForo;
import com.huertos.model.ForoHilo;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ForoHiloRepository extends JpaRepository<ForoHilo, Long> {

    @EntityGraph(attributePaths = "autor")
    @Query("""
            SELECT h FROM ForoHilo h
            WHERE h.oculto = false
              AND (:categoria IS NULL OR h.categoria = :categoria)
              AND (:q IS NULL OR LOWER(h.titulo) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(h.contenido) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<ForoHilo> buscarVisibles(
            @Param("q") String q,
            @Param("categoria") CategoriaForo categoria,
            Pageable pageable);

    @EntityGraph(attributePaths = "autor")
    Optional<ForoHilo> findByIdAndOcultoFalse(Long id);
}
