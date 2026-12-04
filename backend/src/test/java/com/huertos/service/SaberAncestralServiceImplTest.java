package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.huertos.dto.PasoChecklistResponse;
import com.huertos.dto.SaberAncestralDetalleResponse;
import com.huertos.dto.SaberAncestralResumenResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.mapper.ActividadChecklistMapper;
import com.huertos.mapper.SaberAncestralMapper;
import com.huertos.model.CategoriaSaber;
import com.huertos.model.FaseLunar;
import com.huertos.model.SaberAncestral;
import com.huertos.model.SaberPasoChecklist;
import com.huertos.repository.SaberAncestralRepository;
import com.huertos.repository.SaberPasoChecklistRepository;
import com.huertos.service.impl.SaberAncestralServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaberAncestralServiceImplTest {

    @Mock
    private SaberAncestralRepository saberAncestralRepository;

    @Mock
    private SaberPasoChecklistRepository saberPasoChecklistRepository;

    private SaberAncestralService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new SaberAncestralServiceImpl(
                saberAncestralRepository,
                saberPasoChecklistRepository,
                Mappers.getMapper(SaberAncestralMapper.class),
                Mappers.getMapper(ActividadChecklistMapper.class));
    }

    @Test
    void listaLaRutaDeSaberesEnOrdenSecuencialDePasos() {
        when(saberAncestralRepository.findAllByOrderByOrdenPasoAsc())
                .thenReturn(List.of(saber(1L, 1), saber(2L, 2), saber(3L, 3)));

        List<SaberAncestralResumenResponse> ruta = servicio.listarRutaSaberes();

        assertThat(ruta).extracting(SaberAncestralResumenResponse::ordenPaso)
                .containsExactly(1, 2, 3);
        assertThat(ruta).extracting(SaberAncestralResumenResponse::codigoHito)
                .containsExactly("SA-PASO-1", "SA-PASO-2", "SA-PASO-3");
    }

    @Test
    void devuelveElDetalleDelSaberSolicitado() {
        SaberAncestral saber = saber(2L, 2);
        when(saberAncestralRepository.findById(2L)).thenReturn(Optional.of(saber));

        SaberAncestralDetalleResponse detalle = servicio.obtenerPorId(2L);

        assertThat(detalle.id()).isEqualTo(2L);
        assertThat(detalle.ordenPaso()).isEqualTo(2);
        assertThat(detalle.titulo()).isEqualTo("Preparación de la tierra");
        assertThat(detalle.tituloKichwa()).isEqualTo("Allpa wiñay");
        assertThat(detalle.horarioEnergetico()).isEqualTo("05:00 a 07:00 AM - Salida del sol");
        assertThat(detalle.puntosBaseComunidad()).isEqualTo(20);
    }

    @Test
    void avisaCuandoElSaberSolicitadoNoExiste() {
        when(saberAncestralRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El saber ancestral solicitado no fue encontrado");
    }

    @Test
    void listaLosPasosDelChecklistDeUnSaberEnOrden() {
        when(saberAncestralRepository.existsById(1L)).thenReturn(true);
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(List.of(pasoChecklist(101L, 1), pasoChecklist(102L, 2)));

        List<PasoChecklistResponse> pasos = servicio.listarPasosChecklist(1L);

        assertThat(pasos).extracting(PasoChecklistResponse::id).containsExactly(101L, 102L);
        assertThat(pasos).extracting(PasoChecklistResponse::orden).containsExactly(1, 2);
        assertThat(pasos.get(0).saberAncestralId()).isEqualTo(1L);
        assertThat(pasos.get(0).descripcion()).isEqualTo("Paso 1");
    }

    @Test
    void avisaCuandoElSaberDelChecklistNoExiste() {
        when(saberAncestralRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> servicio.listarPasosChecklist(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El saber ancestral solicitado no fue encontrado");
    }

    private SaberPasoChecklist pasoChecklist(Long id, int orden) {
        SaberPasoChecklist paso = new SaberPasoChecklist();
        paso.setId(id);
        paso.setSaberAncestral(saber(1L, 1));
        paso.setOrden(orden);
        paso.setDescripcion("Paso " + orden);
        return paso;
    }

    private SaberAncestral saber(Long id, int ordenPaso) {
        SaberAncestral saber = new SaberAncestral();
        saber.setId(id);
        saber.setOrdenPaso(ordenPaso);
        saber.setCodigoHito("SA-PASO-" + ordenPaso);
        saber.setTitulo("Preparación de la tierra");
        saber.setTituloKichwa("Allpa wiñay");
        saber.setCategoria(CategoriaSaber.PREPARACION_TIERRA);
        saber.setFaseLunarIdeal(FaseLunar.YANA_KILLA_OSCURA);
        saber.setHorarioEnergetico("05:00 a 07:00 AM - Salida del sol");
        saber.setContenidoEducativo("Contenido pedagógico del paso " + ordenPaso);
        saber.setIngredientesHerramientas("Chakana, chaquetaclla");
        saber.setPuntosBaseComunidad(20);
        saber.setNombreInsigniaOficial("Guardián de la tierra");
        return saber;
    }
}
