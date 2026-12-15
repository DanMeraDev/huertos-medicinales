package com.huertos.dto;

import com.huertos.model.CategoriaForo;
import com.huertos.model.Rol;
import java.time.LocalDateTime;
import java.util.List;

public record HiloForoDetalleResponse(
        Long id,
        String titulo,
        String contenido,
        CategoriaForo categoria,
        String autorNombre,
        Rol autorRol,
        LocalDateTime creadoEn,
        List<MensajeForoResponse> mensajes) {
}
