package com.huertos.dto;

import com.huertos.model.CategoriaAbono;
import com.huertos.model.UnidadAbono;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AbonoResponse(
        Long id,
        Long comunidadId,
        CategoriaAbono categoria,
        String nombre,
        UnidadAbono unidad,
        String descripcion,
        BigDecimal cantidad,
        LocalDateTime actualizadoEn
) {}
