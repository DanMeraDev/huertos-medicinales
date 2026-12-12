package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.LoginRequest;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.exception.CuentaInactivaException;
import com.huertos.exception.DemasiadosIntentosException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.EstadoPublicacionesModeracion;
import com.huertos.model.TipoPublicacionForo;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.AuthService;
import com.huertos.service.ForoRegistroService;
import com.huertos.service.ForoService;
import com.huertos.service.ModeracionForoService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ForoModeracionIntegrationTest {

    private static final String CORREO_CIUDADANO = "foro-cu03-ciudadano@correo.com";
    private static final String CORREO_MSP = "foro-cu03-msp@correo.com";
    private static final String CLAVE = "PasswordSegura2026";

    @Autowired
    private ForoRegistroService foroRegistroService;

    @Autowired
    private ForoService foroService;

    @Autowired
    private ModeracionForoService moderacionForoService;

    @Autowired
    private AuthService authService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ForoHiloRepository foroHiloRepository;

    @Autowired
    private ForoMensajeRepository foroMensajeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("DELETE FROM foro_mensajes WHERE autor_id IN "
                + "(SELECT id FROM usuarios WHERE correo IN (?, ?))", CORREO_CIUDADANO, CORREO_MSP);
        jdbcTemplate.update("DELETE FROM foro_hilos WHERE autor_id IN "
                + "(SELECT id FROM usuarios WHERE correo IN (?, ?))", CORREO_CIUDADANO, CORREO_MSP);
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO_CIUDADANO);
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO_MSP);
    }

    @Test
    void onceavaPublicacionEnLaHoraLanza429EnMariaDb() {
        registrarCiudadano();

        for (int i = 1; i <= 10; i++) {
            foroService.crearHilo(CORREO_CIUDADANO, new CrearHiloForoRequest(
                    CategoriaForo.GENERAL,
                    "Consulta comunitaria número " + i,
                    "Contenido de la consulta comunitaria número " + i));
        }

        assertThatThrownBy(() -> foroService.crearHilo(CORREO_CIUDADANO, new CrearHiloForoRequest(
                CategoriaForo.GENERAL,
                "Consulta comunitaria once",
                "Contenido de la consulta comunitaria once")))
                .isInstanceOf(DemasiadosIntentosException.class)
                .hasMessage("Alcanzaste el límite de 10 publicaciones por hora. Intenta nuevamente más tarde.");
    }

    @Test
    void ocultarHiloYMensajeConMotivoLosSacaDeLaVistaPublicaYGuardaAuditoria() {
        registrarCiudadano();
        Usuario moderador = crearModerador();

        HiloForoDetalleResponse hilo = foroService.crearHilo(CORREO_CIUDADANO, new CrearHiloForoRequest(
                CategoriaForo.PLANTAS_MEDICINALES,
                "Infusión de manzanilla",
                "¿Qué dosis recomiendan para preparar infusión de manzanilla fresca?"));
        MensajeForoResponse respuesta = foroService.responderHilo(
                CORREO_CIUDADANO,
                hilo.id(),
                new CrearMensajeForoRequest("Se recomienda una cucharada de flores por taza."));

        moderacionForoService.ocultarMensaje(
                CORREO_MSP, respuesta.id(), new MotivoModeracionRequest("Promoción no autorizada"));

        ForoMensaje mensajeOculto = foroMensajeRepository.findById(respuesta.id()).orElseThrow();
        assertThat(mensajeOculto.isOculto()).isTrue();
        assertThat(mensajeOculto.getMotivoOcultacion()).isEqualTo("Promoción no autorizada");
        assertThat(mensajeOculto.getModeradoPor().getId()).isEqualTo(moderador.getId());
        assertThat(mensajeOculto.getModeradoEn()).isNotNull();
        assertThat(foroService.obtenerDetalleHiloPublico(hilo.id()).mensajes()).isEmpty();

        moderacionForoService.ocultarHilo(
                CORREO_MSP, hilo.id(), new MotivoModeracionRequest("Lenguaje inapropiado"));

        ForoHilo hiloOculto = foroHiloRepository.findById(hilo.id()).orElseThrow();
        assertThat(hiloOculto.isOculto()).isTrue();
        assertThat(hiloOculto.getMotivoOcultacion()).isEqualTo("Lenguaje inapropiado");
        assertThat(hiloOculto.getModeradoPor().getId()).isEqualTo(moderador.getId());
        assertThat(hiloOculto.getModeradoEn()).isNotNull();
        assertThat(foroService.listarHilosPublicos("manzanilla", CategoriaForo.PLANTAS_MEDICINALES, 0, 10)
                        .contenido())
                .noneMatch(resumen -> resumen.id().equals(hilo.id()));
        assertThatThrownBy(() -> foroService.obtenerDetalleHiloPublico(hilo.id()))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El hilo indicado no existe");
    }

    @Test
    void suspenderUsuarioForoGuardaAuditoriaYBloqueaElLogin() {
        Usuario ciudadano = registrarCiudadano();
        Usuario moderador = crearModerador();
        assertThat(authService.iniciarSesion(new LoginRequest(CORREO_CIUDADANO, CLAVE)).token()).isNotBlank();

        moderacionForoService.suspenderUsuarioForo(
                CORREO_MSP, ciudadano.getId(), new MotivoModeracionRequest("Publicaciones inapropiadas reiteradas"));

        Usuario suspendido = usuarioRepository.findById(ciudadano.getId()).orElseThrow();
        assertThat(suspendido.isActivo()).isFalse();
        assertThat(suspendido.getMotivoSuspension()).isEqualTo("Publicaciones inapropiadas reiteradas");
        assertThat(suspendido.getSuspendidoPor().getId()).isEqualTo(moderador.getId());
        assertThat(suspendido.getSuspendidoEn()).isNotNull();
        assertThatThrownBy(() -> authService.iniciarSesion(new LoginRequest(CORREO_CIUDADANO, CLAVE)))
                .isInstanceOf(CuentaInactivaException.class)
                .hasMessage("Esta cuenta se encuentra inactiva. Comuníquese con la administración del sistema");
    }

    @Test
    void listarPublicacionesParaModeracionFiltraPorEstadoEnMariaDb() {
        registrarCiudadano();
        crearModerador();

        HiloForoDetalleResponse hilo = foroService.crearHilo(CORREO_CIUDADANO, new CrearHiloForoRequest(
                CategoriaForo.PLANTAS_MEDICINALES,
                "Infusión de manzanilla",
                "¿Qué dosis recomiendan para preparar infusión de manzanilla fresca?"));
        MensajeForoResponse respuesta = foroService.responderHilo(
                CORREO_CIUDADANO,
                hilo.id(),
                new CrearMensajeForoRequest("Se recomienda una cucharada de flores por taza."));
        moderacionForoService.ocultarMensaje(
                CORREO_MSP, respuesta.id(), new MotivoModeracionRequest("Promoción no autorizada"));

        PaginaResponse<PublicacionModeracionResponse> todas =
                moderacionForoService.listarPublicaciones(EstadoPublicacionesModeracion.TODAS, 0, 10);
        assertThat(todas.totalElementos()).isEqualTo(2);
        assertThat(todas.contenido())
                .extracting(PublicacionModeracionResponse::tipo)
                .containsExactlyInAnyOrder(TipoPublicacionForo.HILO, TipoPublicacionForo.RESPUESTA);

        PaginaResponse<PublicacionModeracionResponse> ocultas =
                moderacionForoService.listarPublicaciones(EstadoPublicacionesModeracion.OCULTAS, 0, 10);
        assertThat(ocultas.contenido()).hasSize(1);
        assertThat(ocultas.contenido().get(0).tipo()).isEqualTo(TipoPublicacionForo.RESPUESTA);
        assertThat(ocultas.contenido().get(0).motivoOcultacion()).isEqualTo("Promoción no autorizada");
        assertThat(ocultas.contenido().get(0).moderadoPorNombre()).isEqualTo("Técnica M.");
        assertThat(ocultas.contenido().get(0).tituloHilo()).isEqualTo("Infusión de manzanilla");

        PaginaResponse<PublicacionModeracionResponse> visibles =
                moderacionForoService.listarPublicaciones(EstadoPublicacionesModeracion.VISIBLES, 0, 10);
        assertThat(visibles.contenido()).hasSize(1);
        assertThat(visibles.contenido().get(0).tipo()).isEqualTo(TipoPublicacionForo.HILO);
    }

    private Usuario registrarCiudadano() {
        foroRegistroService.registrar(new RegistrarUsuarioForoRequest(
                "Lucía Andrade",
                CORREO_CIUDADANO,
                LocalDate.of(1992, 5, 10),
                CLAVE,
                CLAVE,
                true,
                true,
                true));
        return usuarioRepository.findByCorreo(CORREO_CIUDADANO).orElseThrow();
    }

    private Usuario crearModerador() {
        Usuario moderador = new Usuario();
        moderador.setNombreCompleto("Técnica MSP");
        moderador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        moderador.setCorreo(CORREO_MSP);
        moderador.setPasswordHash(passwordEncoder.encode(CLAVE));
        moderador.setRol(Rol.TECNICO_MSP);
        moderador.setActivo(true);
        moderador.setRequiereCambioClave(false);
        moderador.setCreadoEn(LocalDateTime.now());
        return usuarioRepository.save(moderador);
    }
}
