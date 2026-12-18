package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.huertos.dto.ReferenciaBibliograficaResponse;
import com.huertos.repository.CalendarioLunarRepository;
import com.huertos.repository.PlantaRepository;
import com.huertos.repository.SaberAncestralRepository;
import com.huertos.service.impl.ReferenciaServiceImpl;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReferenciaServiceImplTest {

    private static final String FUENTE_COMPARTIDA = "Andrade, M. (2019). Saberes del páramo. Quito: MSP.";
    private static final String FUENTE_MEEUS = "Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.";
    private static final String FUENTE_MSP =
            "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.";
    private static final String FUENTE_ZORRILLA = "Zorrilla, A. (2020). Flora andina. Quito: Editorial.";

    @Mock
    private PlantaRepository plantaRepository;

    @Mock
    private SaberAncestralRepository saberAncestralRepository;

    @Mock
    private CalendarioLunarRepository calendarioLunarRepository;

    private ReferenciaService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new ReferenciaServiceImpl(plantaRepository, saberAncestralRepository, calendarioLunarRepository);
    }

    @Test
    void consolidaLasFuentesDistintasConSuDetalleDeUsoEnOrdenAlfabetico() {
        when(plantaRepository.findDistinctFuentesActivas())
                .thenReturn(Arrays.asList(FUENTE_ZORRILLA, FUENTE_MSP, FUENTE_MSP,
                        FUENTE_COMPARTIDA, null, "   "));
        when(plantaRepository.countByFuenteInformacionAndActivaTrue(FUENTE_MSP)).thenReturn(23L);
        when(plantaRepository.countByFuenteInformacionAndActivaTrue(FUENTE_COMPARTIDA)).thenReturn(2L);
        when(plantaRepository.countByFuenteInformacionAndActivaTrue(FUENTE_ZORRILLA)).thenReturn(1L);
        when(saberAncestralRepository.findDistinctFuentes())
                .thenReturn(List.of(FUENTE_MSP, FUENTE_COMPARTIDA));
        when(saberAncestralRepository.countByFuenteInformacion(FUENTE_MSP)).thenReturn(11L);
        when(saberAncestralRepository.countByFuenteInformacion(FUENTE_COMPARTIDA)).thenReturn(1L);
        when(calendarioLunarRepository.count()).thenReturn(48L);

        List<ReferenciaBibliograficaResponse> referencias = servicio.obtenerReferenciasConsolidadas();

        assertThat(referencias).containsExactly(
                new ReferenciaBibliograficaResponse(FUENTE_COMPARTIDA, 2, 1, false,
                        "Se usa en: 2 plantas · 1 saber ancestral"),
                new ReferenciaBibliograficaResponse(FUENTE_MEEUS, 0, 0, true,
                        "Se usa en: Calendario lunar"),
                new ReferenciaBibliograficaResponse(FUENTE_MSP, 23, 11, true,
                        "Se usa en: 23 plantas · 11 saberes ancestrales · Calendario lunar"),
                new ReferenciaBibliograficaResponse(FUENTE_ZORRILLA, 1, 0, false,
                        "Se usa en: 1 planta"));
    }

    @Test
    void devuelveLasSugerenciasOrdenadasDesdeLasReferenciasConsolidadas() {
        when(plantaRepository.findDistinctFuentesActivas()).thenReturn(List.of(FUENTE_MSP));
        when(plantaRepository.countByFuenteInformacionAndActivaTrue(FUENTE_MSP)).thenReturn(20L);
        when(saberAncestralRepository.findDistinctFuentes()).thenReturn(List.of());
        when(calendarioLunarRepository.count()).thenReturn(0L);

        assertThat(servicio.obtenerSugerenciasFuentes()).containsExactly(FUENTE_MSP);
    }

    @Test
    void sinFuentesNiCalendarioDevuelveUnaListaVacia() {
        when(plantaRepository.findDistinctFuentesActivas()).thenReturn(List.of());
        when(saberAncestralRepository.findDistinctFuentes()).thenReturn(List.of());
        when(calendarioLunarRepository.count()).thenReturn(0L);

        assertThat(servicio.obtenerReferenciasConsolidadas()).isEmpty();
        assertThat(servicio.obtenerSugerenciasFuentes()).isEmpty();
    }
}
