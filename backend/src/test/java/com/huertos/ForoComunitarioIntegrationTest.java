package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;

import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.model.Rol;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ForoRegistroService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ForoComunitarioIntegrationTest {

    private static final String CORREO = "foro-v19@correo.com";
    private static final String CLAVE = "PasswordSegura2026";

    @Autowired
    private ForoRegistroService foroRegistroService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
    void laMigracionV19DejaIdentidadOpcionalYSinCambiarLaFechaDeNacimiento() {
        assertThat(esNullable("usuarios", "identificacion")).isTrue();
        assertThat(esNullable("usuarios", "genero")).isTrue();
        assertThat(esNullable("usuarios", "fecha_nacimiento")).isFalse();
        assertThat(existeColumna("usuarios", "suspendido_por_id")).isTrue();
        assertThat(existeColumna("usuarios", "suspendido_en")).isTrue();
        assertThat(existeColumna("usuarios", "motivo_suspension")).isTrue();
        assertThat(existeTabla("foro_hilos")).isTrue();
        assertThat(existeTabla("foro_mensajes")).isTrue();
    }

    @Test
    void registraUnUsuarioDelForoYPersisteHilosYMensaJes() {

        UsuarioDetalleResponse respuesta = foroRegistroService.registrar(new RegistrarUsuarioForoRequest(
                "María Ciudadana", CORREO, java.time.LocalDate.of(1995, 3, 20), CLAVE, CLAVE, true, true, true));

        assertThat(respuesta.rol()).isEqualTo(Rol.USUARIO_FORO);
        assertThat(respuesta.activo()).isTrue();
        assertThat(respuesta.requiereCambioClave()).isFalse();
        assertThat(respuesta.identificacion()).isNull();
        assertThat(respuesta.genero()).isNull();
        var guardado = usuarioRepository.findByCorreo(CORREO).orElseThrow();
        assertThat(passwordEncoder.matches(CLAVE, guardado.getPasswordHash())).isTrue();
        assertThat(guardado.getAceptaTerminosEn()).isNotNull();
        assertThat(guardado.getConsentimientoDatosEn()).isNotNull();
        assertThat(guardado.getAceptaReglasForoEn()).isNotNull();

        jdbcTemplate.update("INSERT INTO foro_hilos (autor_id, titulo, contenido, categoria) VALUES (?, ?, ?, ?)",
                guardado.getId(), "Plantas para el clima frío", "Comparto mi experiencia", "CULTIVO");
        Long hiloId = jdbcTemplate.queryForObject("SELECT id FROM foro_hilos WHERE autor_id = ?",
                Long.class, guardado.getId());
        jdbcTemplate.update("INSERT INTO foro_mensajes (hilo_id, autor_id, contenido) VALUES (?, ?, ?)",
                hiloId, guardado.getId(), "Gracias por compartir");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM foro_mensajes WHERE hilo_id = ?", Integer.class, hiloId)).isEqualTo(1);
    }

    private boolean esNullable(String tabla, String columna) {
        return "YES".equals(jdbcTemplate.queryForObject(
                "SELECT IS_NULLABLE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                String.class, tabla, columna));
    }

    private boolean existeColumna(String tabla, String columna) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, tabla, columna) > 0;
    }

    private boolean existeTabla(String tabla) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                Integer.class, tabla) > 0;
    }
}
