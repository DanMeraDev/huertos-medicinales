package com.huertos.dto;

public record RespuestaChecklistDetalleResponse(
        Long pasoId,
        Integer orden,
        String descripcionPaso,
        boolean realizado,
        String observacion
) {}
