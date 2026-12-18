package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.huertos.dto.HerramientaResponse;
import com.huertos.dto.IngresoHerramientaResponse;
import com.huertos.dto.ReducirCantidadHerramientaRequest;
import com.huertos.dto.RegistrarIngresoHerramientaRequest;
import com.huertos.exception.ConflictoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.service.BodegaService;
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
class BodegaHerramientaIntegrationTest {

    private static final String CORREO = "bodega.herramientas@correo.com";
    private static final int INGRESOS_SIMULTANEOS = 4;
    private static final int RONDAS_DE_CREACION = 5;

    @Autowired
    private BodegaService bodegaService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long comunidadId;

    @BeforeEach
    void guardarComunidad() {
        jdbcTemplate.update("""
                INSERT INTO usuarios (nombre_completo, identificacion, fecha_nacimiento, genero, correo, password_hash, rol)
                VALUES ('Tránsito Amaguaña', '1710034099', '1985-09-10', 'FEMENINO', ?, 'hash', 'RESPONSABLE_COMUNIDAD')
                """, CORREO);
        Long responsableId = jdbcTemplate.queryForObject(
                "SELECT id FROM usuarios WHERE correo = ?", Long.class, CORREO);
        jdbcTemplate.update("""
                INSERT INTO comunidades
                    (nombre, tipo_organizacion, provincia, parroquia, direccion,
                     telefono_contacto, correo_contacto, responsable_id)
                VALUES ('Bodega Herramientas Integración', 'BARRIO', 'Pichincha', 'Cayambe', 'Calle 2',
                        '0991234500', 'bodega@correo.com', ?)
                """, responsableId);
        comunidadId = jdbcTemplate.queryForObject(
                "SELECT id FROM comunidades WHERE responsable_id = ?", Long.class, responsableId);
    }

