package com.huertos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrarVideoHuertoRequest(
        @NotBlank(message = "El enlace de YouTube es obligatorio")
        @Size(max = 500, message = "El enlace de YouTube admite hasta 500 caracteres")
        String url,
        @Size(max = 200, message = "La descripción admite hasta 200 caracteres")
        String descripcion) {
}
