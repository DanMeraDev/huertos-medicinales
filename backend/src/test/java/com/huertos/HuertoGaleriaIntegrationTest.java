package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.huertos.dto.MedioHuertoResponse;
import com.huertos.dto.RegistrarVideoHuertoRequest;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.repository.HuertoMultimediaRepository;
import com.huertos.service.HuertoGaleriaService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class HuertoGaleriaIntegrationTest {

    private static final String CORREO = "galeria-test@correo.com";

    @Autowired
    private HuertoGaleriaService huertoGaleriaService;

    @Autowired
    private HuertoMultimediaRepository huertoMultimediaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long huertoId;
    private Long comunidadId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("""
                INSERT INTO usuarios (nombre_completo, identificacion, fecha_nacimiento, genero, correo, password_hash, rol)
                VALUES ('Responsable Galería', '1712345679', '1995-04-10', 'FEMENINO', ?, 'hash', 'RESPONSABLE_COMUNIDAD')
                """, CORREO);
        Long responsableId = jdbcTemplate.queryForObject(
                "SELECT id FROM usuarios WHERE correo = ?", Long.class, CORREO);
        jdbcTemplate.update("""
                INSERT INTO comunidades
                    (nombre, tipo_organizacion, provincia, parroquia, direccion,
                     telefono_contacto, correo_contacto, responsable_id)
                VALUES ('Comunidad Galería Test', 'BARRIO', 'Pichincha', 'Calderón', 'Calle A',
                        '0991112233', 'galeria@correo.com', ?)
                """, responsableId);
        comunidadId = jdbcTemplate.queryForObject(
                "SELECT id FROM comunidades WHERE responsable_id = ?", Long.class, responsableId);
        jdbcTemplate.update("""
                INSERT INTO huertos (comunidad_id, nombre_huerto, latitud, longitud, tipo_huerto, diseno_principal)
                VALUES (?, 'Huerto Galería Test', -0.1807, -78.4678, 'INTEGRAL', 'VERTICAL')
                """, comunidadId);
        huertoId = jdbcTemplate.queryForObject(
                "SELECT id FROM huertos WHERE comunidad_id = ?", Long.class, comunidadId);
    }

    @AfterEach
    void tearDown() {
        if (huertoId != null) {
            jdbcTemplate.update("DELETE FROM huerto_multimedia WHERE huerto_id = ?", huertoId);
            jdbcTemplate.update("DELETE FROM huertos WHERE id = ?", huertoId);
        }
        if (comunidadId != null) {
            jdbcTemplate.update("DELETE FROM comunidades WHERE id = ?", comunidadId);
        }
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO);
    }

    @Test
    void migracionV18ValidaChecksDeTipoYContenidoYForeignKey() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO huerto_multimedia (huerto_id, tipo, ruta_foto, youtube_video_id, orden) VALUES (?, 'OTRO', 'huertos/a.jpg', NULL, 1)",
                huertoId))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO huerto_multimedia (huerto_id, tipo, ruta_foto, youtube_video_id, orden) VALUES (?, 'FOTO', NULL, NULL, 1)",
                huertoId))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO huerto_multimedia (huerto_id, tipo, ruta_foto, youtube_video_id, orden) VALUES (999999, 'YOUTUBE', NULL, 'dQw4w9WgXcQ', 1)"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void limiteDeDiezSeRespetaBajoConcurrenciaConBloqueoPesimista() throws Exception {
        for (int i = 1; i <= 9; i++) {
            String id = String.format("vid0000000%d", i);
            huertoGaleriaService.registrarVideo(
                    CORREO, new RegistrarVideoHuertoRequest("https://youtu.be/" + id, null));
        }

        CountDownLatch salida = new CountDownLatch(1);
        Callable<MedioHuertoResponse> decimoA = () -> {
            salida.await();
            return huertoGaleriaService.registrarVideo(
                    CORREO, new RegistrarVideoHuertoRequest("https://youtu.be/vid00000010", null));
        };
        Callable<MedioHuertoResponse> decimoB = () -> {
            salida.await();
            return huertoGaleriaService.registrarVideo(
                    CORREO, new RegistrarVideoHuertoRequest("https://youtu.be/vid00000011", null));
        };

        ExecutorService hilos = Executors.newFixedThreadPool(2);
        List<Future<MedioHuertoResponse>> resultados = List.of(hilos.submit(decimoA), hilos.submit(decimoB));
        salida.countDown();

        int exitos = 0;
        List<Throwable> errores = new ArrayList<>();
        for (Future<MedioHuertoResponse> resultado : resultados) {
            try {
                resultado.get();
                exitos++;
            } catch (ExecutionException e) {
                errores.add(e.getCause());
            }
        }
        hilos.shutdown();

        assertThat(exitos).isEqualTo(1);
        assertThat(errores).hasSize(1)
                .allSatisfy(error -> assertThat(error)
                        .isInstanceOf(ReglaNegocioException.class)
                        .hasMessage("La galería del huerto alcanzó el límite máximo de 10 elementos multimedia"));
        assertThat(huertoMultimediaRepository.countByHuertoId(huertoId)).isEqualTo(10);
    }
}