    @AfterEach
    void borrarDatos() {
        jdbcTemplate.update("DELETE FROM bodega_herramientas WHERE comunidad_id = ?", comunidadId);
        jdbcTemplate.update("DELETE FROM comunidades WHERE id = ?", comunidadId);
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO);
    }

    @Test
    void laMigracionCreaLaTablaConSusRestricciones() {
        List<String> restricciones = jdbcTemplate.queryForList("""
                SELECT constraint_name FROM information_schema.table_constraints
                WHERE table_schema = DATABASE() AND table_name = 'bodega_herramientas'
                """, String.class);

        assertThat(restricciones).contains(
                "fk_bodega_herramientas_comunidad",
                "uk_bodega_herramientas_comunidad_categoria_nombre",
                "ck_bodega_herramientas_cantidad");
    }

    @Test
    void nombresQueSoloCambianEnMayusculasTildesOEspaciosTerminanEnUnSoloRegistro() {
        IngresoHerramientaResponse primero = registrar("pala", 2);
        IngresoHerramientaResponse segundo = registrar("Pala", 3);
        IngresoHerramientaResponse tercero = registrar(" Palá ", 5);

        assertThat(primero.nueva()).isTrue();
        assertThat(segundo.nueva()).isFalse();
        assertThat(tercero.nueva()).isFalse();
        assertThat(tercero.herramienta().id()).isEqualTo(primero.herramienta().id());
        assertThat(tercero.herramienta().cantidad()).isEqualTo(10);
        assertThat(contarRegistros()).isEqualTo(1);
        assertThat(cantidadGuardada(primero.herramienta().id())).isEqualTo(10);
    }

    @Test
    void elCheckRechazaUnaCantidadNegativa() {
        Long id = registrar("Regadera", 1).herramienta().id();

        assertThatThrownBy(() -> jdbcTemplate.update(
                "UPDATE bodega_herramientas SET cantidad = -1 WHERE id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void lasCoincidenciasNoDistinguenMayusculasNiTildesYRespetanLaCategoria() {
        registrar("Palá", 1);
        registrar("Rastrillo", 1);
        bodegaService.registrarIngresoHerramienta(CORREO,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.IMPLEMENTO, "Tornillo", 50));

        assertThat(bodegaService.buscarCoincidenciasHerramienta(CORREO, CategoriaHerramienta.HERRAMIENTA, "PA"))
                .extracting(HerramientaResponse::nombre).containsExactly("Palá");
        assertThat(bodegaService.buscarCoincidenciasHerramienta(CORREO, CategoriaHerramienta.HERRAMIENTA, "illo"))
                .extracting(HerramientaResponse::nombre).containsExactly("Rastrillo");
        assertThat(bodegaService.buscarCoincidenciasHerramienta(CORREO, CategoriaHerramienta.IMPLEMENTO, "illo"))
                .extracting(HerramientaResponse::nombre).containsExactly("Tornillo");
    }

    @Test
    void dosIngresosSimultaneosALaMismaHerramientaSumanAmbos() throws Exception {
        Long id = registrar("Azadón", 1).herramienta().id();

        List<Throwable> errores = ingresarALaVez("Azadón");

        assertThat(errores).isEmpty();
        assertThat(cantidadGuardada(id)).isEqualTo(1 + INGRESOS_SIMULTANEOS);
        assertThat(contarRegistros()).isEqualTo(1);
    }

    @Test
    void creacionesSimultaneasDelMismoNombreDejanUnRegistroYCadaIngresoSumaORecibeConflicto() throws Exception {
        for (int ronda = 1; ronda <= RONDAS_DE_CREACION; ronda++) {
            String nombre = "Carretilla " + ronda;

            List<Throwable> errores = ingresarALaVez(nombre);

            assertThat(errores).allSatisfy(error -> assertThat(error)
                    .isInstanceOf(ConflictoException.class)
                    .hasMessage("Esta herramienta se acaba de registrar. Vuelve a buscarla para sumar el ingreso"));
            assertThat(contarRegistros()).isEqualTo(ronda);
            assertThat(cantidadGuardadaDe(nombre)).isEqualTo(INGRESOS_SIMULTANEOS - errores.size());
        }
    }

    @Test
    void dosReduccionesSimultaneasQueSuperanElStockNoDejanCantidadNegativa() throws Exception {
        Long id = registrar("Machete", 5).herramienta().id();
        CountDownLatch salida = new CountDownLatch(1);
        Callable<HerramientaResponse> reducir = () -> {
            salida.await();
            return bodegaService.reducirCantidadHerramienta(
                    CORREO, id, new ReducirCantidadHerramientaRequest(3));
        };
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        List<Future<HerramientaResponse>> resultados = List.of(hilos.submit(reducir), hilos.submit(reducir));
        salida.countDown();

        int exitos = 0;
        List<Throwable> errores = new ArrayList<>();
        for (Future<HerramientaResponse> resultado : resultados) {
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
                        .hasMessage("Solo hay 2 en bodega. No se puede reducir más de esa cantidad"));
        assertThat(cantidadGuardada(id)).isEqualTo(2);
    }

    private List<Throwable> ingresarALaVez(String nombre) throws InterruptedException {
        CountDownLatch salida = new CountDownLatch(1);
        Callable<Object> ingresar = () -> {
            salida.await();
            return registrar(nombre, 1);
        };
        ExecutorService hilos = Executors.newFixedThreadPool(INGRESOS_SIMULTANEOS);
        List<Future<Object>> resultados = new ArrayList<>();
        for (int i = 0; i < INGRESOS_SIMULTANEOS; i++) {
            resultados.add(hilos.submit(ingresar));
        }
        salida.countDown();
        List<Throwable> errores = new ArrayList<>();
        for (Future<Object> resultado : resultados) {
            try {
                resultado.get();
            } catch (ExecutionException e) {
                errores.add(e.getCause());
            }
        }
        hilos.shutdown();
        return errores;
    }

    private IngresoHerramientaResponse registrar(String nombre, int cantidad) {
        return bodegaService.registrarIngresoHerramienta(CORREO,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, nombre, cantidad));
    }

    private Integer contarRegistros() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM bodega_herramientas WHERE comunidad_id = ?", Integer.class, comunidadId);
    }

    private Integer cantidadGuardada(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT cantidad FROM bodega_herramientas WHERE id = ?", Integer.class, id);
    }

    private Integer cantidadGuardadaDe(String nombre) {
        return jdbcTemplate.queryForObject(
                "SELECT cantidad FROM bodega_herramientas WHERE comunidad_id = ? AND nombre = ?",
                Integer.class, comunidadId, nombre);
    }
}
