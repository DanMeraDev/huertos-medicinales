package com.huertos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReducirCantidadHerramientaRequest(
        @NotNull(message = "La cantidad a reducir es obligatoria")
        @Min(value = 1, message = "La cantidad a reducir debe ser al menos 1")
        Integer cantidadReducir
) {}
