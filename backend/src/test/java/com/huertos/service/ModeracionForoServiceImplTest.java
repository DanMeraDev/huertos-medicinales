package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.HiloForoModeracionDetalleResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.EstadoPublicacionesModeracion;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Rol;
import com.huertos.model.TipoPublicacionForo;
import com.huertos.model.Usuario;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.impl.ModeracionForoServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ModeracionForoServiceImplTest {

    private static final Instant INSTANTE = Instant.parse("2026-12-12T15:00:00Z");

    @Mock
    private ForoHiloRepository foroHiloRepository;

    @Mock
    private ForoMensajeRepository foroMensajeRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ModeracionForoServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(INSTANTE, ZoneOffset.UTC);
        service = new ModeracionForoServiceImpl(
                foroHiloRepository, foroMensajeRepository, usuarioRepository, clock);
    }

    @Test
    void ocultarHiloGuardaMotivoModeradorYFecha() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        ForoHilo hilo = crearHilo(10L, autor);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(foroHiloRepository.findById(10L)).thenReturn(Optional.of(hilo));

        service.ocultarHilo("msp@correo.com", 10L, new MotivoModeracionRequest("  Lenguaje inapropiado  "));

        assertThat(hilo.isOculto()).isTrue();
        assertThat(hilo.getMotivoOcultacion()).isEqualTo("Lenguaje inapropiado");
        assertThat(hilo.getModeradoPor()).isSameAs(moderador);
        assertThat(hilo.getModeradoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
        verify(foroHiloRepository).save(hilo);
    }

    @Test
    void ocultarMensajeGuardaMotivoModeradorYFecha() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        ForoMensaje mensaje = crearMensaje(20L, crearHilo(10L, autor), autor);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(foroMensajeRepository.findById(20L)).thenReturn(Optional.of(mensaje));

        service.ocultarMensaje("msp@correo.com", 20L, new MotivoModeracionRequest("Promoción no autorizada"));

        assertThat(mensaje.isOculto()).isTrue();
        assertThat(mensaje.getMotivoOcultacion()).isEqualTo("Promoción no autorizada");
        assertThat(mensaje.getModeradoPor()).isSameAs(moderador);
        assertThat(mensaje.getModeradoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
        verify(foroMensajeRepository).save(mensaje);
    }

    @Test
    void ocultarHiloYaOcultoLanzaReglaYNoModificaAuditoria() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        ForoHilo hilo = crearHilo(10L, autor);
        hilo.setOculto(true);
        hilo.setMotivoOcultacion("Motivo anterior");
        hilo.setModeradoPor(moderador);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(foroHiloRepository.findById(10L)).thenReturn(Optional.of(hilo));

        assertThatThrownBy(() -> service.ocultarHilo(
                "msp@correo.com", 10L, new MotivoModeracionRequest("Motivo nuevo")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La publicación ya está oculta");
        assertThat(hilo.getMotivoOcultacion()).isEqualTo("Motivo anterior");
        verify(foroHiloRepository, never()).save(any(ForoHilo.class));
    }

    @Test
    void ocultarHiloInexistenteLanzaNoEncontrado() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(foroHiloRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ocultarHilo(
                "msp@correo.com", 99L, new MotivoModeracionRequest("Motivo de prueba")))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La publicación indicada no existe");
    }

    @Test
    void ocultarMensajeInexistenteLanzaNoEncontrado() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(foroMensajeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ocultarMensaje(
                "msp@correo.com", 99L, new MotivoModeracionRequest("Motivo de prueba")))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La publicación indicada no existe");
    }

    @Test
    void suspenderUsuarioForoDesactivaYGuardaMotivoModeradorYFecha() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario objetivo = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(objetivo));

        service.suspenderUsuarioForo(
                "msp@correo.com", 1L, new MotivoModeracionRequest("  Publicaciones inapropiadas reiteradas  "));

        assertThat(objetivo.isActivo()).isFalse();
        assertThat(objetivo.getMotivoSuspension()).isEqualTo("Publicaciones inapropiadas reiteradas");
        assertThat(objetivo.getSuspendidoPor()).isSameAs(moderador);
        assertThat(objetivo.getSuspendidoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
        verify(usuarioRepository).save(objetivo);
    }

    @Test
    void suspenderRechazaCuentasQueNoSonUsuarioForo() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario objetivo = crearUsuario(2L, "Carlos Mendoza", Rol.TECNICO_SIS);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(objetivo));

        assertThatThrownBy(() -> service.suspenderUsuarioForo(
                "msp@correo.com", 2L, new MotivoModeracionRequest("Motivo de prueba")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Solo se pueden suspender cuentas de usuarios del foro");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void suspenderRechazaCuentaYaSuspendidaSinModificarAuditoria() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario objetivo = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        objetivo.setActivo(false);
        objetivo.setMotivoSuspension("Motivo anterior");
        objetivo.setSuspendidoPor(moderador);
        objetivo.setSuspendidoEn(LocalDateTime.of(2026, 12, 1, 10, 0));
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(objetivo));

        assertThatThrownBy(() -> service.suspenderUsuarioForo(
                "msp@correo.com", 1L, new MotivoModeracionRequest("Motivo nuevo")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La cuenta ya está suspendida");
        assertThat(objetivo.getMotivoSuspension()).isEqualTo("Motivo anterior");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void suspenderUsuarioInexistenteLanzaNoEncontrado() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(moderador));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.suspenderUsuarioForo(
                "msp@correo.com", 99L, new MotivoModeracionRequest("Motivo de prueba")))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El usuario indicado no existe");
    }

    @Test
    void listarPublicacionesTodasMezclaHilosYRespuestasOrdenadasPaginaYRecortaExtracto() {
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        ForoHilo hiloReciente = crearHilo(10L, autor);
        hiloReciente.setCreadoEn(LocalDateTime.of(2026, 12, 12, 10, 0));
        hiloReciente.setContenido("x".repeat(150));
        ForoHilo hiloAntiguo = crearHilo(11L, autor);
        hiloAntiguo.setCreadoEn(LocalDateTime.of(2026, 12, 12, 9, 0));
        ForoMensaje mensaje = crearMensaje(20L, hiloReciente, autor);
        mensaje.setCreadoEn(LocalDateTime.of(2026, 12, 12, 11, 0));
        when(foroHiloRepository.buscarParaModeracion(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(hiloReciente, hiloAntiguo)));
        when(foroMensajeRepository.buscarParaModeracion(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(mensaje)));

        PaginaResponse<PublicacionModeracionResponse> pagina =
                service.listarPublicaciones(EstadoPublicacionesModeracion.TODAS, 0, 2);

        assertThat(pagina.totalElementos()).isEqualTo(3);
        assertThat(pagina.totalPaginas()).isEqualTo(2);
        assertThat(pagina.contenido())
                .extracting(PublicacionModeracionResponse::tipo)
                .containsExactly(TipoPublicacionForo.RESPUESTA, TipoPublicacionForo.HILO);
        assertThat(pagina.contenido().get(0).tituloHilo()).isEqualTo("Consulta sobre el riego");
        assertThat(pagina.contenido().get(0).autorNombre()).isEqualTo("Ana T.");
        assertThat(pagina.contenido().get(1).extractoContenido()).hasSize(120);
    }

    @Test
    void listarPublicacionesOcultasExponeMotivoYModerador() {
        Usuario moderador = crearUsuario(9L, "María Pérez", Rol.TECNICO_MSP);
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        ForoHilo hiloOculto = crearHilo(10L, autor);
        hiloOculto.setCreadoEn(LocalDateTime.of(2026, 12, 12, 10, 0));
        hiloOculto.setOculto(true);
        hiloOculto.setMotivoOcultacion("Lenguaje inapropiado");
        hiloOculto.setModeradoPor(moderador);
        hiloOculto.setModeradoEn(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
        when(foroHiloRepository.buscarParaModeracion(eq(Boolean.TRUE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(hiloOculto)));
        when(foroMensajeRepository.buscarParaModeracion(eq(Boolean.TRUE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PaginaResponse<PublicacionModeracionResponse> pagina =
                service.listarPublicaciones(EstadoPublicacionesModeracion.OCULTAS, 0, 10);

        assertThat(pagina.contenido()).hasSize(1);
        assertThat(pagina.contenido().get(0).oculto()).isTrue();
        assertThat(pagina.contenido().get(0).motivoOcultacion()).isEqualTo("Lenguaje inapropiado");
        assertThat(pagina.contenido().get(0).moderadoPorNombre()).isEqualTo("María P.");
        assertThat(pagina.contenido().get(0).moderadoEn())
                .isEqualTo(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
    }

    @Test
    void listarPublicacionesVisiblesPideSoloNoOcultas() {
        when(foroHiloRepository.buscarParaModeracion(eq(Boolean.FALSE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(foroMensajeRepository.buscarParaModeracion(eq(Boolean.FALSE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PaginaResponse<PublicacionModeracionResponse> pagina =
                service.listarPublicaciones(EstadoPublicacionesModeracion.VISIBLES, 0, 10);

        assertThat(pagina.contenido()).isEmpty();
        assertThat(pagina.totalElementos()).isZero();
    }

    @Test
    void listarPublicacionesConPaginaEnormeAcotaLaPaginaAlMaximoYReportaLaEfectiva() {
        when(foroHiloRepository.buscarParaModeracion(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(foroMensajeRepository.buscarParaModeracion(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PaginaResponse<PublicacionModeracionResponse> pagina =
                service.listarPublicaciones(EstadoPublicacionesModeracion.TODAS, 100000, 50);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(foroHiloRepository).buscarParaModeracion(isNull(), pageableCaptor.capture());
        verify(foroMensajeRepository).buscarParaModeracion(isNull(), pageableCaptor.capture());
        assertThat(pageableCaptor.getAllValues())
                .allSatisfy(pageable -> assertThat(pageable.getPageSize()).isEqualTo(5050));
        assertThat(pagina.pagina()).isEqualTo(100);
        assertThat(pagina.tamanio()).isEqualTo(50);
    }

    @Test
    void obtenerDetalleHiloParaModeracionDevuelveAutorIdYEstadoDeActividadDeHiloYMensajes() {
        Usuario autorHilo = crearUsuario(5L, "María Paredes", Rol.USUARIO_FORO);
        autorHilo.setActivo(false);
        Usuario autorMensaje = crearUsuario(12L, "Rosa López", Rol.USUARIO_FORO);
        ForoHilo hilo = crearHilo(10L, autorHilo);
        hilo.setCreadoEn(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
        ForoMensaje mensaje = crearMensaje(20L, hilo, autorMensaje);
        mensaje.setCreadoEn(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));

        when(foroHiloRepository.findByIdAndOcultoFalse(10L)).thenReturn(Optional.of(hilo));
        when(foroMensajeRepository.findByHiloIdAndOcultoFalseOrderByCreadoEnAscIdAsc(10L))
                .thenReturn(List.of(mensaje));

        HiloForoModeracionDetalleResponse detalle = service.obtenerDetalleHiloParaModeracion(10L);

        assertThat(detalle.id()).isEqualTo(10L);
        assertThat(detalle.autorId()).isEqualTo(5L);
        assertThat(detalle.autorActivo()).isFalse();
        assertThat(detalle.mensajes()).hasSize(1);
        assertThat(detalle.mensajes().get(0).autorId()).isEqualTo(12L);
        assertThat(detalle.mensajes().get(0).autorActivo()).isTrue();
    }

    @Test
    void obtenerDetalleHiloParaModeracionInexistenteUOcultoLanzaNotFound() {
        when(foroHiloRepository.findByIdAndOcultoFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerDetalleHiloParaModeracion(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El hilo indicado no existe");
    }

    private Usuario crearUsuario(Long id, String nombre, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombreCompleto(nombre);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }

    private ForoHilo crearHilo(Long id, Usuario autor) {
        ForoHilo hilo = new ForoHilo();
        hilo.setId(id);
        hilo.setAutor(autor);
        hilo.setTitulo("Consulta sobre el riego");
        hilo.setContenido("Contenido de la consulta comunitaria");
        hilo.setCategoria(CategoriaForo.GENERAL);
        hilo.setOculto(false);
        return hilo;
    }

    private ForoMensaje crearMensaje(Long id, ForoHilo hilo, Usuario autor) {
        ForoMensaje mensaje = new ForoMensaje();
        mensaje.setId(id);
        mensaje.setHilo(hilo);
        mensaje.setAutor(autor);
        mensaje.setContenido("Contenido de la respuesta comunitaria");
        mensaje.setOculto(false);
        return mensaje;
    }
}
