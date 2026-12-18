package com.huertos.dto;

import com.huertos.model.CategoriaHerramienta;
import java.time.LocalDateTime;

public record HerramientaResponse(
        Long id,
        Long comunidadId,
        CategoriaHerramienta categoria,
        String nombre,
        Integer cantidad,
        LocalDateTime actualizadoEn
) {}
