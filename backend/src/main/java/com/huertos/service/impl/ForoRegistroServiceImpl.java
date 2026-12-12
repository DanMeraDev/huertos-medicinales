package com.huertos.service.impl;

import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.exception.ConflictoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.UsuarioMapper;
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ForoRegistroService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ForoRegistroServiceImpl implements ForoRegistroService {

    private static final int EDAD_MINIMA = 18;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final UsuarioMapper usuarioMapper;

    @Override
    public UsuarioDetalleResponse registrar(RegistrarUsuarioForoRequest request) {
        validarMayoriaDeEdad(request.fechaNacimiento());
        if (!request.password().equals(request.confirmarPassword())) {
            throw new ReglaNegocioException("La contraseña y su confirmación no coinciden");
        }
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new ConflictoException("Ya existe un usuario registrado con el correo electrónico ingresado");
        }
        LocalDateTime ahora = LocalDateTime.now(clock);
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(request.nombreCompleto());
        usuario.setCorreo(request.correo());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.USUARIO_FORO);
        usuario.setActivo(true);
        usuario.setRequiereCambioClave(false);
        usuario.setAceptaTerminosEn(ahora);
        usuario.setConsentimientoDatosEn(ahora);
        usuario.setAceptaReglasForoEn(ahora);
        usuario.setCreadoEn(ahora);
        try {
            return usuarioMapper.toUsuarioDetalleResponse(usuarioRepository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictoException("Ya existe un usuario registrado con el correo electrónico ingresado");
        }
    }

    private void validarMayoriaDeEdad(LocalDate fechaNacimiento) {
        if (Period.between(fechaNacimiento, LocalDate.now(clock)).getYears() < EDAD_MINIMA) {
            throw new ReglaNegocioException("El usuario debe ser mayor de 18 años para ser registrado en la plataforma");
        }
    }
}
