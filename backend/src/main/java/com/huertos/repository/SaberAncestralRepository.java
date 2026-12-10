package com.huertos.repository;

import com.huertos.model.SaberAncestral;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SaberAncestralRepository extends JpaRepository<SaberAncestral, Long> {

    List<SaberAncestral> findAllByOrderByOrdenPasoAsc();

    @Query("SELECT DISTINCT s.fuenteInformacion FROM SaberAncestral s WHERE s.fuenteInformacion IS NOT NULL")
    List<String> findDistinctFuentes();

    long countByFuenteInformacion(String fuenteInformacion);
}
