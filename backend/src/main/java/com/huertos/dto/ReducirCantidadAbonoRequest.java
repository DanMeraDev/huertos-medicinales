package com.huertos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ReducirCantidadAbonoRequest(
        @NotNull(message = "La cantidad a reducir es obligatoria")
        @DecimalMin(value = "0.01", message = "La cantidad a reducir debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "La cantidad admite hasta 2 decimales")
        BigDecimal cantidadReducir
) {}
