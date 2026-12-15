package com.huertos.service;

import com.huertos.dto.HiloForoModeracionDetalleResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.model.EstadoPublicacionesModeracion;

/**
 * Contrato de moderación del Foro Comunitario para el Técnico MSP.
 */
public interface ModeracionForoService {

    /**
     * Oculta un hilo del foro registrando el motivo y la auditoría del moderador autenticado.
     */
    void ocultarHilo(String correoModerador, Long hiloId, MotivoModeracionRequest request);

    /**
     * Oculta una respuesta del foro registrando el motivo y la auditoría del moderador autenticado.
     */
    void ocultarMensaje(String correoModerador, Long mensajeId, MotivoModeracionRequest request);

    /**
     * Suspende una cuenta de usuario del foro dejándola inactiva y registrando el motivo y la auditoría.
     */
    void suspenderUsuarioForo(String correoModerador, Long usuarioId, MotivoModeracionRequest request);

    /**
     * Lista las publicaciones del foro (hilos y respuestas, incluidas las ocultas según el filtro)
     * de las más recientes a las más antiguas, de forma paginada.
     */
    PaginaResponse<PublicacionModeracionResponse> listarPublicaciones(
            EstadoPublicacionesModeracion estado, int page, int size);

    /**
     * Obtiene el detalle de un hilo visible con datos de autor requeridos para la moderación del Técnico MSP.
     */
    HiloForoModeracionDetalleResponse obtenerDetalleHiloParaModeracion(Long hiloId);
}
