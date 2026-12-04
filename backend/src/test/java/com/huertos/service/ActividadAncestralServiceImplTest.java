package com.huertos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.ActividadAncestralResponse;
import com.huertos.dto.ActividadParaCorregirResponse;
import com.huertos.dto.ParticipanteActividadDto;
import com.huertos.dto.RegistrarActividadAncestralRequest;
import com.huertos.dto.ReenviarEvidenciasRequest;
import com.huertos.dto.RespuestaChecklistRequest;
import com.huertos.exception.ConflictoException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.ActividadAncestralMapper;
import com.huertos.mapper.ActividadChecklistMapper;
import com.huertos.model.ActividadAncestralMsp;
import com.huertos.model.ActividadChecklistRespuesta;
import com.huertos.model.Comunidad;
import com.huertos.model.EstadoVerificacion;
import com.huertos.model.FaseLunar;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import com.huertos.model.SaberAncestral;
import com.huertos.model.SaberPasoChecklist;
import com.huertos.repository.ActividadAncestralMspRepository;
import com.huertos.repository.ActividadChecklistRespuestaRepository;
import com.huertos.repository.ComunidadMiembroRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.MiembroRepository;
import com.huertos.repository.SaberAncestralRepository;
import com.huertos.repository.SaberPasoChecklistRepository;
import com.huertos.service.impl.ActividadAncestralServiceImpl;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActividadAncestralServiceImplTest {

    private static final String MENSAJE_CHECKLIST_INVALIDO =
            "El checklist no corresponde al saber ancestral seleccionado";

    @Mock
    private ActividadAncestralMspRepository actividadAncestralRepository;

    @Mock
    private SaberAncestralRepository saberAncestralRepository;

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private MiembroRepository miembroRepository;

    @Mock
    private ComunidadMiembroRepository comunidadMiembroRepository;

    @Mock
    private SaberPasoChecklistRepository saberPasoChecklistRepository;

    @Mock
    private ActividadChecklistRespuestaRepository actividadChecklistRespuestaRepository;

    @Spy
    private ActividadAncestralMapper actividadAncestralMapper = Mappers.getMapper(ActividadAncestralMapper.class);

    @Spy
    private ActividadChecklistMapper actividadChecklistMapper = Mappers.getMapper(ActividadChecklistMapper.class);

    @Captor
    private ArgumentCaptor<List<ActividadChecklistRespuesta>> respuestasCaptor;

    private ActividadAncestralServiceImpl actividadAncestralService;

    private Comunidad comunidad;
    private Huerto huerto;
    private SaberAncestral saber;
    private Miembro miembro;

    @BeforeEach
    void setUp() {
        actividadAncestralService = new ActividadAncestralServiceImpl(
                actividadAncestralRepository,
                saberAncestralRepository,
                comunidadRepository,
                huertoRepository,
                miembroRepository,
                comunidadMiembroRepository,
                saberPasoChecklistRepository,
                actividadChecklistRespuestaRepository,
                actividadAncestralMapper,
                actividadChecklistMapper
        );

        comunidad = new Comunidad();
        comunidad.setId(3L);
        comunidad.setNombre("Huerto Comunitario Allpa Viva");

        huerto = new Huerto();
        huerto.setId(5L);
        huerto.setComunidad(comunidad);

        saber = new SaberAncestral();
        saber.setId(1L);
        saber.setTitulo("Ritual de siembra");

        miembro = new Miembro();
        miembro.setId(7L);
        miembro.setNombres("María Tránsito");
        miembro.setApellidos("Amaguaña Alba");
    }

    @Test
    void registrarActividadGrande_guardaActividadPendienteConParticipantes() {
        RegistrarActividadAncestralRequest request = new RegistrarActividadAncestralRequest(
                1L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Ritual de siembra con chicha de jora y sahumerio",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                "https://evidencias.gob.ec/video-ritual.mp4",
                List.of(new ParticipanteActividadDto(7L, 4)),
                List.of()
        );

        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(3L)).thenReturn(Optional.of(huerto));
        when(saberAncestralRepository.findById(1L)).thenReturn(Optional.of(saber));
        when(comunidadMiembroRepository.existsByComunidadIdAndMiembroIdAndActivoEnComunidadTrue(3L, 7L))
                .thenReturn(true);
        when(miembroRepository.findById(7L)).thenReturn(Optional.of(miembro));
        when(actividadAncestralRepository.save(any(ActividadAncestralMsp.class))).thenAnswer(inv -> {
            ActividadAncestralMsp entidad = inv.getArgument(0);
            entidad.setId(21L);
            return entidad;
        });

        ActividadAncestralResponse respuesta = actividadAncestralService
                .registrarActividadGrande("responsable@huertos.gob.ec", request);

        assertNotNull(respuesta);
        assertEquals(21L, respuesta.id());
        assertEquals(3L, respuesta.comunidadId());
        assertEquals("Ritual de siembra", respuesta.tituloSaber());
        assertEquals(EstadoVerificacion.PENDIENTE, respuesta.estado());
        assertEquals(1, respuesta.numeroIntento());
        assertEquals(LocalDate.of(2026, 11, 10), respuesta.fechaRealizacion());
        assertEquals(1, respuesta.participantes().size());
        assertEquals(7L, respuesta.participantes().get(0).miembroId());
        assertEquals(4, respuesta.participantes().get(0).horasTrabajadas());

        ArgumentCaptor<ActividadAncestralMsp> captor = ArgumentCaptor.forClass(ActividadAncestralMsp.class);
        verify(actividadAncestralRepository).save(captor.capture());
        ActividadAncestralMsp guardada = captor.getValue();
        assertEquals(EstadoVerificacion.PENDIENTE, guardada.getEstadoVerificacion());
        assertEquals(1, guardada.getNumeroIntento());
        assertEquals(comunidad, guardada.getComunidad());
        assertEquals(huerto, guardada.getHuerto());
        assertEquals(saber, guardada.getSaberAncestral());
        assertEquals(1, guardada.getParticipantes().size());
        assertEquals(4, guardada.getParticipantes().get(0).getHorasTrabajadas());
    }

    @Test
    void registrarActividadGrande_lanzaNoEncontradoSiResponsableNoTieneComunidad() {
        RegistrarActividadAncestralRequest request = new RegistrarActividadAncestralRequest(
                1L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Bitácora del ritual",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                null,
                List.of(new ParticipanteActividadDto(7L, 4)),
                List.of()
        );

        when(comunidadRepository.findByResponsableCorreo("solo@huertos.gob.ec"))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> actividadAncestralService.registrarActividadGrande("solo@huertos.gob.ec", request));
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void registrarActividadGrande_lanzaNoEncontradoSiSaberAncestralNoExiste() {
        RegistrarActividadAncestralRequest request = new RegistrarActividadAncestralRequest(
                99L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Bitácora del ritual",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                null,
                List.of(new ParticipanteActividadDto(7L, 4)),
                List.of()
        );

        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(3L)).thenReturn(Optional.of(huerto));
        when(saberAncestralRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec", request));
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void registrarActividadGrande_lanzaReglaNegocioSiParticipanteNoEsMiembroActivo() {
        RegistrarActividadAncestralRequest request = new RegistrarActividadAncestralRequest(
                1L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Bitácora del ritual",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                null,
                List.of(new ParticipanteActividadDto(9L, 2)),
                List.of()
        );

        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(3L)).thenReturn(Optional.of(huerto));
        when(saberAncestralRepository.findById(1L)).thenReturn(Optional.of(saber));
        when(comunidadMiembroRepository.existsByComunidadIdAndMiembroIdAndActivoEnComunidadTrue(3L, 9L))
                .thenReturn(false);

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec", request));

        assertEquals("El participante seleccionado no es un miembro activo de la comunidad", ex.getMessage());
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void registrarActividadGrande_lanzaReglaNegocioSiParticipanteSeRepite() {
        RegistrarActividadAncestralRequest request = new RegistrarActividadAncestralRequest(
                1L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Bitácora del ritual",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                null,
                List.of(new ParticipanteActividadDto(7L, 4), new ParticipanteActividadDto(7L, 2)),
                List.of()
        );

        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(3L)).thenReturn(Optional.of(huerto));
        when(saberAncestralRepository.findById(1L)).thenReturn(Optional.of(saber));
        when(comunidadMiembroRepository.existsByComunidadIdAndMiembroIdAndActivoEnComunidadTrue(3L, 7L))
                .thenReturn(true);
        when(miembroRepository.findById(7L)).thenReturn(Optional.of(miembro));

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec", request));

        assertEquals("El participante ya está registrado en la actividad", ex.getMessage());
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void registrarActividadGrande_guardaLasRespuestasDelChecklist() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(pasosDelSaber());

        actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec",
                requestConChecklist(List.of(
                        new RespuestaChecklistRequest(101L, true, null),
                        new RespuestaChecklistRequest(102L, false, "No había agua en la comunidad"))));

        verify(actividadChecklistRespuestaRepository).saveAll(respuestasCaptor.capture());
        List<ActividadChecklistRespuesta> guardadas = respuestasCaptor.getValue();
        assertEquals(2, guardadas.size());
        assertEquals(101L, guardadas.get(0).getPaso().getId());
        assertEquals(true, guardadas.get(0).isRealizado());
        assertEquals(102L, guardadas.get(1).getPaso().getId());
        assertEquals(false, guardadas.get(1).isRealizado());
        assertEquals("No había agua en la comunidad", guardadas.get(1).getObservacion());
        assertEquals(21L, guardadas.get(0).getActividadAncestral().getId());
    }

    @Test
    void registrarActividadGrande_guardaPendienteConCeroPasosRealizados() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(pasosDelSaber());

        ActividadAncestralResponse respuesta = actividadAncestralService
                .registrarActividadGrande("responsable@huertos.gob.ec", requestConChecklist(List.of(
                        new RespuestaChecklistRequest(101L, false, "No se pudo realizar"),
                        new RespuestaChecklistRequest(102L, false, null))));

        assertEquals(EstadoVerificacion.PENDIENTE, respuesta.estado());
        verify(actividadChecklistRespuestaRepository).saveAll(respuestasCaptor.capture());
        assertEquals(2, respuestasCaptor.getValue().size());
        assertEquals(false, respuestasCaptor.getValue().get(0).isRealizado());
        assertEquals(false, respuestasCaptor.getValue().get(1).isRealizado());
    }

    @Test
    void registrarActividadGrande_lanzaReglaNegocioSiElPasoNoPerteneceAlSaber() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(pasosDelSaber());

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec",
                        requestConChecklist(List.of(
                                new RespuestaChecklistRequest(101L, true, null),
                                new RespuestaChecklistRequest(999L, true, null)))));

        assertEquals(MENSAJE_CHECKLIST_INVALIDO, ex.getMessage());
        verify(actividadChecklistRespuestaRepository, never()).saveAll(any());
    }

    @Test
    void registrarActividadGrande_lanzaReglaNegocioSiFaltaUnPaso() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(pasosDelSaber());

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec",
                        requestConChecklist(List.of(new RespuestaChecklistRequest(101L, true, null)))));

        assertEquals(MENSAJE_CHECKLIST_INVALIDO, ex.getMessage());
        verify(actividadChecklistRespuestaRepository, never()).saveAll(any());
    }

    @Test
    void registrarActividadGrande_lanzaReglaNegocioSiHayPasosRepetidos() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(pasosDelSaber());

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.registrarActividadGrande("responsable@huertos.gob.ec",
                        requestConChecklist(List.of(
                                new RespuestaChecklistRequest(101L, true, null),
                                new RespuestaChecklistRequest(101L, false, null)))));

        assertEquals(MENSAJE_CHECKLIST_INVALIDO, ex.getMessage());
        verify(actividadChecklistRespuestaRepository, never()).saveAll(any());
    }

    @Test
    void registrarActividadGrande_sinRespuestasCuandoElSaberNoTienePasos() {
        prepararRegistroValido();
        when(saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(1L))
                .thenReturn(List.of());

        ActividadAncestralResponse respuesta = actividadAncestralService
                .registrarActividadGrande("responsable@huertos.gob.ec", requestConChecklist(List.of()));

        assertEquals(EstadoVerificacion.PENDIENTE, respuesta.estado());
        verify(actividadChecklistRespuestaRepository, never()).saveAll(any());
    }

    private void prepararRegistroValido() {
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadId(3L)).thenReturn(Optional.of(huerto));
        when(saberAncestralRepository.findById(1L)).thenReturn(Optional.of(saber));
        when(comunidadMiembroRepository.existsByComunidadIdAndMiembroIdAndActivoEnComunidadTrue(3L, 7L))
                .thenReturn(true);
        when(miembroRepository.findById(7L)).thenReturn(Optional.of(miembro));
        when(actividadAncestralRepository.save(any(ActividadAncestralMsp.class))).thenAnswer(inv -> {
            ActividadAncestralMsp entidad = inv.getArgument(0);
            entidad.setId(21L);
            return entidad;
        });
    }

    private List<SaberPasoChecklist> pasosDelSaber() {
        return List.of(pasoChecklist(101L, 1), pasoChecklist(102L, 2));
    }

    private SaberPasoChecklist pasoChecklist(Long id, int orden) {
        SaberPasoChecklist paso = new SaberPasoChecklist();
        paso.setId(id);
        paso.setSaberAncestral(saber);
        paso.setOrden(orden);
        paso.setDescripcion("Paso " + orden);
        return paso;
    }

    private RegistrarActividadAncestralRequest requestConChecklist(List<RespuestaChecklistRequest> respuestas) {
        return new RegistrarActividadAncestralRequest(
                1L,
                LocalDate.of(2026, 11, 10),
                FaseLunar.PURA_KILLA_LLENA,
                "Ritual de siembra con chicha de jora y sahumerio",
                "https://evidencias.gob.ec/foto-ritual.jpg",
                null,
                List.of(new ParticipanteActividadDto(7L, 4)),
                respuestas
        );
    }

    @Test
    void reenviarEvidencias_incrementaNumeroIntentoYCambiaEstadoAPendiente() {
        ActividadAncestralMsp actividad = actividadObservada(1);
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(actividadAncestralRepository.findById(21L)).thenReturn(Optional.of(actividad));
        when(actividadAncestralRepository.save(any(ActividadAncestralMsp.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ReenviarEvidenciasRequest request = new ReenviarEvidenciasRequest(
                "Bitácora corregida con el ritual completo",
                "https://evidencias.gob.ec/foto-corregida.jpg",
                "https://evidencias.gob.ec/video-corregido.mp4"
        );

        ActividadAncestralResponse respuesta = actividadAncestralService
                .reenviarEvidencias("responsable@huertos.gob.ec", 21L, request);

        assertEquals(EstadoVerificacion.PENDIENTE, respuesta.estado());
        assertEquals(2, respuesta.numeroIntento());
        assertEquals(EstadoVerificacion.PENDIENTE, actividad.getEstadoVerificacion());
        assertEquals(2, actividad.getNumeroIntento());
        assertNull(actividad.getObservacionMsp());
        assertEquals("Bitácora corregida con el ritual completo", actividad.getDescripcionBitacora());
        assertEquals("https://evidencias.gob.ec/foto-corregida.jpg", actividad.getEvidenciaFotoUrl());
        assertEquals("https://evidencias.gob.ec/video-corregido.mp4", actividad.getEvidenciaVideoUrl());
    }

    @Test
    void reenviarEvidencias_lanzaConflictoSiLaActividadNoEstaObservada() {
        ActividadAncestralMsp actividad = actividadObservada(1);
        actividad.setEstadoVerificacion(EstadoVerificacion.PENDIENTE);
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(actividadAncestralRepository.findById(21L)).thenReturn(Optional.of(actividad));

        ConflictoException ex = assertThrows(
                ConflictoException.class,
                () -> actividadAncestralService.reenviarEvidencias("responsable@huertos.gob.ec", 21L, requestReenvio()));

        assertEquals("Solo es posible reenviar evidencias para actividades en estado OBSERVADA_CORREGIR", ex.getMessage());
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void reenviarEvidencias_lanzaReglaNegocioSiSeSuperanLosIntentosMaximos() {
        ActividadAncestralMsp actividad = actividadObservada(2);
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(actividadAncestralRepository.findById(21L)).thenReturn(Optional.of(actividad));

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> actividadAncestralService.reenviarEvidencias("responsable@huertos.gob.ec", 21L, requestReenvio()));

        assertEquals("Se ha alcanzado el número máximo de reenvíos permitidos para esta actividad", ex.getMessage());
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void reenviarEvidencias_lanzaNoEncontradoSiLaActividadNoPerteneceALaComunidad() {
        ActividadAncestralMsp actividad = actividadObservada(1);
        Comunidad otraComunidad = new Comunidad();
        otraComunidad.setId(9L);
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(otraComunidad));
        when(actividadAncestralRepository.findById(21L)).thenReturn(Optional.of(actividad));

        RecursoNoEncontradoException ex = assertThrows(
                RecursoNoEncontradoException.class,
                () -> actividadAncestralService.reenviarEvidencias("responsable@huertos.gob.ec", 21L, requestReenvio()));

        assertEquals("La actividad ancestral no pertenece a su comunidad", ex.getMessage());
        verify(actividadAncestralRepository, never()).save(any());
    }

    @Test
    void buscarParaCorregir_devuelveLaObservacionDelTecnicoMsp() {
        ActividadAncestralMsp actividad = actividadObservada(1);
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(actividadAncestralRepository.findById(21L)).thenReturn(Optional.of(actividad));

        ActividadParaCorregirResponse respuesta = actividadAncestralService
                .buscarParaCorregir("responsable@huertos.gob.ec", 21L);

        assertEquals(21L, respuesta.id());
        assertEquals("Ritual de siembra", respuesta.tituloSaber());
        assertEquals(EstadoVerificacion.OBSERVADA_CORREGIR, respuesta.estado());
        assertEquals(1, respuesta.numeroIntento());
        assertEquals("La fotografía no muestra el ritual completo", respuesta.observacionMsp());
        assertEquals("Bitácora inicial", respuesta.descripcionBitacora());
        assertEquals("https://evidencias.gob.ec/foto-inicial.jpg", respuesta.evidenciaFotoUrl());
        assertNull(respuesta.evidenciaVideoUrl());
    }

    @Test
    void listarObservadas_devuelveLasActividadesObservadasDeLaComunidad() {
        when(comunidadRepository.findByResponsableCorreo("responsable@huertos.gob.ec"))
                .thenReturn(Optional.of(comunidad));
        when(actividadAncestralRepository.findByComunidadIdAndEstadoVerificacionOrderByCreadoEnAsc(
                3L, EstadoVerificacion.OBSERVADA_CORREGIR))
                .thenReturn(List.of(actividadObservada(1)));

        List<ActividadParaCorregirResponse> respuesta = actividadAncestralService
                .listarObservadas("responsable@huertos.gob.ec");

        assertEquals(1, respuesta.size());
        assertEquals(21L, respuesta.get(0).id());
        assertEquals("Ritual de siembra", respuesta.get(0).tituloSaber());
        assertEquals(EstadoVerificacion.OBSERVADA_CORREGIR, respuesta.get(0).estado());
        assertEquals("La fotografía no muestra el ritual completo", respuesta.get(0).observacionMsp());
    }

    @Test
    void listarObservadas_lanzaNoEncontradoSiResponsableNoTieneComunidad() {
        when(comunidadRepository.findByResponsableCorreo("solo@huertos.gob.ec"))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> actividadAncestralService.listarObservadas("solo@huertos.gob.ec"));
    }

    private ActividadAncestralMsp actividadObservada(int numeroIntento) {
        ActividadAncestralMsp actividad = new ActividadAncestralMsp();
        actividad.setId(21L);
        actividad.setComunidad(comunidad);
        actividad.setSaberAncestral(saber);
        actividad.setEstadoVerificacion(EstadoVerificacion.OBSERVADA_CORREGIR);
        actividad.setNumeroIntento(numeroIntento);
        actividad.setDescripcionBitacora("Bitácora inicial");
        actividad.setEvidenciaFotoUrl("https://evidencias.gob.ec/foto-inicial.jpg");
        actividad.setObservacionMsp("La fotografía no muestra el ritual completo");
        return actividad;
    }

    private ReenviarEvidenciasRequest requestReenvio() {
        return new ReenviarEvidenciasRequest(
                "Bitácora corregida con el ritual completo",
                "https://evidencias.gob.ec/foto-corregida.jpg",
                null
        );
    }
}
