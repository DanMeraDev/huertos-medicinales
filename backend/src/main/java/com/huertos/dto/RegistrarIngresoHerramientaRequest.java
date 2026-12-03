package com.huertos.dto;

import com.huertos.model.CategoriaHerramienta;

public record RegistrarIngresoHerramientaRequest(
        CategoriaHerramienta categoria,
        String nombre,
        Integer cantidadIngreso
) {}
