package com.huertos.service;

import com.huertos.dto.RankingComunidadResponse;
import com.huertos.dto.RankingMiembroResponse;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.TipoHuerto;
import java.util.List;

public interface RankingService {

    /**
     * Obtiene el ranking normalizado de comunidades activas, opcionalmente filtrado por tipo y diseño
     * de huerto. Calcula {@code puntosComunidad / max(1, miembrosActivos)} con 2 decimales
     * ({@link java.math.RoundingMode#HALF_UP}) y ordena sobre el valor redondeado de mayor a menor;
     * ante empate prevalece mayor {@code puntosComunidad}, luego menor {@code creadoEn} y finalmente
     * menor {@code id}.
     *
     * @param tipoHuerto filtro opcional por tipo de huerto
     * @param disenoPrincipal filtro opcional por diseño principal del huerto
     * @return lista de comunidades con su posición ordinal correlativa desde 1
     */
    List<RankingComunidadResponse> obtenerRankingComunidades(TipoHuerto tipoHuerto, DisenoPrincipal disenoPrincipal);

    /**
     * Obtiene el ranking general de miembros/voluntarios activos ordenados por puntos de mayor a menor.
     *
     * @return lista de miembros con su respectiva posicion ordinal y total de insignias
     */
    List<RankingMiembroResponse> obtenerRankingMiembros();
}
