package com.huertos;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class FuentesInformacionIntegrationTest {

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

        assertThat(fuentesPlantas).containsExactly(
                "Ministerio de Salud Pública del Ecuador. (2017). Plantas Medicinales del Ecuador. Quito: MSP.");
        assertThat(fuentesSaberes).containsExactly(
                "Ministerio de Salud Pública del Ecuador. (2017). Saberes y Prácticas Tradicionales de Salud Ancestral. Quito: MSP.");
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
}
