package com.huertos.service;

import com.huertos.dto.ActividadCatalogoResponse;
import com.huertos.dto.CrearActividadCatalogoRequest;
import java.util.List;

/** Gestiona el catálogo de actividades comunitarias de cada huerto. */
public interface ActividadCatalogoService {

    /** Crea una actividad en el catálogo de la comunidad activa del responsable. */
    ActividadCatalogoResponse crear(String correoResponsable, CrearActividadCatalogoRequest request);

    /** Lista las actividades del catálogo de la comunidad activa del responsable ordenadas por nombre. */
    List<ActividadCatalogoResponse> listarPorResponsable(String correoResponsable);
}