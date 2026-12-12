package com.huertos.dto;

import com.huertos.model.CategoriaForo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CrearHiloForoRequest(
        @NotNull(message = "La categoría es obligatoria")
        CategoriaForo categoria,

        @NotBlank(message = "El título es obligatorio")
        @Pattern(
                regexp = "^\\s*$|^.{5,150}$",
                flags = Pattern.Flag.DOTALL,
                message = "El título debe tener entre 5 y 150 caracteres")
        String titulo,

        @NotBlank(message = "El contenido es obligatorio")
        @Pattern(
                regexp = "^\\s*$|^.{10,2000}$",
                flags = Pattern.Flag.DOTALL,
                message = "El contenido debe tener entre 10 y 2000 caracteres")
        String contenido) {
}
