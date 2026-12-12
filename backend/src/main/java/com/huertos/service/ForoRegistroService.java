package com.huertos.service;

import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;

public interface ForoRegistroService {

    /**
     * Registra una cuenta ciudadana del foro con el rol USUARIO_FORO, activa y sin
     * cambio de contraseña pendiente, guardando las tres fechas de aceptación legal.
     * No pide cédula, género ni teléfono.
     *
     * @throws com.huertos.exception.ReglaNegocioException si la persona es menor de 18 años
     *     o la contraseña y su confirmación no coinciden
     * @throws com.huertos.exception.ConflictoException si el correo ya está registrado
     */
    UsuarioDetalleResponse registrar(RegistrarUsuarioForoRequest request);
}
