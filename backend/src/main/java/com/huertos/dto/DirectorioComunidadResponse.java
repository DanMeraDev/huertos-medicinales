package com.huertos.dto;

import com.huertos.model.DisenoPrincipal;
import com.huertos.model.TipoCerca;
import com.huertos.model.TipoHuerto;
import java.math.BigDecimal;

public record DirectorioComunidadResponse(
        Long id,
        String nombre,
        String nombreResponsable,
        String telefonoContacto,
        String correoContacto,
        Integer totalMiembros,
        String provincia,
        String parroquia,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        Integer altitudMsnm,
        TipoHuerto tipoHuerto,
        DisenoPrincipal disenoPrincipal,
        TipoCerca tipoCerca,
        int totalMediosGaleria
) {}
