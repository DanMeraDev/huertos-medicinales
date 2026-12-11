package com.huertos.dto;

import com.huertos.model.CausaFracaso;
import com.huertos.model.EstadoCultivo;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarEstadoSiembraRequest(
        @NotNull(message = "El estado del cultivo es obligatorio")
        EstadoCultivo estadoCultivo,
        CausaFracaso causaPerdida,
        @Size(max = 300, message = "La observación de pérdida admite hasta 300 caracteres")
        String observacionPerdida
) {}
