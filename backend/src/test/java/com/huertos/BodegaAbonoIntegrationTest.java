package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.huertos.dto.AbonoResponse;
import com.huertos.dto.IngresoAbonoResponse;
import com.huertos.dto.ReducirCantidadAbonoRequest;
import com.huertos.dto.RegistrarIngresoAbonoRequest;
import com.huertos.exception.ConflictoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.UnidadAbono;
import com.huertos.service.BodegaService;
import java.math.BigDecimal;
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
class BodegaAbonoIntegrationTest {

    private static final String CORREO = "bodega.abonos@correo.com";
    private static final int INGRESOS_SIMULTANEOS = 4;

    @Autowired
    private BodegaService bodegaService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long comunidadId;

    @BeforeEach
    void guardarComunidad() {
        jdbcTemplate.update("""
                INSERT INTO usuarios (nombre_completo, identificacion, fecha_nacimiento, genero, correo, password_hash, rol)
                VALUES ('Dolores Cacuango', '1710034098', '1985-09-10', 'FEMENINO', ?, 'hash', 'RESPONSABLE_COMUNIDAD')
                """, CORREO);
        Long responsableId = jdbcTemplate.queryForObject(
                "SELECT id FROM usuarios WHERE correo = ?", Long.class, CORREO);
        jdbcTemplate.update("""
                INSERT INTO comunidades
                    (nombre, tipo_organizacion, provincia, parroquia, direccion,
                     telefono_contacto, correo_contacto, responsable_id)
                VALUES ('Bodega Abonos Integración', 'BARRIO', 'Pichincha', 'Cayambe', 'Calle 3',
                        '0991234501', 'abonos@correo.com', ?)
                """, responsableId);
        comunidadId = jdbcTemplate.queryForObject(
                "SELECT id FROM comunidades WHERE responsable_id = ?", Long.class, responsableId);
    }

    @AfterEach
    void borrarDatos() {
        jdbcTemplate.update("DELETE FROM bodega_abonos WHERE comunidad_id = ?", comunidadId);
        jdbcTemplate.update("DELETE FROM comunidades WHERE id = ?", comunidadId);
        jdbcTemplate.update("DELETE FROM usuarios WHERE correo = ?", CORREO);
    }

    @Test
    void laMigracionCreaLaTablaConSusRestricciones() {
        List<String> restricciones = jdbcTemplate.queryForList("""
                SELECT constraint_name FROM information_schema.table_constraints
                WHERE table_schema = DATABASE() AND table_name = 'bodega_abonos'
                """, String.class);

        assertThat(restricciones).contains(
                "fk_bodega_abonos_comunidad",
                "uk_bodega_abonos_comunidad_categoria_nombre",
                "ck_bodega_abonos_cantidad");
    }

    @Test
    void nombresQueSoloCambianEnMayusculasTildesOEspaciosTerminanEnUnSoloRegistroYConservanDecimales() {
        IngresoAbonoResponse primero = registrar("bokashi", new BigDecimal("10.25"));
        IngresoAbonoResponse segundo = registrar("Bokashi", new BigDecimal("5.50"));
        IngresoAbonoResponse tercero = registrar(" Bokashí ", new BigDecimal("2.25"));

        assertThat(primero.nueva()).isTrue();
        assertThat(segundo.nueva()).isFalse();
        assertThat(tercero.nueva()).isFalse();
        assertThat(tercero.abono().id()).isEqualTo(primero.abono().id());
        assertThat(tercero.abono().cantidad()).isEqualByComparingTo("18.00");
        assertThat(contarRegistros()).isEqualTo(1);
        assertThat(cantidadGuardada(primero.abono().id())).isEqualByComparingTo("18.00");
    }

    @Test
    void elCheckRechazaUnaCantidadNegativa() {
        Long id = registrar("Humus", new BigDecimal("1.00")).abono().id();

        assertThatThrownBy(() -> jdbcTemplate.update(
                "UPDATE bodega_abonos SET cantidad = -0.01 WHERE id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void lasCoincidenciasNoDistinguenMayusculasNiTildesYRespetanLaCategoria() {
        registrar("Bokashi", new BigDecimal("10.00"));
        bodegaService.registrarIngresoAbono(CORREO, new RegistrarIngresoAbonoRequest(
                CategoriaAbono.COMPOST, "Compost vegetal", UnidadAbono.KILOGRAMOS, null, new BigDecimal("15.00")));

        assertThat(bodegaService.buscarCoincidenciasAbono(CORREO, CategoriaAbono.ABONO_ORGANICO, "BOK"))
                .extracting(AbonoResponse::nombre).containsExactly("Bokashi");
        assertThat(bodegaService.buscarCoincidenciasAbono(CORREO, CategoriaAbono.COMPOST, "veg"))
                .extracting(AbonoResponse::nombre).containsExactly("Compost vegetal");
    }

    @Test
    void dosIngresosSimultaneosAlMismoAbonoSumanAmbos() throws Exception {
        Long id = registrar("Biol", new BigDecimal("1.50")).abono().id();

        List<Throwable> errores = ingresarALaVez("Biol", new BigDecimal("2.25"));

        assertThat(errores).isEmpty();
        assertThat(cantidadGuardada(id)).isEqualByComparingTo("10.50");
        assertThat(contarRegistros()).isEqualTo(1);
    }

    @Test
    void creacionesSimultaneasDelMismoNombreDejanUnRegistroYCadaIngresoSumaORecibeConflicto() throws Exception {
        List<Throwable> errores = ingresarALaVez("Compost nuevo", new BigDecimal("1.50"));

        assertThat(errores).allSatisfy(error -> assertThat(error)
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso"));
        assertThat(contarRegistros()).isEqualTo(1);
    }

    @Test
    void dosReduccionesSimultaneasQueSuperanElStockNoDejanCantidadNegativa() throws Exception {
        Long id = registrar("Compost concurrencia", new BigDecimal("5.50")).abono().id();
        CountDownLatch salida = new CountDownLatch(1);
        Callable<AbonoResponse> reducir = () -> {
            salida.await();
            return bodegaService.reducirCantidadAbono(
                    CORREO, id, new ReducirCantidadAbonoRequest(new BigDecimal("3.25")));
        };
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        List<Future<AbonoResponse>> resultados = List.of(hilos.submit(reducir), hilos.submit(reducir));
        salida.countDown();

        int exitos = 0;
        List<Throwable> errores = new ArrayList<>();
        for (Future<AbonoResponse> resultado : resultados) {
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
                        .hasMessage("Solo hay 2.25 kg en bodega. No se puede reducir más de esa cantidad"));
        assertThat(cantidadGuardada(id)).isEqualByComparingTo("2.25");
    }

    private List<Throwable> ingresarALaVez(String nombre, BigDecimal cantidad) throws InterruptedException {
        CountDownLatch salida = new CountDownLatch(1);
        Callable<Object> ingresar = () -> {
            salida.await();
            return registrar(nombre, cantidad);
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

    private IngresoAbonoResponse registrar(String nombre, BigDecimal cantidad) {
        return bodegaService.registrarIngresoAbono(CORREO, new RegistrarIngresoAbonoRequest(
                CategoriaAbono.ABONO_ORGANICO, nombre, UnidadAbono.KILOGRAMOS, null, cantidad));
    }

    private Integer contarRegistros() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM bodega_abonos WHERE comunidad_id = ?", Integer.class, comunidadId);
    }

    private BigDecimal cantidadGuardada(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT cantidad FROM bodega_abonos WHERE id = ?", BigDecimal.class, id);
    }
}
