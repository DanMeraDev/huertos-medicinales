package com.huertos.mapper;

import com.huertos.dto.AbonoResponse;
import com.huertos.dto.BajaMaterialResponse;
import com.huertos.dto.HerramientaResponse;
import com.huertos.dto.MaterialVegetalResponse;
import com.huertos.model.BajaMaterialVegetal;
import com.huertos.model.BodegaAbono;
import com.huertos.model.BodegaHerramienta;
import com.huertos.model.BodegaMaterialVegetal;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BodegaMapper {

    @Mapping(source = "comunidad.id", target = "comunidadId")
    @Mapping(source = "planta.id", target = "plantaId")
    @Mapping(source = "planta.nombreComun", target = "nombreComunPlanta")
    @Mapping(source = "planta.nombreCientifico", target = "nombreCientificoPlanta")
    MaterialVegetalResponse toMaterialVegetalResponse(BodegaMaterialVegetal entidad);

    List<MaterialVegetalResponse> toListMaterialVegetalResponse(List<BodegaMaterialVegetal> lista);

    @Mapping(source = "bodegaMaterial.id", target = "bodegaMaterialId")
    @Mapping(source = "causa", target = "causaFracaso")
    BajaMaterialResponse toBajaMaterialResponse(BajaMaterialVegetal entidad);

    @Mapping(source = "comunidad.id", target = "comunidadId")
    HerramientaResponse toHerramientaResponse(BodegaHerramienta herramienta);

    @Mapping(source = "comunidad.id", target = "comunidadId")
    AbonoResponse toAbonoResponse(BodegaAbono abono);

    List<HerramientaResponse> toHerramientaResponseList(List<BodegaHerramienta> herramientas);

    List<AbonoResponse> toAbonoResponseList(List<BodegaAbono> abonos);
}
