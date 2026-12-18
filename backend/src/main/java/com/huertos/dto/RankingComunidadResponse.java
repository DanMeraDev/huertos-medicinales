package com.huertos.dto;

import com.huertos.model.DisenoPrincipal;
import com.huertos.model.TipoHuerto;
import com.huertos.model.TipoOrganizacion;
import java.math.BigDecimal;

public record RankingComunidadResponse(
        Integer posicion,
        Long comunidadId,
        String nombreComunidad,
        TipoOrganizacion tipoOrganizacion,
        String provincia,
        String parroquia,
        Integer puntosComunidad,
        Integer miembrosActivos,
        BigDecimal puntajeNormalizado,
        TipoHuerto tipoHuerto,
        DisenoPrincipal disenoPrincipal) {
}
