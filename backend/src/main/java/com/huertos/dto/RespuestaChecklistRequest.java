package com.huertos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RespuestaChecklistRequest(
        @NotNull(message = "El ID del paso es obligatorio")
        Long pasoId,

        @NotNull(message = "Debe indicar si el paso fue realizado")
        Boolean realizado,

        @Size(max = 300, message = "La observación del paso admite hasta 300 caracteres")
        String observacion
) {}
