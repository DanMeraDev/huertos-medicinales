package com.huertos.service.impl;

import com.huertos.dto.HiloForoModeracionDetalleResponse;
import com.huertos.dto.MensajeForoModeracionResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.EstadoPublicacionesModeracion;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Rol;
import com.huertos.model.TipoPublicacionForo;
import com.huertos.model.Usuario;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ModeracionForoService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModeracionForoServiceImpl implements ModeracionForoService {

    private static final String MENSAJE_HILO_NO_EXISTE = "El hilo indicado no existe";
    private static final String MENSAJE_PUBLICACION_NO_EXISTE = "La publicación indicada no existe";
    private static final String MENSAJE_PUBLICACION_YA_OCULTA = "La publicación ya está oculta";
    private static final String MENSAJE_USUARIO_NO_EXISTE = "El usuario indicado no existe";
    private static final String MENSAJE_SOLO_USUARIO_FORO = "Solo se pueden suspender cuentas de usuarios del foro";
    private static final String MENSAJE_CUENTA_YA_SUSPENDIDA = "La cuenta ya está suspendida";
    private static final int TAMANO_POR_DEFECTO = 10;
    private static final int TAMANO_MAXIMO = 50;
    private static final int PAGINA_MAXIMA = 100;
    private static final int MAXIMO_EXTRACTO = 120;

    private final ForoHiloRepository foroHiloRepository;
    private final ForoMensajeRepository foroMensajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void ocultarHilo(String correoModerador, Long hiloId, MotivoModeracionRequest request) {
        Usuario moderador = obtenerModerador(correoModerador);
        ForoHilo hilo = foroHiloRepository.findById(hiloId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_PUBLICACION_NO_EXISTE));
        if (hilo.isOculto()) {
            throw new ReglaNegocioException(MENSAJE_PUBLICACION_YA_OCULTA);
        }
        hilo.setOculto(true);
        hilo.setMotivoOcultacion(request.motivo().trim());
        hilo.setModeradoPor(moderador);
        hilo.setModeradoEn(LocalDateTime.now(clock));
        foroHiloRepository.save(hilo);
    }

    @Override
    @Transactional
    public void ocultarMensaje(String correoModerador, Long mensajeId, MotivoModeracionRequest request) {
        Usuario moderador = obtenerModerador(correoModerador);
        ForoMensaje mensaje = foroMensajeRepository.findById(mensajeId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_PUBLICACION_NO_EXISTE));
        if (mensaje.isOculto()) {
            throw new ReglaNegocioException(MENSAJE_PUBLICACION_YA_OCULTA);
        }
        mensaje.setOculto(true);
        mensaje.setMotivoOcultacion(request.motivo().trim());
        mensaje.setModeradoPor(moderador);
        mensaje.setModeradoEn(LocalDateTime.now(clock));
        foroMensajeRepository.save(mensaje);
    }

    @Override
    @Transactional
    public void suspenderUsuarioForo(String correoModerador, Long usuarioId, MotivoModeracionRequest request) {
        Usuario moderador = obtenerModerador(correoModerador);
        Usuario objetivo = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_USUARIO_NO_EXISTE));
        if (objetivo.getRol() != Rol.USUARIO_FORO) {
            throw new ReglaNegocioException(MENSAJE_SOLO_USUARIO_FORO);
        }
        if (objetivo.getSuspendidoEn() != null) {
            throw new ReglaNegocioException(MENSAJE_CUENTA_YA_SUSPENDIDA);
        }
        objetivo.setActivo(false);
        objetivo.setMotivoSuspension(request.motivo().trim());
        objetivo.setSuspendidoPor(moderador);
        objetivo.setSuspendidoEn(LocalDateTime.now(clock));
        usuarioRepository.save(objetivo);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaResponse<PublicacionModeracionResponse> listarPublicaciones(
            EstadoPublicacionesModeracion estado, int page, int size) {
        int paginaSegura = Math.min(Math.max(0, page), PAGINA_MAXIMA);
        int tamanoSeguro = size <= 0 ? TAMANO_POR_DEFECTO : Math.min(size, TAMANO_MAXIMO);
        Boolean oculto = estado == EstadoPublicacionesModeracion.VISIBLES
                ? Boolean.FALSE
                : estado == EstadoPublicacionesModeracion.OCULTAS ? Boolean.TRUE : null;

        long limite = (long) paginaSegura * tamanoSeguro + tamanoSeguro;
        Pageable pageableHastaPagina = PageRequest.of(0, (int) Math.min(limite, Integer.MAX_VALUE));
        Page<ForoHilo> hilos = foroHiloRepository.buscarParaModeracion(oculto, pageableHastaPagina);
        Page<ForoMensaje> mensajes = foroMensajeRepository.buscarParaModeracion(oculto, pageableHastaPagina);
        long total = hilos.getTotalElements() + mensajes.getTotalElements();

        List<PublicacionModeracionResponse> combinadas = Stream.concat(
                        hilos.getContent().stream().map(this::aPublicacionModeracion),
                        mensajes.getContent().stream().map(this::aPublicacionModeracion))
                .sorted(Comparator.comparing(
                                PublicacionModeracionResponse::creadoEn, Comparator.reverseOrder())
                        .thenComparing(PublicacionModeracionResponse::id, Comparator.reverseOrder()))
                .toList();
        long desde = (long) paginaSegura * tamanoSeguro;
        List<PublicacionModeracionResponse> contenido = combinadas.stream()
                .skip(desde)
                .limit(tamanoSeguro)
                .toList();

        return PaginaResponse.de(new PageImpl<>(contenido, PageRequest.of(paginaSegura, tamanoSeguro), total));
    }

    @Override
    @Transactional(readOnly = true)
    public HiloForoModeracionDetalleResponse obtenerDetalleHiloParaModeracion(Long hiloId) {
        ForoHilo hilo = foroHiloRepository.findByIdAndOcultoFalse(hiloId)
                .orElseThrow(() -> new RecursoNoEncontradoException(MENSAJE_HILO_NO_EXISTE));

        List<MensajeForoModeracionResponse> mensajes = foroMensajeRepository
                .findByHiloIdAndOcultoFalseOrderByCreadoEnAscIdAsc(hilo.getId())
                .stream()
                .map(this::aMensajeModeracion)
                .toList();

        return new HiloForoModeracionDetalleResponse(
                hilo.getId(),
                hilo.getTitulo(),
                hilo.getContenido(),
                hilo.getCategoria(),
                hilo.getAutor().getId(),
                formatearNombreCorto(hilo.getAutor().getNombreCompleto()),
                hilo.getAutor().getRol(),
                hilo.getAutor().isActivo(),
                hilo.getCreadoEn(),
                mensajes);
    }

    private MensajeForoModeracionResponse aMensajeModeracion(ForoMensaje mensaje) {
        return new MensajeForoModeracionResponse(
                mensaje.getId(),
                mensaje.getContenido(),
                mensaje.getAutor().getId(),
                formatearNombreCorto(mensaje.getAutor().getNombreCompleto()),
                mensaje.getAutor().getRol(),
                mensaje.getAutor().isActivo(),
                mensaje.isEsNotaOficialMsp(),
                mensaje.getCreadoEn());
    }

    private PublicacionModeracionResponse aPublicacionModeracion(ForoHilo hilo) {
        return new PublicacionModeracionResponse(
                hilo.getId(),
                TipoPublicacionForo.HILO,
                hilo.getId(),
                hilo.getTitulo(),
                extractoDe(hilo.getContenido()),
                hilo.getAutor().getId(),
                formatearNombreCorto(hilo.getAutor().getNombreCompleto()),
                hilo.getAutor().getRol(),
                hilo.getAutor().isActivo(),
                hilo.getCreadoEn(),
                hilo.isOculto(),
                hilo.getMotivoOcultacion(),
                nombreDeModerador(hilo.getModeradoPor()),
                hilo.getModeradoEn());
    }

    private PublicacionModeracionResponse aPublicacionModeracion(ForoMensaje mensaje) {
        return new PublicacionModeracionResponse(
                mensaje.getId(),
                TipoPublicacionForo.RESPUESTA,
                mensaje.getHilo().getId(),
                mensaje.getHilo().getTitulo(),
                extractoDe(mensaje.getContenido()),
                mensaje.getAutor().getId(),
                formatearNombreCorto(mensaje.getAutor().getNombreCompleto()),
                mensaje.getAutor().getRol(),
                mensaje.getAutor().isActivo(),
                mensaje.getCreadoEn(),
                mensaje.isOculto(),
                mensaje.getMotivoOcultacion(),
                nombreDeModerador(mensaje.getModeradoPor()),
                mensaje.getModeradoEn());
    }

    private String extractoDe(String contenido) {
        if (contenido == null || contenido.length() <= MAXIMO_EXTRACTO) {
            return contenido;
        }
        return contenido.substring(0, MAXIMO_EXTRACTO);
    }

    private String nombreDeModerador(Usuario moderadoPor) {
        return moderadoPor == null ? null : formatearNombreCorto(moderadoPor.getNombreCompleto());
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

    private Usuario obtenerModerador(String correoModerador) {
        return usuarioRepository.findByCorreo(correoModerador)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
