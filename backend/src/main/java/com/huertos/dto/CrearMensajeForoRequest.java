package com.huertos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CrearMensajeForoRequest(
        @NotBlank(message = "El contenido es obligatorio")
        @Pattern(
                regexp = "^\\s*$|^.{10,2000}$",
                flags = Pattern.Flag.DOTALL,
                message = "El contenido debe tener entre 10 y 2000 caracteres")
        String contenido,
        Boolean esNotaOficialMsp) {

    public CrearMensajeForoRequest(String contenido) {
        this(contenido, null);
    }
}
