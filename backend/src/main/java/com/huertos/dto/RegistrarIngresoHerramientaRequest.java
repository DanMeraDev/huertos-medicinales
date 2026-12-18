package com.huertos.dto;

import com.huertos.model.CategoriaHerramienta;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarIngresoHerramientaRequest(
        @NotNull(message = "La categoría es obligatoria")
        CategoriaHerramienta categoria,

        @NotBlank(message = "El nombre de la herramienta o implemento es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotNull(message = "La cantidad de ingreso es obligatoria")
        @Min(value = 1, message = "La cantidad de ingreso debe estar entre 1 y 9999")
        @Max(value = 9999, message = "La cantidad de ingreso debe estar entre 1 y 9999")
        Integer cantidadIngreso
) {}
