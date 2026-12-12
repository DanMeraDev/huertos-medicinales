package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.exception.ConflictoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.UsuarioMapper;
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.impl.ForoRegistroServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ForoRegistroServiceTest {

    private static final String CLAVE = "PasswordSegura2026";
    private static final String CORREO = "ciudadana@correo.com";
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-11T15:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 11, 15, 0);

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Mock
    private UsuarioRepository usuarioRepository;

    private ForoRegistroService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new ForoRegistroServiceImpl(usuarioRepository, passwordEncoder, RELOJ,
                Mappers.getMapper(UsuarioMapper.class));
    }

    @Test
    void registraLaCuentaDelForoActivaSinCambiarClaveConLasTresAceptaciones() {
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario guardado = invocacion.getArgument(0);
            guardado.setId(7L);
            return guardado;
        });

        UsuarioDetalleResponse respuesta = servicio.registrar(solicitud(LocalDate.of(1995, 3, 20), CLAVE));

        assertThat(respuesta.id()).isEqualTo(7L);
        assertThat(respuesta.correo()).isEqualTo(CORREO);
        assertThat(respuesta.rol()).isEqualTo(Rol.USUARIO_FORO);
        assertThat(respuesta.activo()).isTrue();
        assertThat(respuesta.requiereCambioClave()).isFalse();
        assertThat(respuesta.identificacion()).isNull();
        assertThat(respuesta.genero()).isNull();
        assertThat(respuesta.telefono()).isNull();
        assertThat(respuesta.creadoEn()).isEqualTo(AHORA);
        verify(usuarioRepository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(usuario ->
                passwordEncoder.matches(CLAVE, usuario.getPasswordHash())
                        && AHORA.equals(usuario.getAceptaTerminosEn())
                        && AHORA.equals(usuario.getConsentimientoDatosEn())
                        && AHORA.equals(usuario.getAceptaReglasForoEn())));
    }

    @Test
    void aceptaAQuienCumpleDieciochoAniosHoy() {
        when(usuarioRepository.saveAndFlush(any(Usuario.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        UsuarioDetalleResponse respuesta = servicio.registrar(solicitud(LocalDate.of(2008, 11, 11), CLAVE));

        assertThat(respuesta.fechaNacimiento()).isEqualTo(LocalDate.of(2008, 11, 11));
    }

    @Test
    void rechazaAUnMenorDeEdad() {
        assertThatThrownBy(() -> servicio.registrar(solicitud(LocalDate.of(2008, 11, 12), CLAVE)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El usuario debe ser mayor de 18 años para ser registrado en la plataforma");
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void rechazaUnaConfirmacionDistintaDeLaContrasena() {
        assertThatThrownBy(() -> servicio.registrar(solicitudConConfirmacion("OtraClaveSegura2026")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La contraseña y su confirmación no coinciden");
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void rechazaUnCorreoYaRegistrado() {
        when(usuarioRepository.existsByCorreo(CORREO)).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(solicitud(LocalDate.of(1995, 3, 20), CLAVE)))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un usuario registrado con el correo electrónico ingresado");
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void convierteLaColisionPorCorreoSimultaneaEnConflicto() {
        when(usuarioRepository.saveAndFlush(any(Usuario.class)))
                .thenThrow(new DataIntegrityViolationException("uk_usuarios_correo"));

        assertThatThrownBy(() -> servicio.registrar(solicitud(LocalDate.of(1995, 3, 20), CLAVE)))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un usuario registrado con el correo electrónico ingresado");
    }

    private RegistrarUsuarioForoRequest solicitud(LocalDate fechaNacimiento, String clave) {
        return solicitudConConfirmacion(clave, fechaNacimiento);
    }

    private RegistrarUsuarioForoRequest solicitudConConfirmacion(String confirmarPassword) {
        return solicitudConConfirmacion(confirmarPassword, LocalDate.of(1995, 3, 20));
    }

    private RegistrarUsuarioForoRequest solicitudConConfirmacion(String confirmarPassword, LocalDate fechaNacimiento) {
        return new RegistrarUsuarioForoRequest("María Ciudadana", CORREO, fechaNacimiento, CLAVE,
                confirmarPassword, true, true, true);
    }
}
