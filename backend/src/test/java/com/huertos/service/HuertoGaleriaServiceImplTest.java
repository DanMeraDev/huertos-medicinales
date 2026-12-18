package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.MedioHuertoResponse;
import com.huertos.dto.RegistrarVideoHuertoRequest;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.HuertoMultimediaMapper;
import com.huertos.model.Comunidad;
import com.huertos.model.Huerto;
import com.huertos.model.HuertoMultimedia;
import com.huertos.model.TipoMedioHuerto;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoMultimediaRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.service.impl.HuertoGaleriaServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@ExtendWith(MockitoExtension.class)
class HuertoGaleriaServiceImplTest {

    private static final String CORREO = "responsable@correo.com";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-10T18:30:00Z"), ZoneOffset.UTC);

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private HuertoMultimediaRepository huertoMultimediaRepository;

    @Mock
    private AlmacenamientoService almacenamientoService;

    @Mock
    private HuertoMultimediaMapper huertoMultimediaMapper;

    private HuertoGaleriaServiceImpl service;
    private Comunidad comunidad;
    private Huerto huerto;

    @BeforeEach
    void setUp() {
        service = new HuertoGaleriaServiceImpl(
                comunidadRepository,
                huertoRepository,
                huertoMultimediaRepository,
                almacenamientoService,
                huertoMultimediaMapper,
                CLOCK);
        comunidad = new Comunidad();
        comunidad.setId(1L);
        comunidad.setActiva(true);
        huerto = new Huerto();
        huerto.setId(10L);
        huerto.setComunidad(comunidad);
    }

    @AfterEach
    void limpiarSincronizacion() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void subirFotoGuardaConOrdenCorrelativoYRegistraLimpiezaSiRevierte() {
        TransactionSynchronizationManager.initSynchronization();
        MockMultipartFile archivo = new MockMultipartFile("archivo", "huerto.jpg", "image/jpeg", new byte[] {1, 2, 3});
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadIdParaActualizar(1L)).thenReturn(Optional.of(huerto));
        when(huertoMultimediaRepository.countByHuertoId(10L)).thenReturn(2L);
        when(almacenamientoService.guardar(archivo, "huertos")).thenReturn("huertos/uuid.jpg");
        when(huertoMultimediaRepository.obtenerOrdenMaximo(10L)).thenReturn(4);
        when(huertoMultimediaRepository.save(any(HuertoMultimedia.class))).thenAnswer(inv -> {
            HuertoMultimedia m = inv.getArgument(0);
            m.setId(99L);
            return m;
        });
        when(huertoMultimediaMapper.toResponse(any(HuertoMultimedia.class))).thenAnswer(inv -> {
            HuertoMultimedia m = inv.getArgument(0);
            return new MedioHuertoResponse(
                    m.getId(), m.getTipo(), m.getRutaFoto(), m.getYoutubeVideoId(),
                    m.getDescripcion(), m.getOrden(), m.getCreadoEn());
        });

        MedioHuertoResponse resultado = service.subirFoto(CORREO, archivo, "  Camas elevadas  ");

        assertThat(resultado.id()).isEqualTo(99L);
        assertThat(resultado.tipo()).isEqualTo(TipoMedioHuerto.FOTO);
        assertThat(resultado.rutaFoto()).isEqualTo("huertos/uuid.jpg");
        assertThat(resultado.descripcion()).isEqualTo("Camas elevadas");
        assertThat(resultado.orden()).isEqualTo(5);
        assertThat(resultado.creadoEn()).isEqualTo(LocalDateTime.of(2026, 12, 10, 18, 30));

