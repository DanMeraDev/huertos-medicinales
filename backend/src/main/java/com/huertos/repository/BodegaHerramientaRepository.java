package com.huertos.repository;

import com.huertos.model.BodegaHerramienta;
import com.huertos.model.CategoriaHerramienta;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface BodegaHerramientaRepository extends JpaRepository<BodegaHerramienta, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BodegaHerramienta> findByComunidadIdAndCategoriaAndNombre(
            Long comunidadId, CategoriaHerramienta categoria, String nombre);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BodegaHerramienta> findByIdAndComunidadId(Long id, Long comunidadId);

    List<BodegaHerramienta> findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(
            Long comunidadId, CategoriaHerramienta categoria, String texto);

    List<BodegaHerramienta> findByComunidadIdOrderByNombreAsc(Long comunidadId);
}
