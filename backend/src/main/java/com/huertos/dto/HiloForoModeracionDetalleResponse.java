package com.huertos.dto;

import com.huertos.model.CategoriaForo;
import com.huertos.model.Rol;
import java.time.LocalDateTime;
import java.util.List;

public record HiloForoModeracionDetalleResponse(
        Long id,
        String titulo,
        String contenido,
        CategoriaForo categoria,
        Long autorId,
        String autorNombre,
        Rol autorRol,
        boolean autorActivo,
        LocalDateTime creadoEn,
        List<MensajeForoModeracionResponse> mensajes) {
}
