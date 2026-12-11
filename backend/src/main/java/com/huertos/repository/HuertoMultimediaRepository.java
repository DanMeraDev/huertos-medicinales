package com.huertos.repository;

import com.huertos.model.HuertoMultimedia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HuertoMultimediaRepository extends JpaRepository<HuertoMultimedia, Long> {

    List<HuertoMultimedia> findByHuertoIdOrderByOrdenAsc(Long huertoId);

    long countByHuertoId(Long huertoId);

    boolean existsByHuertoIdAndYoutubeVideoId(Long huertoId, String youtubeVideoId);

    @Query("SELECT COALESCE(MAX(m.orden), 0) FROM HuertoMultimedia m WHERE m.huerto.id = :huertoId")
    int obtenerOrdenMaximo(@Param("huertoId") Long huertoId);

    Optional<HuertoMultimedia> findByIdAndHuertoComunidadId(Long id, Long comunidadId);
}
