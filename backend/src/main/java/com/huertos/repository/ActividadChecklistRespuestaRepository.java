package com.huertos.repository;

import com.huertos.model.ActividadChecklistRespuesta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActividadChecklistRespuestaRepository
        extends JpaRepository<ActividadChecklistRespuesta, Long> {

    List<ActividadChecklistRespuesta> findByActividadAncestralIdOrderByPasoOrdenAsc(Long actividadAncestralId);
}
