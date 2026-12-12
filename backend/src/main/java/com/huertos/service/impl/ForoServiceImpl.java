package com.huertos.service.impl;

import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.HiloForoResumenResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.dto.PaginaResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Usuario;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ForoService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ForoServiceImpl implements ForoService {

    private static final int TAMANO_POR_DEFECTO = 10;
    private static final int TAMANO_MAXIMO = 50;
    private static final String MENSAJE_HILO_NO_EXISTE = "El hilo indicado no existe";

    private final ForoHiloRepository foroHiloRepository;
    private final ForoMensajeRepository foroMensajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PaginaResponse<HiloForoResumenResponse> listarHilosPublicos(
            String q, CategoriaForo categoria, int page, int size) {
        int paginaSegura = Math.max(0, page);
        int tamanoSeguro = size <= 0 ? TAMANO_POR_DEFECTO : Math.min(size, TAMANO_MAXIMO);
        String textoBusqueda = (q == null || q.isBlank()) ? null : q.trim();

        Pageable pageable = PageRequest.of(
                paginaSegura,
                tamanoSeguro,
                Sort.by(Sort.Order.desc("actualizadoEn"), Sort.Order.desc("id")));

        Page<ForoHilo> paginaHilos = foroHiloRepository.buscarVisibles(textoBusqueda, categoria, pageable);
        List<Long> hiloIds = paginaHilos.getContent().stream().map(ForoHilo::getId).toList();
        Map<Long, Long> conteos = obtenerConteosRespuestas(hiloIds);

        Page<HiloForoResumenResponse> respuesta = paginaHilos.map(hilo -> new HiloForoResumenResponse(
                hilo.getId(),
                hilo.getTitulo(),
                hilo.getCategoria(),
                formatearNombreCorto(hilo.getAutor().getNombreCompleto()),
                hilo.getAutor().getRol(),
                hilo.getCreadoEn(),
                hilo.getActualizadoEn(),
                conteos.getOrDefault(hilo.getId(), 0L)));

        return PaginaResponse.de(respuesta);
    }

    @Override
    @Transactional(readOnly = true)
    public HiloForoDetalleResponse obtenerDetalleHiloPublico(Long hiloId) {
        ForoHilo hilo = foroHiloRepository.findByIdAndOcultoFalse(hiloId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_HILO_NO_EXISTE));

        List<MensajeForoResponse> mensajes = foroMensajeRepository
                .findByHiloIdAndOcultoFalseOrderByCreadoEnAscIdAsc(hilo.getId())
                .stream()
                .map(this::aMensajeResponse)
                .toList();

        return new HiloForoDetalleResponse(
                hilo.getId(),
                hilo.getTitulo(),
                hilo.getContenido(),
                hilo.getCategoria(),
                formatearNombreCorto(hilo.getAutor().getNombreCompleto()),
                hilo.getAutor().getRol(),
                hilo.getCreadoEn(),
                mensajes);
    }

    @Override
    @Transactional
    public HiloForoDetalleResponse crearHilo(String correoAutor, CrearHiloForoRequest request) {
        Usuario autor = usuarioRepository.findByCorreo(correoAutor)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        LocalDateTime ahora = LocalDateTime.now(clock);
        ForoHilo hilo = new ForoHilo();
        hilo.setAutor(autor);
        hilo.setCategoria(request.categoria());
        hilo.setTitulo(request.titulo().trim());
        hilo.setContenido(request.contenido().trim());
        hilo.setOculto(false);
        hilo.setCreadoEn(ahora);
        hilo.setActualizadoEn(ahora);

        ForoHilo guardado = foroHiloRepository.save(hilo);
        return new HiloForoDetalleResponse(
                guardado.getId(),
                guardado.getTitulo(),
                guardado.getContenido(),
                guardado.getCategoria(),
                formatearNombreCorto(autor.getNombreCompleto()),
                autor.getRol(),
                guardado.getCreadoEn(),
                List.of());
    }

    @Override
    @Transactional
    public MensajeForoResponse responderHilo(String correoAutor, Long hiloId, CrearMensajeForoRequest request) {
        Usuario autor = usuarioRepository.findByCorreo(correoAutor)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        ForoHilo hilo = foroHiloRepository.findByIdAndOcultoFalse(hiloId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_HILO_NO_EXISTE));

        LocalDateTime ahora = LocalDateTime.now(clock);
        ForoMensaje mensaje = new ForoMensaje();
        mensaje.setHilo(hilo);
        mensaje.setAutor(autor);
        mensaje.setContenido(request.contenido().trim());
        mensaje.setEsNotaOficialMsp(false);
        mensaje.setOculto(false);
        mensaje.setCreadoEn(ahora);

        ForoMensaje guardado = foroMensajeRepository.save(mensaje);
        hilo.setActualizadoEn(ahora);
        foroHiloRepository.save(hilo);

        return aMensajeResponse(guardado);
    }

    private Map<Long, Long> obtenerConteosRespuestas(List<Long> hiloIds) {
        if (hiloIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> conteos = new HashMap<>();
        for (Object[] fila : foroMensajeRepository.contarVisiblesPorHiloIds(hiloIds)) {
            Long idHilo = (Long) fila[0];
            Long cantidad = (Long) fila[1];
            conteos.put(idHilo, cantidad);
        }
        return conteos;
    }

    private MensajeForoResponse aMensajeResponse(ForoMensaje mensaje) {
        return new MensajeForoResponse(
                mensaje.getId(),
                mensaje.getContenido(),
                formatearNombreCorto(mensaje.getAutor().getNombreCompleto()),
                mensaje.getAutor().getRol(),
                mensaje.isEsNotaOficialMsp(),
                mensaje.getCreadoEn());
    }

    private String formatearNombreCorto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0];
        }
        return partes[0] + " " + partes[1].charAt(0) + ".";
    }
}
