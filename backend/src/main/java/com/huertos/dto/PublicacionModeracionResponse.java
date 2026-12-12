package com.huertos.dto;

import com.huertos.model.Rol;
import com.huertos.model.TipoPublicacionForo;
import java.time.LocalDateTime;

public record PublicacionModeracionResponse(
        Long id,
        TipoPublicacionForo tipo,
        Long hiloId,
        String tituloHilo,
        String extractoContenido,
        Long autorId,
        String autorNombre,
        Rol autorRol,
        boolean autorActivo,
        LocalDateTime creadoEn,
        boolean oculto,
        String motivoOcultacion,
        String moderadoPorNombre,
        LocalDateTime moderadoEn) {
}
