package com.huertos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.ActualizarEstadoSiembraRequest;
import com.huertos.dto.RegistrarSiembraRequest;
import com.huertos.dto.SiembraDetalleResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.SiembraMapper;
import com.huertos.model.BodegaMaterialVegetal;
import com.huertos.model.CausaFracaso;
import com.huertos.model.Comunidad;
import com.huertos.model.CualidadTermica;
import com.huertos.model.EstadoCultivo;
import com.huertos.model.FaseLunar;
import com.huertos.model.Huerto;
import com.huertos.model.Planta;
import com.huertos.model.Siembra;
import com.huertos.model.Subhuerto;
import com.huertos.repository.BodegaMaterialVegetalRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.SiembraRepository;
import com.huertos.repository.SubhuertoRepository;
import com.huertos.service.impl.SiembraServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiembraServiceImplTest {

    @Mock
    private SiembraRepository siembraRepository;

    @Mock
    private SubhuertoRepository subhuertoRepository;

    @Mock
    private BodegaMaterialVegetalRepository bodegaMaterialVegetalRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private BodegaService bodegaService;

    @Mock
    private SiembraMapper siembraMapper;

    @InjectMocks
    private SiembraServiceImpl service;

    private Comunidad comunidad;
    private Huerto huerto;
    private Subhuerto subhuerto;
    private BodegaMaterialVegetal bodegaMaterial;
    private Planta planta;

    @BeforeEach
    void setUp() {
        comunidad = new Comunidad();
        comunidad.setId(1L);
        comunidad.setActiva(true);

        huerto = new Huerto();
        huerto.setId(10L);
        huerto.setComunidad(comunidad);
        huerto.setAltitudMsnm(2500);
        huerto.setActivo(true);

        subhuerto = new Subhuerto();
        subhuerto.setId(20L);
        subhuerto.setHuerto(huerto);
        subhuerto.setNombreZona("Zona Hierbas Andinas");
        subhuerto.setActivo(true);

        planta = new Planta();
        planta.setId(100L);
        planta.setNombreComun("Matico");
        planta.setAltitudMinMsnm(2000);
        planta.setAltitudMaxMsnm(3000);
        planta.setCualidadTermica(CualidadTermica.CALIENTE);

        bodegaMaterial = new BodegaMaterialVegetal();
        bodegaMaterial.setId(50L);
        bodegaMaterial.setComunidad(comunidad);
        bodegaMaterial.setPlanta(planta);
        bodegaMaterial.setCantidadDisponible(new BigDecimal("15.00"));
        bodegaMaterial.setActivo(true);
    }

    @Test
    void registrarSiembra_exitoso_sinAlertaAltitud() {
        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("5.00"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));
        when(bodegaMaterialVegetalRepository.findById(50L))
                .thenReturn(Optional.of(bodegaMaterial));

        SiembraDetalleResponse esperado = new SiembraDetalleResponse(
                99L,
                20L,
                "Zona Hierbas Andinas",
                50L,
                100L,
                "Matico",
                CualidadTermica.CALIENTE,
                new BigDecimal("5.00"),
                request.fechaSiembra(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false,
                EstadoCultivo.SEMBRADO,
                null,
                null
        );

        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));
        when(siembraMapper.toSiembraDetalleResponse(any(Siembra.class))).thenReturn(esperado);

        SiembraDetalleResponse resultado = service.registrarSiembra("resp@huertos.gob.ec", request);

        assertNotNull(resultado);
        assertEquals(esperado.id(), resultado.id());
        assertFalse(resultado.tuvoAlertaAltitud());
        assertEquals(EstadoCultivo.SEMBRADO, resultado.estadoCultivo());
        assertEquals(CualidadTermica.CALIENTE, resultado.cualidadTermica());

        verify(bodegaService).descontarStockPorSiembra(50L, new BigDecimal("5.00"));

        ArgumentCaptor<Siembra> captor = ArgumentCaptor.forClass(Siembra.class);
        verify(siembraRepository).save(captor.capture());
        Siembra guardada = captor.getValue();
        assertFalse(guardada.isTuvoAlertaAltitud());
        assertEquals(EstadoCultivo.SEMBRADO, guardada.getEstadoCultivo());
    }

    @Test
    void registrarSiembra_falla_discrepanciaAltitudSinAceptarRiesgo() {
        huerto.setAltitudMsnm(3500);

        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("3.00"),
                LocalDate.now(),
                FaseLunar.PURA_KILLA_LLENA,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));
        when(bodegaMaterialVegetalRepository.findById(50L))
                .thenReturn(Optional.of(bodegaMaterial));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarSiembra("resp@huertos.gob.ec", request));

        assertTrue(ex.getMessage().toLowerCase().contains("altitud"));
        verify(bodegaService, never()).descontarStockPorSiembra(any(), any());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void registrarSiembra_exitoso_conAlertaAltitudAceptada() {
        huerto.setAltitudMsnm(3500);

        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("3.00"),
                LocalDate.now(),
                FaseLunar.PURA_KILLA_LLENA,
                true
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));
        when(bodegaMaterialVegetalRepository.findById(50L))
                .thenReturn(Optional.of(bodegaMaterial));

        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registrarSiembra("resp@huertos.gob.ec", request);

        verify(bodegaService).descontarStockPorSiembra(50L, new BigDecimal("3.00"));

        ArgumentCaptor<Siembra> captor = ArgumentCaptor.forClass(Siembra.class);
        verify(siembraRepository).save(captor.capture());
        Siembra guardada = captor.getValue();
        assertTrue(guardada.isTuvoAlertaAltitud());
        assertEquals(EstadoCultivo.SEMBRADO, guardada.getEstadoCultivo());
    }

    @Test
    void registrarSiembra_falla_stockInsuficiente() {
        bodegaMaterial.setCantidadDisponible(new BigDecimal("2.00"));

        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("5.00"),
                LocalDate.now(),
                FaseLunar.YANA_KILLA_OSCURA,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));
        when(bodegaMaterialVegetalRepository.findById(50L))
                .thenReturn(Optional.of(bodegaMaterial));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarSiembra("resp@huertos.gob.ec", request));

        assertEquals("Stock insuficiente en bodega", ex.getMessage());
        verify(bodegaService, never()).descontarStockPorSiembra(any(), any());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void registrarSiembra_falla_subhuertoPerteneceAOtroHuerto() {
        Huerto otroHuerto = new Huerto();
        otroHuerto.setId(999L);
        subhuerto.setHuerto(otroHuerto);

        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("1.00"),
                LocalDate.now(),
                FaseLunar.WANUK_KILLA_MENGUANTE,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarSiembra("resp@huertos.gob.ec", request));

        verify(siembraRepository, never()).save(any());
    }

    @Test
    void registrarSiembra_falla_lotePerteneceAOtraComunidad() {
        Comunidad otraComunidad = new Comunidad();
        otraComunidad.setId(888L);
        bodegaMaterial.setComunidad(otraComunidad);

        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("1.00"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(huerto));
        when(subhuertoRepository.findById(20L))
                .thenReturn(Optional.of(subhuerto));
        when(bodegaMaterialVegetalRepository.findById(50L))
                .thenReturn(Optional.of(bodegaMaterial));

        assertThrows(ReglaNegocioException.class,
                () -> service.registrarSiembra("resp@huertos.gob.ec", request));

        verify(siembraRepository, never()).save(any());
    }

    @Test
    void registrarSiembra_falla_comunidadNoExiste() {
        var request = new RegistrarSiembraRequest(
                20L,
                50L,
                new BigDecimal("1.00"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrarSiembra("resp@huertos.gob.ec", request));
    }

    private Siembra siembraConEstado(EstadoCultivo estado) {
        Siembra siembra = new Siembra();
        siembra.setId(99L);
        siembra.setSubhuerto(subhuerto);
        siembra.setBodegaMaterial(bodegaMaterial);
        siembra.setCantidadSembrada(new BigDecimal("5.00"));
        siembra.setFechaSiembra(LocalDate.now());
        siembra.setFaseLunarSiembra(FaseLunar.WINAK_KILLA_CRECIENTE);
        siembra.setEstadoCultivo(estado);
        return siembra;
    }

    private SiembraDetalleResponse respuestaDe(Siembra siembra) {
        return new SiembraDetalleResponse(
                siembra.getId(),
                siembra.getSubhuerto().getId(),
                siembra.getSubhuerto().getNombreZona(),
                siembra.getBodegaMaterial().getId(),
                siembra.getBodegaMaterial().getPlanta().getId(),
                siembra.getBodegaMaterial().getPlanta().getNombreComun(),
                siembra.getBodegaMaterial().getPlanta().getCualidadTermica(),
                siembra.getCantidadSembrada(),
                siembra.getFechaSiembra(),
                siembra.getFaseLunarSiembra(),
                siembra.isTuvoAlertaAltitud(),
                siembra.getEstadoCultivo(),
                siembra.getCausaPerdida(),
                siembra.getObservacionPerdida());
    }

    @Test
    void listarPorResponsable_exitoso_retornaSiembrasDeLaComunidad() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(1L))
                .thenReturn(List.of(siembra));
        when(siembraMapper.toSiembraDetalleResponse(siembra)).thenReturn(respuestaDe(siembra));

        var resultado = service.listarPorResponsable("resp@huertos.gob.ec");

        assertEquals(1, resultado.size());
        assertEquals(99L, resultado.get(0).id());
        assertEquals(EstadoCultivo.SEMBRADO, resultado.get(0).estadoCultivo());
    }

    @Test
    void listarPorResponsable_sinSiembras_retornaListaVacia() {
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(1L))
                .thenReturn(List.of());

        var resultado = service.listarPorResponsable("resp@huertos.gob.ec");

        assertEquals(List.of(), resultado);
    }

    @Test
    void listarPorResponsable_falla_comunidadNoExiste() {
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.listarPorResponsable("resp@huertos.gob.ec"));

        assertEquals("No existe una comunidad asociada al usuario", ex.getMessage());
    }

    @Test
    void actualizarEstado_siembraAEnCrecimiento_exitoso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));
        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));
        when(siembraMapper.toSiembraDetalleResponse(any(Siembra.class))).thenAnswer(inv -> respuestaDe(inv.getArgument(0)));

        var resultado = service.actualizarEstado("resp@huertos.gob.ec", 99L,
                new ActualizarEstadoSiembraRequest(EstadoCultivo.EN_CRECIMIENTO, CausaFracaso.PLAGA_ENFERMEDAD, "observación previa"));

        assertEquals(EstadoCultivo.EN_CRECIMIENTO, resultado.estadoCultivo());
        assertEquals(null, resultado.causaPerdida());
        assertEquals(null, resultado.observacionPerdida());
        assertEquals(EstadoCultivo.EN_CRECIMIENTO, siembra.getEstadoCultivo());
        assertEquals(null, siembra.getCausaPerdida());
        assertEquals(null, siembra.getObservacionPerdida());
        verify(bodegaService, never()).descontarStockPorSiembra(any(), any());
    }

    @Test
    void actualizarEstado_siembraACOSECHADO_exitoso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));
        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizarEstado("resp@huertos.gob.ec", 99L,
                new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null));

        assertEquals(EstadoCultivo.COSECHADO, siembra.getEstadoCultivo());
        verify(siembraRepository).save(siembra);
    }

    @Test
    void actualizarEstado_enCrecimientoACOSECHADO_exitoso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.EN_CRECIMIENTO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));
        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizarEstado("resp@huertos.gob.ec", 99L,
                new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null));

        assertEquals(EstadoCultivo.COSECHADO, siembra.getEstadoCultivo());
    }

    @Test
    void actualizarEstado_aPERDIDO_conCausaYObservacion_exitoso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));
        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizarEstado("resp@huertos.gob.ec", 99L,
                new ActualizarEstadoSiembraRequest(EstadoCultivo.PERDIDO, CausaFracaso.SEQUIA_FALTA_RIEGO, "Falta de riego por dos semanas"));

        assertEquals(EstadoCultivo.PERDIDO, siembra.getEstadoCultivo());
        assertEquals(CausaFracaso.SEQUIA_FALTA_RIEGO, siembra.getCausaPerdida());
        assertEquals("Falta de riego por dos semanas", siembra.getObservacionPerdida());
        verify(bodegaService, never()).descontarStockPorSiembra(any(), any());
    }

    @Test
    void actualizarEstado_enCrecimientoAPERDIDO_exitoso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.EN_CRECIMIENTO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));
        when(siembraRepository.save(any(Siembra.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizarEstado("resp@huertos.gob.ec", 99L,
                new ActualizarEstadoSiembraRequest(EstadoCultivo.PERDIDO, CausaFracaso.HELADA_CLIMA_EXTREMO, null));

        assertEquals(EstadoCultivo.PERDIDO, siembra.getEstadoCultivo());
        assertEquals(CausaFracaso.HELADA_CLIMA_EXTREMO, siembra.getCausaPerdida());
        assertEquals(null, siembra.getObservacionPerdida());
    }

    @Test
    void actualizarEstado_desdeCOSECHADO_fallaPorCicloFinalizado() {
        Siembra siembra = siembraConEstado(EstadoCultivo.COSECHADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.EN_CRECIMIENTO, null, null)));

        assertEquals("La siembra ya finalizó su ciclo y no puede cambiar de estado", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_desdePERDIDO_fallaPorCicloFinalizado() {
        Siembra siembra = siembraConEstado(EstadoCultivo.PERDIDO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null)));

        assertEquals("La siembra ya finalizó su ciclo y no puede cambiar de estado", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_mismoEstado_falla() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.SEMBRADO, null, null)));

        assertEquals("La siembra ya se encuentra en el estado seleccionado", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_enCrecimientoASEMBRADO_fallaPorRetroceso() {
        Siembra siembra = siembraConEstado(EstadoCultivo.EN_CRECIMIENTO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.SEMBRADO, null, null)));

        assertEquals("No se puede retroceder una siembra al estado sembrado", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_aPERDIDO_sinCausa_falla() {
        Siembra siembra = siembraConEstado(EstadoCultivo.SEMBRADO);
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.of(siembra));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.PERDIDO, null, "observación")));

        assertEquals("La causa de pérdida es obligatoria cuando el cultivo se marca como perdido", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_siembraDeOtraComunidad_falla404() {
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(siembraRepository.findByIdAndSubhuertoHuertoComunidadId(99L, 1L))
                .thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null)));

        assertEquals("La siembra no existe en el huerto de tu comunidad", ex.getMessage());
        verify(siembraRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_comunidadNoExiste_falla404() {
        when(comunidadRepository.findByResponsableCorreo("resp@huertos.gob.ec"))
                .thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.actualizarEstado("resp@huertos.gob.ec", 99L,
                        new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null)));

        assertEquals("No existe una comunidad asociada al usuario", ex.getMessage());
    }
}

