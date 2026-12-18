package com.huertos.mapper;

import com.huertos.dto.MedioHuertoResponse;
import com.huertos.model.HuertoMultimedia;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HuertoMultimediaMapper {

    MedioHuertoResponse toResponse(HuertoMultimedia entidad);
}
