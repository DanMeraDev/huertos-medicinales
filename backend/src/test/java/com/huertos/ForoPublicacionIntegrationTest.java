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
import com.huertos.exception.DemasiadosIntentosException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.ForoHilo;
import com.huertos.model.Rol;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.service.ForoRegistroService;
import com.huertos.service.ForoService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
        List<String> correos = new ArrayList<>();
        correos.add(CORREO);
        for (int i = 1; i <= 8; i++) {
            correos.add(correoRespuesta(i));
        }
        for (String correo : correos) {
            jdbcTemplate.update("DELETE FROM foro_mensajes WHERE autor_id IN "
                    + "(SELECT id FROM usuarios WHERE correo = ?)", correo);
        }
        for (String correo : correos) {
            jdbcTemplate.update("DELETE FROM foro_hilos WHERE autor_id IN "
                    + "(SELECT id FROM usuarios WHERE correo = ?)", correo);
        }
        for (String correo : correos) {
            jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", correo);
        }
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

    @Test
    void publicacionesConcurrentesDelMismoUsuarioNoSuperanDiezPorHoraEnMariaDb() throws Exception {
        registrarUsuario(CORREO, "Lucía Andrade");

        for (int i = 1; i <= 9; i++) {
            foroService.crearHilo(CORREO, new CrearHiloForoRequest(
                    CategoriaForo.GENERAL,
                    "Consulta comunitaria número " + i,
                    "Contenido de la consulta comunitaria número " + i));
        }

        List<Callable<Object>> tareas = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int numero = i;
            tareas.add(() -> foroService.crearHilo(CORREO, new CrearHiloForoRequest(
                    CategoriaForo.GENERAL,
                    "Consulta concurrente número " + numero,
                    "Contenido de la consulta concurrente número " + numero)));
        }

        List<Object> resultados = ejecutarEnParalelo(tareas);

        assertThat(resultados.stream().filter(resultado -> !(resultado instanceof Exception)).count())
                .isEqualTo(1);
        assertThat(resultados.stream().filter(DemasiadosIntentosException.class::isInstance).count())
                .isEqualTo(4);
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM foro_hilos WHERE autor_id IN "
                        + "(SELECT id FROM usuarios WHERE correo = ?)",
                Long.class, CORREO);
        assertThat(total).isEqualTo(10);
    }

    @Test
    void respuestasConcurrentesAlMismoHiloDeUsuariosDistintosNoTerminanEnDeadlockEnMariaDb() throws Exception {
        registrarUsuario(CORREO, "Lucía Andrade");
        HiloForoDetalleResponse hilo = foroService.crearHilo(CORREO, new CrearHiloForoRequest(
                CategoriaForo.GENERAL,
                "Consulta para respuestas concurrentes",
                "Contenido de la consulta para respuestas concurrentes"));

        List<Callable<Object>> tareas = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            String correoRespuesta = correoRespuesta(i);
            registrarUsuario(correoRespuesta, "Persona Respuesta " + i);
            tareas.add(() -> foroService.responderHilo(
                    correoRespuesta, hilo.id(), new CrearMensajeForoRequest("Respuesta concurrente de prueba.")));
        }

        List<Object> resultados = ejecutarEnParalelo(tareas);

        assertThat(resultados).noneMatch(resultado -> resultado instanceof Exception);
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM foro_mensajes WHERE hilo_id = ?", Long.class, hilo.id());
        assertThat(total).isEqualTo(8);
    }

    private void registrarUsuario(String correo, String nombre) {
        foroRegistroService.registrar(new RegistrarUsuarioForoRequest(
                nombre,
                correo,
                LocalDate.of(1992, 5, 10),
                "PasswordSegura2026",
                "PasswordSegura2026",
                true,
                true,
                true));
    }

    private String correoRespuesta(int numero) {
        return "foro-respuesta-" + numero + "@correo.com";
    }

    private List<Object> ejecutarEnParalelo(List<Callable<Object>> tareas) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(tareas.size());
        try {
            CountDownLatch inicio = new CountDownLatch(1);
            List<Future<Object>> futuros = new ArrayList<>();
            for (Callable<Object> tarea : tareas) {
                futuros.add(executor.submit(() -> {
                    inicio.await();
                    return tarea.call();
                }));
            }
            inicio.countDown();

            List<Object> resultados = new ArrayList<>();
            for (Future<Object> futuro : futuros) {
                try {
                    resultados.add(futuro.get(60, TimeUnit.SECONDS));
                } catch (ExecutionException e) {
                    resultados.add(e.getCause());
                }
            }
            return resultados;
        } finally {
            executor.shutdownNow();
        }
    }
}
