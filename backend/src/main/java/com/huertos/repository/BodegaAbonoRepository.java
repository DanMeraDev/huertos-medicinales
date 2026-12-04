package com.huertos.repository;

import com.huertos.model.BodegaAbono;
import com.huertos.model.CategoriaAbono;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface BodegaAbonoRepository extends JpaRepository<BodegaAbono, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BodegaAbono> findByComunidadIdAndCategoriaAndNombre(
            Long comunidadId, CategoriaAbono categoria, String nombre);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BodegaAbono> findByIdAndComunidadId(Long id, Long comunidadId);

    List<BodegaAbono> findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(
            Long comunidadId, CategoriaAbono categoria, String texto);

    List<BodegaAbono> findByComunidadIdOrderByNombreAsc(Long comunidadId);
}
