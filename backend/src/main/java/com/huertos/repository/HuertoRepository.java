package com.huertos.repository;

import com.huertos.model.Huerto;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HuertoRepository extends JpaRepository<Huerto, Long> {

    Optional<Huerto> findByComunidadResponsableId(Long responsableId);

    Optional<Huerto> findByComunidadId(Long comunidadId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM Huerto h WHERE h.comunidad.id = :comunidadId")
    Optional<Huerto> findByComunidadIdParaActualizar(@Param("comunidadId") Long comunidadId);
}
