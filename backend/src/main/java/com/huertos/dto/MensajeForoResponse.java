package com.huertos.dto;

import com.huertos.model.Rol;
import java.time.LocalDateTime;

public record MensajeForoResponse(
        Long id,
        String contenido,
        String autorNombre,
        Rol autorRol,
        boolean esNotaOficialMsp,
        LocalDateTime creadoEn) {
}
