package com.huertos.dto;

import com.huertos.model.CategoriaForo;
import com.huertos.model.Rol;
import java.time.LocalDateTime;

public record HiloForoResumenResponse(
        Long id,
        String titulo,
        CategoriaForo categoria,
        String autorNombre,
        Rol autorRol,
        LocalDateTime creadoEn,
        LocalDateTime actualizadoEn,
        long numeroRespuestas) {
}
