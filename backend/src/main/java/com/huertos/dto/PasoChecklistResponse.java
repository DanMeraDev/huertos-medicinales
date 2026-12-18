package com.huertos.dto;

public record PasoChecklistResponse(
        Long id,
        Long saberAncestralId,
        Integer orden,
        String descripcion
) {}
