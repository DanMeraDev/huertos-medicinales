package com.huertos.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.SecurityConfig;
import com.huertos.dto.HiloForoModeracionDetalleResponse;
import com.huertos.dto.MensajeForoModeracionResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.model.CategoriaForo;
import com.huertos.model.EstadoPublicacionesModeracion;
import com.huertos.model.Rol;
import com.huertos.model.TipoPublicacionForo;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ModeracionForoService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ForoModeracionController.class)
@Import(SecurityConfig.class)
class ForoModeracionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ModeracionForoService moderacionForoService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void ocultaHiloConTecnicoMspYResponde204() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/hilos/10/ocultar")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Lenguaje inapropiado\"}"))
                .andExpect(status().isNoContent());

        verify(moderacionForoService)
                .ocultarHilo(eq("tecnico@msp.gob.ec"), eq(10L), eq(new MotivoModeracionRequest("Lenguaje inapropiado")));
    }

    @Test
    void ocultaMensajeConTecnicoMspYResponde204() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/mensajes/20/ocultar")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Promoción no autorizada\"}"))
                .andExpect(status().isNoContent());

        verify(moderacionForoService).ocultarMensaje(
                eq("tecnico@msp.gob.ec"), eq(20L), eq(new MotivoModeracionRequest("Promoción no autorizada")));
    }

    @Test
    void suspendeUsuarioForoConTecnicoMspYResponde204() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/usuarios/1/suspender")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Publicaciones inapropiadas reiteradas\"}"))
                .andExpect(status().isNoContent());

        verify(moderacionForoService).suspenderUsuarioForo(
                eq("tecnico@msp.gob.ec"),
                eq(1L),
                eq(new MotivoModeracionRequest("Publicaciones inapropiadas reiteradas")));
    }

    @Test
    void rechazaMotivoVacioAlOcultarCon400() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/hilos/10/ocultar")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.motivo").value("El motivo es obligatorio"));
        verifyNoInteractions(moderacionForoService);
    }

    @Test
    void rechazaMotivoMayorA300CaracteresAlSuspenderCon400() throws Exception {
        String motivoLargo = "x".repeat(301);
        mockMvc.perform(patch("/api/msp/foro/usuarios/1/suspender")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"" + motivoLargo + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.motivo").value("El motivo no puede superar los 300 caracteres"));
        verifyNoInteractions(moderacionForoService);
    }

    @Test
    void rechazaModeracionSinAutenticacionCon403() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/hilos/10/ocultar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Lenguaje inapropiado\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(moderacionForoService);
    }

    @Test
    void listaPublicacionesOcultasConTecnicoMspYResponde200() throws Exception {
        PublicacionModeracionResponse publicacion = new PublicacionModeracionResponse(
                20L,
                TipoPublicacionForo.RESPUESTA,
                10L,
                "Consulta sobre el riego",
                "Conviene regar temprano en la mañana.",
                1L,
                "Ana T.",
                Rol.USUARIO_FORO,
                true,
                LocalDateTime.of(2026, 12, 12, 11, 0),
                true,
                "Promoción no autorizada",
                "María P.",
                LocalDateTime.of(2026, 12, 12, 12, 0));
        when(moderacionForoService.listarPublicaciones(EstadoPublicacionesModeracion.OCULTAS, 0, 10))
                .thenReturn(PaginaResponse.de(new PageImpl<>(List.of(publicacion))));

        mockMvc.perform(get("/api/msp/foro/publicaciones?estado=OCULTAS&page=0&size=10")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].tipo").value("RESPUESTA"))
                .andExpect(jsonPath("$.contenido[0].oculto").value(true))
                .andExpect(jsonPath("$.contenido[0].motivoOcultacion").value("Promoción no autorizada"))
                .andExpect(jsonPath("$.contenido[0].moderadoPorNombre").value("María P."));

        verify(moderacionForoService).listarPublicaciones(EstadoPublicacionesModeracion.OCULTAS, 0, 10);
    }

    @Test
    void listaPublicacionesSinParametrosUsaTodasYLaPaginacionPorDefecto() throws Exception {
        when(moderacionForoService.listarPublicaciones(EstadoPublicacionesModeracion.TODAS, 0, 10))
                .thenReturn(PaginaResponse.de(new PageImpl<>(List.of())));

        mockMvc.perform(get("/api/msp/foro/publicaciones")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));

        verify(moderacionForoService).listarPublicaciones(EstadoPublicacionesModeracion.TODAS, 0, 10);
    }

    @Test
    void rechazaModeracionConRolNoMspCon403() throws Exception {
        mockMvc.perform(patch("/api/msp/foro/hilos/10/ocultar")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"Lenguaje inapropiado\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(moderacionForoService);
    }

    @Test
    void obtieneDetalleHiloParaModeracionConTecnicoMspYResponde200() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 12, 14, 0);
        MensajeForoModeracionResponse mensaje = new MensajeForoModeracionResponse(
                20L, "Respuesta de ciudadana.", 12L, "Rosa L.", Rol.USUARIO_FORO, false, false, fecha);
        HiloForoModeracionDetalleResponse detalle = new HiloForoModeracionDetalleResponse(
                10L, "Consulta sobre riego", "¿Cada cuántos días regar?", CategoriaForo.CULTIVO,
                5L, "María P.", Rol.USUARIO_FORO, true, fecha, List.of(mensaje));
        when(moderacionForoService.obtenerDetalleHiloParaModeracion(10L)).thenReturn(detalle);

        mockMvc.perform(get("/api/msp/foro/hilos/10")
                        .with(user("tecnico@msp.gob.ec").roles("TECNICO_MSP")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.autorId").value(5))
                .andExpect(jsonPath("$.autorActivo").value(true))
                .andExpect(jsonPath("$.mensajes[0].autorId").value(12))
                .andExpect(jsonPath("$.mensajes[0].autorActivo").value(false));
    }

    @Test
    void rechazaDetalleHiloModeracionSinAutenticacionOConOtroRolCon403() throws Exception {
        mockMvc.perform(get("/api/msp/foro/hilos/10"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/msp/foro/hilos/10")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(moderacionForoService);
    }
}
