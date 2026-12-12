package com.huertos.service;

import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.HiloForoResumenResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.dto.PaginaResponse;
import com.huertos.model.CategoriaForo;

/**
 * Contrato de operaciones públicas y autenticadas del Foro Comunitario.
 */
public interface ForoService {

    /**
     * Lista los hilos visibles (no ocultos) de forma paginada, ordenados por última actividad descendente.
     */
    PaginaResponse<HiloForoResumenResponse> listarHilosPublicos(String q, CategoriaForo categoria, int page, int size);

    /**
     * Obtiene el detalle de un hilo visible junto con sus respuestas visibles en orden cronológico ascendente.
     */
    HiloForoDetalleResponse obtenerDetalleHiloPublico(Long hiloId);

    /**
     * Crea una nueva consulta en el foro tomando el autor desde el usuario autenticado.
     */
    HiloForoDetalleResponse crearHilo(String correoAutor, CrearHiloForoRequest request);

    /**
     * Publica una nueva respuesta en un hilo visible y actualiza la fecha de última actividad del hilo.
     */
    MensajeForoResponse responderHilo(String correoAutor, Long hiloId, CrearMensajeForoRequest request);
}
