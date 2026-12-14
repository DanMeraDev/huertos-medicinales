package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.impl.ForoServiceImpl;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ForoServiceImplTest {

    private static final Instant INSTANTE = Instant.parse("2026-12-12T15:00:00Z");

    @Mock
    private ForoHiloRepository foroHiloRepository;

    @Mock
    private ForoMensajeRepository foroMensajeRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ForoServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(INSTANTE, ZoneOffset.UTC);
        service = new ForoServiceImpl(foroHiloRepository, foroMensajeRepository, usuarioRepository, clock);
    }

    @Test
    void listarHilosPublicosLimitaTamanoA50YFormateaNombreCortoYConteoRespuestas() {
        Usuario autorDosPalabras = crearUsuario(1L, "María Pérez", Rol.USUARIO_FORO);
        Usuario autorUnaPalabra = crearUsuario(2L, "Kinti", Rol.TECNICO_MSP);
        LocalDateTime fecha = LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC);

        ForoHilo hilo1 = crearHilo(10L, autorDosPalabras, "Riego de manzanilla", CategoriaForo.CULTIVO, fecha);
        ForoHilo hilo2 = crearHilo(11L, autorUnaPalabra, "Uso tradicional de ruda", CategoriaForo.SABERES_ANCESTRALES, fecha);

        when(foroHiloRepository.buscarVisibles(eq("manzanilla"), eq(CategoriaForo.CULTIVO), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(hilo1, hilo2)));
        when(foroMensajeRepository.contarVisiblesPorHiloIds(List.of(10L, 11L)))
                .thenReturn(List.<Object[]>of(new Object[] {10L, 3L}));

        PaginaResponse<HiloForoResumenResponse> resultado =
                service.listarHilosPublicos("  manzanilla  ", CategoriaForo.CULTIVO, -1, 100);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(foroHiloRepository).buscarVisibles(eq("manzanilla"), eq(CategoriaForo.CULTIVO), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(50);

        assertThat(resultado.contenido()).hasSize(2);
        assertThat(resultado.contenido().get(0).autorNombre()).isEqualTo("María P.");
        assertThat(resultado.contenido().get(0).autorRol()).isEqualTo(Rol.USUARIO_FORO);
        assertThat(resultado.contenido().get(0).numeroRespuestas()).isEqualTo(3L);
        assertThat(resultado.contenido().get(1).autorNombre()).isEqualTo("Kinti");
        assertThat(resultado.contenido().get(1).numeroRespuestas()).isZero();
    }

    @Test
    void obtenerDetalleHiloPublicoLanzaNotFoundSiNoExisteOUsuarioOculto() {
        when(foroHiloRepository.findByIdAndOcultoFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerDetalleHiloPublico(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El hilo indicado no existe");
    }

    @Test
    void crearHiloGuardaAutorDelTokenYDevuelveDetalle() {
        Usuario autor = crearUsuario(5L, "Segundo Tránsito Amaguaña", Rol.RESPONSABLE_COMUNIDAD);
        when(usuarioRepository.findByCorreo("resp@correo.com")).thenReturn(Optional.of(autor));
        when(foroHiloRepository.save(any(ForoHilo.class))).thenAnswer(inv -> {
            ForoHilo guardado = inv.getArgument(0);
            guardado.setId(25L);
            return guardado;
        });

        CrearHiloForoRequest request = new CrearHiloForoRequest(
                CategoriaForo.PLANTAS_MEDICINALES,
                "  Cuidados de la hierba luisa  ",
                "  ¿Cada cuántos días recomiendan regar en verano?  ");

        HiloForoDetalleResponse detalle = service.crearHilo("resp@correo.com", request);

        assertThat(detalle.id()).isEqualTo(25L);
        assertThat(detalle.titulo()).isEqualTo("Cuidados de la hierba luisa");
        assertThat(detalle.contenido()).isEqualTo("¿Cada cuántos días recomiendan regar en verano?");
        assertThat(detalle.autorNombre()).isEqualTo("Segundo T.");
        assertThat(detalle.autorRol()).isEqualTo(Rol.RESPONSABLE_COMUNIDAD);
        assertThat(detalle.mensajes()).isEmpty();
    }

    @Test
    void responderHiloGuardaRespuestaNoOficialYActualizaFechaActividadDelHilo() {
        Usuario autorHilo = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        Usuario autorRespuesta = crearUsuario(2L, "Carlos Mendoza", Rol.TECNICO_MSP);
        LocalDateTime antes = LocalDateTime.of(2026, 12, 10, 10, 0);
        ForoHilo hilo = crearHilo(12L, autorHilo, "Duda de compost", CategoriaForo.GENERAL, antes);

        when(usuarioRepository.findByCorreo("msp@correo.com")).thenReturn(Optional.of(autorRespuesta));
        when(foroHiloRepository.findByIdAndOcultoFalse(12L)).thenReturn(Optional.of(hilo));
        when(foroMensajeRepository.save(any(ForoMensaje.class))).thenAnswer(inv -> {
            ForoMensaje guardado = inv.getArgument(0);
            guardado.setId(44L);
            return guardado;
        });

        MensajeForoResponse respuesta = service.responderHilo(
                "msp@correo.com",
                12L,
                new CrearMensajeForoRequest("  Conviene voltear el compost cada semana.  ", true));

        assertThat(respuesta.id()).isEqualTo(44L);
        assertThat(respuesta.contenido()).isEqualTo("Conviene voltear el compost cada semana.");
        assertThat(respuesta.autorNombre()).isEqualTo("Carlos M.");
        assertThat(respuesta.autorRol()).isEqualTo(Rol.TECNICO_MSP);
        assertThat(respuesta.esNotaOficialMsp()).isFalse();
        assertThat(hilo.getActualizadoEn()).isEqualTo(LocalDateTime.ofInstant(INSTANTE, ZoneOffset.UTC));
    }

    @Test
    void responderHiloInexistenteUOcultoLanzaNotFound() {
        Usuario autor = crearUsuario(1L, "Ana Torres", Rol.USUARIO_FORO);
        when(usuarioRepository.findByCorreo("ana@correo.com")).thenReturn(Optional.of(autor));
        when(foroHiloRepository.findByIdAndOcultoFalse(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.responderHilo(
                "ana@correo.com",
                77L,
                new CrearMensajeForoRequest("Respuesta válida de prueba.")))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El hilo indicado no existe");
    }

    private Usuario crearUsuario(Long id, String nombre, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombreCompleto(nombre);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }

    private ForoHilo crearHilo(Long id, Usuario autor, String titulo, CategoriaForo categoria, LocalDateTime fecha) {
        ForoHilo hilo = new ForoHilo();
        hilo.setId(id);
        hilo.setAutor(autor);
        hilo.setTitulo(titulo);
        hilo.setContenido("Contenido de consulta comunitaria");
        hilo.setCategoria(categoria);
        hilo.setOculto(false);
        hilo.setCreadoEn(fecha);
        hilo.setActualizadoEn(fecha);
        return hilo;
    }
}
