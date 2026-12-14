package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class FuentesInformacionIntegrationTest {

    private static final String FUENTE_OFICIAL_MSP =
            "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.";
    private static final String FUENTE_ANTERIOR_PLANTAS =
            "Ministerio de Salud Pública del Ecuador. (2017). Plantas Medicinales del Ecuador. Quito: MSP.";
    private static final String FUENTE_ANTERIOR_SABERES =
            "Ministerio de Salud Pública del Ecuador. (2017). Saberes y Prácticas Tradicionales de Salud Ancestral. Quito: MSP.";
    private static final String FUENTE_EDITADA_POR_TECNICO =
            "Referencia bibliográfica personalizada del Técnico MSP.";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void ningunaPlantaNiNingunSaberQuedaSinFuenteInformacion() {
        Integer plantasSinFuente = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM plantas
                WHERE fuente_informacion IS NULL OR TRIM(fuente_informacion) = ''
                """, Integer.class);
        Integer saberesSinFuente = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM saberes_ancestrales
                WHERE fuente_informacion IS NULL OR TRIM(fuente_informacion) = ''
                """, Integer.class);

        assertThat(plantasSinFuente).isZero();
        assertThat(saberesSinFuente).isZero();
    }

    @Test
    void lasPlantasYSaberesDeLaSemillaRecibenSuFuenteDelMsp() {
        List<String> fuentesPlantas = jdbcTemplate.queryForList("""
                SELECT DISTINCT fuente_informacion FROM plantas
                WHERE fotografia_url LIKE 'plantas/%'
                """, String.class);
        List<String> fuentesSaberes = jdbcTemplate.queryForList("""
                SELECT DISTINCT fuente_informacion FROM saberes_ancestrales
                WHERE orden_paso BETWEEN 1 AND 11
                """, String.class);

        assertThat(fuentesPlantas).containsExactly(FUENTE_OFICIAL_MSP);
        assertThat(fuentesSaberes).containsExactly(FUENTE_OFICIAL_MSP);
    }

    @Test
    void laMigracionV20CorrigeLaCitaAnteriorSinSobrescribirLasEdiciones() throws IOException {
        List<Long> plantasSemilla = jdbcTemplate.queryForList("""
                SELECT id FROM plantas WHERE fotografia_url LIKE 'plantas/%' ORDER BY id LIMIT 2
                """, Long.class);
        List<Long> saberesSemilla = jdbcTemplate.queryForList("""
                SELECT id FROM saberes_ancestrales ORDER BY id LIMIT 2
                """, Long.class);

        jdbcTemplate.update("UPDATE plantas SET fuente_informacion = ? WHERE id = ?",
                FUENTE_ANTERIOR_PLANTAS, plantasSemilla.get(0));
        jdbcTemplate.update("UPDATE plantas SET fuente_informacion = ? WHERE id = ?",
                FUENTE_EDITADA_POR_TECNICO, plantasSemilla.get(1));
        jdbcTemplate.update("UPDATE saberes_ancestrales SET fuente_informacion = ? WHERE id = ?",
                FUENTE_ANTERIOR_SABERES, saberesSemilla.get(0));
        jdbcTemplate.update("UPDATE saberes_ancestrales SET fuente_informacion = ? WHERE id = ?",
                FUENTE_EDITADA_POR_TECNICO, saberesSemilla.get(1));

        String migracion = new ClassPathResource("db/migration/V20__corregir_fuente_informacion_plantas_y_saberes.sql")
                .getContentAsString(StandardCharsets.UTF_8);
        for (String sentencia : migracion.split(";")) {
            String sql = sentencia.trim();
            if (!sql.isEmpty()) {
                jdbcTemplate.update(sql);
            }
        }

        assertThat(fuenteDePlanta(plantasSemilla.get(0))).isEqualTo(FUENTE_OFICIAL_MSP);
        assertThat(fuenteDePlanta(plantasSemilla.get(1))).isEqualTo(FUENTE_EDITADA_POR_TECNICO);
        assertThat(fuenteDeSaber(saberesSemilla.get(0))).isEqualTo(FUENTE_OFICIAL_MSP);
        assertThat(fuenteDeSaber(saberesSemilla.get(1))).isEqualTo(FUENTE_EDITADA_POR_TECNICO);
    }

    @Test
    void laMigracionNoAlteraLosTextosDeUsosPreparacionNiContraindicaciones() {
        Integer textosVacios = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM plantas
                WHERE fotografia_url LIKE 'plantas/%'
                  AND (TRIM(usos_medicinales) = ''
                       OR preparacion_dosificacion IS NULL OR TRIM(preparacion_dosificacion) = ''
                       OR contraindicaciones IS NULL OR TRIM(contraindicaciones) = '')
                """, Integer.class);

        assertThat(textosVacios).isZero();
    }

    private String fuenteDePlanta(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT fuente_informacion FROM plantas WHERE id = ?", String.class, id);
    }

    private String fuenteDeSaber(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT fuente_informacion FROM saberes_ancestrales WHERE id = ?", String.class, id);
    }
}