        List<TransactionSynchronization> sincs = TransactionSynchronizationManager.getSynchronizations();
        assertThat(sincs).hasSize(1);
        sincs.get(0).afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
        verify(almacenamientoService).eliminar("huertos/uuid.jpg");
    }

    @Test
    void subirFotoRechazaCuandoAlcanzaLimiteDeDiezSinGuardarArchivo() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "huerto.jpg", "image/jpeg", new byte[] {1, 2, 3});
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadIdParaActualizar(1L)).thenReturn(Optional.of(huerto));
        when(huertoMultimediaRepository.countByHuertoId(10L)).thenReturn(10L);

        assertThatThrownBy(() -> service.subirFoto(CORREO, archivo, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La galería del huerto alcanzó el límite máximo de 10 elementos multimedia");

        verify(almacenamientoService, never()).guardar(any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        "https://youtu.be/dQw4w9WgXcQ",
        "https://www.youtube.com/shorts/dQw4w9WgXcQ",
        "https://m.youtube.com/watch?v=dQw4w9WgXcQ&t=12s"
    })
    void registrarVideoExtraeElIdentificadorDeOnceCaracteres(String url) {
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadIdParaActualizar(1L)).thenReturn(Optional.of(huerto));
        when(huertoMultimediaRepository.countByHuertoId(10L)).thenReturn(0L);
        when(huertoMultimediaRepository.existsByHuertoIdAndYoutubeVideoId(10L, "dQw4w9WgXcQ")).thenReturn(false);
        when(huertoMultimediaRepository.obtenerOrdenMaximo(10L)).thenReturn(0);
        when(huertoMultimediaRepository.save(any(HuertoMultimedia.class))).thenAnswer(inv -> {
            HuertoMultimedia m = inv.getArgument(0);
            m.setId(50L);
            return m;
        });
        when(huertoMultimediaMapper.toResponse(any(HuertoMultimedia.class))).thenAnswer(inv -> {
            HuertoMultimedia m = inv.getArgument(0);
            return new MedioHuertoResponse(
                    m.getId(), m.getTipo(), m.getRutaFoto(), m.getYoutubeVideoId(),
                    m.getDescripcion(), m.getOrden(), m.getCreadoEn());
        });

        MedioHuertoResponse respuesta = service.registrarVideo(
                CORREO, new RegistrarVideoHuertoRequest(url, "   "));

        assertThat(respuesta.tipo()).isEqualTo(TipoMedioHuerto.YOUTUBE);
        assertThat(respuesta.youtubeVideoId()).isEqualTo("dQw4w9WgXcQ");
        assertThat(respuesta.descripcion()).isNull();
        assertThat(respuesta.orden()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://vimeo.com/123456789",
        "https://youtube.com/watch?v=corto",
        "https://youtube.com.evil.com/watch?v=dQw4w9WgXcQ",
        "no es una url"
    })
    void registrarVideoRechazaEnlacesInvalidos(String urlInvalida) {
        assertThatThrownBy(() -> service.registrarVideo(
                CORREO, new RegistrarVideoHuertoRequest(urlInvalida, null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El enlace debe ser un video válido de YouTube (youtube.com o youtu.be)");
    }

    @Test
    void registrarVideoRechazaVideoRepetidoEnElMismoHuerto() {
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoRepository.findByComunidadIdParaActualizar(1L)).thenReturn(Optional.of(huerto));
        when(huertoMultimediaRepository.countByHuertoId(10L)).thenReturn(1L);
        when(huertoMultimediaRepository.existsByHuertoIdAndYoutubeVideoId(10L, "dQw4w9WgXcQ")).thenReturn(true);

        assertThatThrownBy(() -> service.registrarVideo(
                CORREO, new RegistrarVideoHuertoRequest("https://youtu.be/dQw4w9WgXcQ", null)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Este video ya está en la galería del huerto");
    }

    @Test
    void eliminarFotoProgramaBorradoEnDiscoDespuesDeConfirmar() {
        TransactionSynchronizationManager.initSynchronization();
        HuertoMultimedia foto = new HuertoMultimedia();
        foto.setId(7L);
        foto.setHuerto(huerto);
        foto.setTipo(TipoMedioHuerto.FOTO);
        foto.setRutaFoto("huertos/uuid.jpg");
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoMultimediaRepository.findByIdAndHuertoComunidadId(7L, 1L)).thenReturn(Optional.of(foto));

        service.eliminar(CORREO, 7L);

        verify(huertoMultimediaRepository).delete(foto);
        verify(almacenamientoService, never()).eliminar(any());

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(almacenamientoService).eliminar("huertos/uuid.jpg");
    }

    @Test
    void eliminarFotoNoFallaSiFallaBorradoEnDiscoDespuesDeConfirmar() {
        TransactionSynchronizationManager.initSynchronization();
        HuertoMultimedia foto = new HuertoMultimedia();
        foto.setId(7L);
        foto.setHuerto(huerto);
        foto.setTipo(TipoMedioHuerto.FOTO);
        foto.setRutaFoto("huertos/uuid.jpg");
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoMultimediaRepository.findByIdAndHuertoComunidadId(7L, 1L)).thenReturn(Optional.of(foto));
        doThrow(new RuntimeException("disco ocupado")).when(almacenamientoService).eliminar("huertos/uuid.jpg");

        service.eliminar(CORREO, 7L);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);

        verify(almacenamientoService).eliminar("huertos/uuid.jpg");
    }

    @Test
    void eliminarLanza404SiNoExisteOPerteneceAOtraComunidad() {
        when(comunidadRepository.findByResponsableCorreo(CORREO)).thenReturn(Optional.of(comunidad));
        when(huertoMultimediaRepository.findByIdAndHuertoComunidadId(88L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(CORREO, 88L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El elemento multimedia no existe en la galería de tu comunidad");
    }
}
