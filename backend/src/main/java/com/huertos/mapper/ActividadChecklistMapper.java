package com.huertos.mapper;

import com.huertos.dto.PasoChecklistResponse;
import com.huertos.dto.RespuestaChecklistDetalleResponse;
import com.huertos.dto.RespuestaChecklistRequest;
import com.huertos.model.ActividadChecklistRespuesta;
import com.huertos.model.SaberPasoChecklist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ActividadChecklistMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "actividadAncestral", ignore = true)
    @Mapping(target = "paso", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    ActividadChecklistRespuesta toEntidad(RespuestaChecklistRequest request);

    @Mapping(target = "saberAncestralId", source = "saberAncestral.id")
    PasoChecklistResponse toPasoChecklistResponse(SaberPasoChecklist paso);

    @Mapping(target = "pasoId", source = "paso.id")
    @Mapping(target = "orden", source = "paso.orden")
    @Mapping(target = "descripcionPaso", source = "paso.descripcion")
    RespuestaChecklistDetalleResponse toDetalleResponse(ActividadChecklistRespuesta respuesta);
}
