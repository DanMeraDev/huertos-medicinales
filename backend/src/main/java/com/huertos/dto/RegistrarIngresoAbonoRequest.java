package com.huertos.dto;

import com.huertos.model.CategoriaAbono;
import com.huertos.model.UnidadAbono;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RegistrarIngresoAbonoRequest(
        @NotNull(message = "La categoría es obligatoria")
        CategoriaAbono categoria,

        @NotBlank(message = "El nombre del abono o compost es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotNull(message = "La unidad es obligatoria")
        UnidadAbono unidad,

        @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
        String descripcion,

        @NotNull(message = "La cantidad de ingreso es obligatoria")
        @DecimalMin(value = "0.01", message = "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99")
        @DecimalMax(value = "9999.99", message = "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99")
        @Digits(integer = 8, fraction = 2, message = "La cantidad admite hasta 2 decimales")
        BigDecimal cantidadIngreso
) {}
