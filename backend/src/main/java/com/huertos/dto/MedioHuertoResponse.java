package com.huertos.dto;

import com.huertos.model.TipoMedioHuerto;
import java.time.LocalDateTime;

public record MedioHuertoResponse(
        Long id,
        TipoMedioHuerto tipo,
        String rutaFoto,
        String youtubeVideoId,
        String descripcion,
        Integer orden,
        LocalDateTime creadoEn) {
}
