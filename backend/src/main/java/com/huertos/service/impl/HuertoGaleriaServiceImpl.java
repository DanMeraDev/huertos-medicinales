package com.huertos.service.impl;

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
import com.huertos.service.AlmacenamientoService;
import com.huertos.service.HuertoGaleriaService;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class HuertoGaleriaServiceImpl implements HuertoGaleriaService {

    private static final int MAX_ELEMENTOS_GALERIA = 10;
    private static final Pattern PATRON_VIDEO_ID = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Set<String> HOSTS_YOUTUBE = Set.of("youtube.com", "www.youtube.com", "m.youtube.com");

    private final ComunidadRepository comunidadRepository;
    private final HuertoRepository huertoRepository;
    private final HuertoMultimediaRepository huertoMultimediaRepository;
    private final AlmacenamientoService almacenamientoService;
    private final HuertoMultimediaMapper huertoMultimediaMapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<MedioHuertoResponse> listarMiGaleria(String correoResponsable) {
        Comunidad comunidad = obtenerComunidadPorCorreo(correoResponsable);
        Huerto huerto = huertoRepository.findByComunidadId(comunidad.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el huerto de la comunidad"));
        return listarPorHuerto(huerto.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedioHuertoResponse> listarGaleriaPublica(Long comunidadId) {
        comunidadRepository.findById(comunidadId)
                .filter(Comunidad::isActiva)
                .orElseThrow(() -> new RecursoNoEncontradoException("La comunidad solicitada no existe"));
        return huertoRepository.findByComunidadId(comunidadId)
                .map(huerto -> listarPorHuerto(huerto.getId()))
                .orElse(List.of());
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MedioHuertoResponse subirFoto(String correoResponsable, MultipartFile archivo, String descripcion) {
        Huerto huerto = obtenerHuertoBloqueado(correoResponsable);
        validarLimiteGaleria(huerto.getId());

        String rutaFoto = almacenamientoService.guardar(archivo, "huertos");
        registrarLimpiezaSiRevierte(rutaFoto);

        HuertoMultimedia medio = nuevoMedio(huerto, TipoMedioHuerto.FOTO, normalizarDescripcion(descripcion));
        medio.setRutaFoto(rutaFoto);
        return huertoMultimediaMapper.toResponse(huertoMultimediaRepository.save(medio));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MedioHuertoResponse registrarVideo(String correoResponsable, RegistrarVideoHuertoRequest request) {
        String videoId = extraerYoutubeVideoId(request.url());
        Huerto huerto = obtenerHuertoBloqueado(correoResponsable);
        validarLimiteGaleria(huerto.getId());

        if (huertoMultimediaRepository.existsByHuertoIdAndYoutubeVideoId(huerto.getId(), videoId)) {
            throw new ReglaNegocioException("Este video ya está en la galería del huerto");
        }

        HuertoMultimedia medio = nuevoMedio(huerto, TipoMedioHuerto.YOUTUBE, normalizarDescripcion(request.descripcion()));
        medio.setYoutubeVideoId(videoId);
        return huertoMultimediaMapper.toResponse(huertoMultimediaRepository.save(medio));
    }

    @Override
    @Transactional
    public void eliminar(String correoResponsable, Long medioId) {
        Comunidad comunidad = obtenerComunidadPorCorreo(correoResponsable);
        HuertoMultimedia medio = huertoMultimediaRepository.findByIdAndHuertoComunidadId(medioId, comunidad.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El elemento multimedia no existe en la galería de tu comunidad"));
        String rutaFoto = medio.getTipo() == TipoMedioHuerto.FOTO ? medio.getRutaFoto() : null;
        huertoMultimediaRepository.delete(medio);
        if (rutaFoto != null) {
            programarEliminacionTrasConfirmar(rutaFoto);
        }
    }

    private List<MedioHuertoResponse> listarPorHuerto(Long huertoId) {
        return huertoMultimediaRepository.findByHuertoIdOrderByOrdenAsc(huertoId)
                .stream()
                .map(huertoMultimediaMapper::toResponse)
                .toList();
    }

    private Comunidad obtenerComunidadPorCorreo(String correoResponsable) {
        return comunidadRepository.findByResponsableCorreo(correoResponsable)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una comunidad asociada al usuario"));
    }

    private Huerto obtenerHuertoBloqueado(String correoResponsable) {
        Comunidad comunidad = obtenerComunidadPorCorreo(correoResponsable);
        return huertoRepository.findByComunidadIdParaActualizar(comunidad.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el huerto de la comunidad"));
    }

    private void validarLimiteGaleria(Long huertoId) {
        if (huertoMultimediaRepository.countByHuertoId(huertoId) >= MAX_ELEMENTOS_GALERIA) {
            throw new ReglaNegocioException(
                    "La galería del huerto alcanzó el límite máximo de 10 elementos multimedia");
        }
    }

    private HuertoMultimedia nuevoMedio(Huerto huerto, TipoMedioHuerto tipo, String descripcion) {
        HuertoMultimedia medio = new HuertoMultimedia();
        medio.setHuerto(huerto);
        medio.setTipo(tipo);
        medio.setDescripcion(descripcion);
        medio.setOrden(huertoMultimediaRepository.obtenerOrdenMaximo(huerto.getId()) + 1);
        medio.setCreadoEn(LocalDateTime.now(clock));
        return medio;
    }

    private String normalizarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        return descripcion.strip();
    }

    private String extraerYoutubeVideoId(String urlCruda) {
        URI uri;
        try {
            uri = new URI(urlCruda.strip());
        } catch (URISyntaxException e) {
            throw enlaceYoutubeInvalido();
        }
        String esquema = uri.getScheme();
        String host = uri.getHost();
        if (esquema == null || host == null
                || (!"https".equalsIgnoreCase(esquema) && !"http".equalsIgnoreCase(esquema))) {
            throw enlaceYoutubeInvalido();
        }
        String hostNormalizado = host.toLowerCase(Locale.ROOT);
        String path = uri.getPath() == null ? "" : uri.getPath();
        String candidato = null;

        if ("youtu.be".equals(hostNormalizado)) {
            candidato = extraerPrimerSegmento(path);
        } else if (HOSTS_YOUTUBE.contains(hostNormalizado)) {
            if ("/watch".equals(path)) {
                candidato = extraerParametroQuery(uri.getRawQuery(), "v");
            } else if (path.startsWith("/shorts/")) {
                candidato = extraerPrimerSegmento(path.substring("/shorts/".length()));
            }
        }

        if (candidato == null || !PATRON_VIDEO_ID.matcher(candidato).matches()) {
            throw enlaceYoutubeInvalido();
        }
        return candidato;
    }

    private String extraerPrimerSegmento(String path) {
        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.isEmpty() || limpio.contains("/")) {
            return null;
        }
        return limpio;
    }

    private String extraerParametroQuery(String query, String nombre) {
        if (query == null || query.isBlank()) {
            return null;
        }
        for (String par : query.split("&")) {
            int separador = par.indexOf('=');
            if (separador > 0 && nombre.equals(par.substring(0, separador))) {
                return par.substring(separador + 1);
            }
        }
        return null;
    }

    private ReglaNegocioException enlaceYoutubeInvalido() {
        return new ReglaNegocioException("El enlace debe ser un video válido de YouTube (youtube.com o youtu.be)");
    }

    private void registrarLimpiezaSiRevierte(String rutaFoto) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == TransactionSynchronization.STATUS_ROLLED_BACK) {
                    almacenamientoService.eliminar(rutaFoto);
                }
            }
        });
    }

    private void programarEliminacionTrasConfirmar(String rutaFoto) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            intentarEliminar(rutaFoto);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                intentarEliminar(rutaFoto);
            }
        });
    }

    private void intentarEliminar(String rutaFoto) {
        try {
            almacenamientoService.eliminar(rutaFoto);
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar el archivo {} tras confirmar la transacción", rutaFoto, e);
        }
    }
}
