package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.HiloForoResumenResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.ForoHilo;
import com.huertos.model.Rol;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.service.ForoRegistroService;
import com.huertos.service.ForoService;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ForoPublicacionIntegrationTest {

    private static final String CORREO = "foro-cu02@correo.com";

    @Autowired
    private ForoRegistroService foroRegistroService;

    @Autowired
    private ForoService foroService;

    @Autowired
    private ForoHiloRepository foroHiloRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("DELETE FROM foro_mensajes WHERE autor_id IN "
                + "(SELECT id FROM usuarios WHERE correo = ?)", CORREO);
        jdbcTemplate.update("DELETE FROM foro_hilos WHERE autor_id IN "
                + "(SELECT id FROM usuarios WHERE correo = ?)", CORREO);
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO);
    }

    @Test
    void creaConsultaRespondeFiltraYRespetaHilosOcultosEnMariaDb() {
        foroRegistroService.registrar(new RegistrarUsuarioForoRequest(
                "Lucía Andrade",
                CORREO,
                LocalDate.of(1992, 5, 10),
                "PasswordSegura2026",
                "PasswordSegura2026",
                true,
                true,
                true));

        HiloForoDetalleResponse hilo = foroService.crearHilo(
                CORREO,
                new CrearHiloForoRequest(
                        CategoriaForo.PLANTAS_MEDICINALES,
                        "Infusión de manzanilla",
                        "¿Qué dosis recomiendan para preparar infusión de manzanilla fresca?"));

        MensajeForoResponse respuesta = foroService.responderHilo(
                CORREO,
                hilo.id(),
                new CrearMensajeForoRequest("Se recomienda una cucharada de flores por taza."));

        assertThat(respuesta.autorNombre()).isEqualTo("Lucía A.");
        assertThat(respuesta.autorRol()).isEqualTo(Rol.USUARIO_FORO);

        PaginaResponse<HiloForoResumenResponse> pagina =
                foroService.listarHilosPublicos("manzanilla", CategoriaForo.PLANTAS_MEDICINALES, 0, 10);
        assertThat(pagina.totalElementos()).isEqualTo(1);
        assertThat(pagina.contenido().get(0).numeroRespuestas()).isEqualTo(1L);

        HiloForoDetalleResponse detalle = foroService.obtenerDetalleHiloPublico(hilo.id());
        assertThat(detalle.mensajes()).hasSize(1);

        ForoHilo entidad = foroHiloRepository.findById(hilo.id()).orElseThrow();
        entidad.setOculto(true);
        foroHiloRepository.save(entidad);

        assertThat(foroService.listarHilosPublicos(null, null, 0, 10).contenido())
                .noneMatch(resumen -> resumen.id().equals(hilo.id()));
        assertThatThrownBy(() -> foroService.obtenerDetalleHiloPublico(hilo.id()))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El hilo indicado no existe");
    }
}
