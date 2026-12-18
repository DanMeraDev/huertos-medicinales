package com.huertos.mapper;

import com.huertos.dto.CrearUsuarioRequest;
import com.huertos.dto.LoginResponse;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "token", source = "token")
    @Mapping(target = "tipoToken", constant = "Bearer")
    @Mapping(target = "requiereAceptacionLegal", source = "requiereAceptacionLegal")
    LoginResponse toLoginResponse(Usuario usuario, String token, boolean requiereAceptacionLegal);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "activo", constant = "true")
    @Mapping(target = "requiereCambioClave", constant = "true")
    @Mapping(target = "aceptaTerminosEn", ignore = true)
    @Mapping(target = "consentimientoDatosEn", ignore = true)
    @Mapping(target = "aceptaReglasForoEn", ignore = true)
    @Mapping(target = "suspendidoPor", ignore = true)
    @Mapping(target = "suspendidoEn", ignore = true)
    @Mapping(target = "motivoSuspension", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    Usuario toUsuario(CrearUsuarioRequest request, String passwordHash);

    UsuarioDetalleResponse toUsuarioDetalleResponse(Usuario usuario);
}
