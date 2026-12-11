package com.huertos.service;

import com.huertos.dto.ActualizarEstadoSiembraRequest;
import com.huertos.dto.RegistrarSiembraRequest;
import com.huertos.dto.SiembraDetalleResponse;
import java.util.List;

/**
 * Servicio para la gestión de siembras en subhuertos comunitarios.
 */
public interface SiembraService {

    /**
     * Registra una nueva siembra en un subhuerto validando la pertenencia comunitaria,
     * la disponibilidad de stock en bodega y la concordancia de altitud de la planta.
     *
     * @param correoResponsable correo del responsable de la comunidad autenticado
     * @param request datos para el registro de la siembra
     * @return detalle de la siembra registrada
     */
    SiembraDetalleResponse registrarSiembra(String correoResponsable, RegistrarSiembraRequest request);

    /**
     * Lista las siembras de la comunidad del responsable autenticado,
     * ordenadas de la más reciente a la más antigua.
     *
     * @param correoResponsable correo del responsable de la comunidad autenticado
     * @return detalle de las siembras de la comunidad, vacío si aún no hay siembras
     */
    List<SiembraDetalleResponse> listarPorResponsable(String correoResponsable);

    /**
     * Actualiza el estado del cultivo de una siembra de la comunidad del responsable.
     * Las transiciones válidas son SEMBRADO a EN_CRECIMIENTO, COSECHADO o PERDIDO,
     * y EN_CRECIMIENTO a COSECHADO o PERDIDO. COSECHADO y PERDIDO son estados finales
     * y no admiten cambios posteriores. Al pasar a PERDIDO, la causa de pérdida es
     * obligatoria y la observación es opcional. Cambiar el estado no devuelve material
     * a la bodega ni modifica los puntos de la comunidad o del huerto.
     *
     * @param correoResponsable correo del responsable de la comunidad autenticado
     * @param siembraId identificador de la siembra
     * @param request nuevo estado y, si aplica, datos de la pérdida
     * @return detalle de la siembra actualizada
     */
    SiembraDetalleResponse actualizarEstado(String correoResponsable, Long siembraId, ActualizarEstadoSiembraRequest request);
}

