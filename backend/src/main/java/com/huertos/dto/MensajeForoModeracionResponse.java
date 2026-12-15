package com.huertos.dto;

import com.huertos.model.Rol;
import java.time.LocalDateTime;

public record MensajeForoModeracionResponse(
        Long id,
        String contenido,
        Long autorId,
        String autorNombre,
        Rol autorRol,
        boolean autorActivo,
        boolean esNotaOficialMsp,
        LocalDateTime creadoEn) {
}
