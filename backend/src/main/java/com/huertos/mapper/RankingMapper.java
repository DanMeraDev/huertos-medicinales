package com.huertos.mapper;

import com.huertos.dto.RankingComunidadResponse;
import com.huertos.dto.RankingMiembroResponse;
import com.huertos.model.Comunidad;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import java.math.BigDecimal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RankingMapper {

    @Mapping(target = "posicion", source = "posicion")
    @Mapping(target = "comunidadId", source = "comunidad.id")
    @Mapping(target = "nombreComunidad", source = "comunidad.nombre")
    @Mapping(target = "tipoOrganizacion", source = "comunidad.tipoOrganizacion")
    @Mapping(target = "provincia", source = "comunidad.provincia")
    @Mapping(target = "parroquia", source = "comunidad.parroquia")
    @Mapping(target = "puntosComunidad", source = "comunidad.puntosComunidad")
    @Mapping(target = "miembrosActivos", source = "miembrosActivos")
    @Mapping(target = "puntajeNormalizado", source = "puntajeNormalizado")
    @Mapping(target = "tipoHuerto", source = "huerto.tipoHuerto")
    @Mapping(target = "disenoPrincipal", source = "huerto.disenoPrincipal")
    RankingComunidadResponse toResponse(
            Comunidad comunidad,
            Huerto huerto,
            Integer posicion,
            Integer miembrosActivos,
            BigDecimal puntajeNormalizado);

    @Mapping(target = "posicion", source = "posicion")
    @Mapping(target = "miembroId", source = "miembro.id")
    @Mapping(target = "nombres", source = "miembro.nombres")
    @Mapping(target = "apellidos", source = "miembro.apellidos")
    @Mapping(target = "nivel", source = "miembro.nivel")
    @Mapping(target = "puntosTotales", source = "miembro.puntosTotales")
    @Mapping(target = "totalInsignias", source = "totalInsignias")
    RankingMiembroResponse toResponse(Miembro miembro, Integer posicion, Long totalInsignias);
}
