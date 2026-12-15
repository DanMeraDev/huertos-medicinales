package com.huertos.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.SecurityConfig;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.HiloForoResumenResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.dto.PaginaResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.CategoriaForo;
import com.huertos.model.Rol;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ForoService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ForoPublicoController.class)
@Import(SecurityConfig.class)
class ForoPublicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ForoService foroService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void listaHilosPublicosSinAutenticacionConPaginacionYFiltros() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 12, 14, 0);
        HiloForoResumenResponse resumen = new HiloForoResumenResponse(
                1L, "Riego de menta", CategoriaForo.CULTIVO, "María P.", Rol.USUARIO_FORO, fecha, fecha, 2L);
        when(foroService.listarHilosPublicos("menta", CategoriaForo.CULTIVO, 0, 10))
                .thenReturn(new PaginaResponse<>(List.of(resumen), 0, 10, 1L, 1));

        mockMvc.perform(get("/api/publico/foro/hilos")
                        .param("q", "menta")
                        .param("categoria", "CULTIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(1))
                .andExpect(jsonPath("$.contenido[0].autorNombre").value("María P."))
                .andExpect(jsonPath("$.contenido[0].numeroRespuestas").value(2))
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void rechazaCategoriaInvalidaConBadRequest() throws Exception {
        mockMvc.perform(get("/api/publico/foro/hilos").param("categoria", "INEXISTENTE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtieneDetallePublicoDeHiloVisible() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 12, 14, 0);
        MensajeForoResponse mensaje = new MensajeForoResponse(
                10L, "Recomendamos riego matutino.", "Carlos M.", Rol.TECNICO_MSP, true, fecha);
        HiloForoDetalleResponse detalle = new HiloForoDetalleResponse(
                1L, "Riego de menta", "¿A qué hora regar?", CategoriaForo.CULTIVO,
                "María P.", Rol.USUARIO_FORO, fecha, List.of(mensaje));
        when(foroService.obtenerDetalleHiloPublico(1L)).thenReturn(detalle);

        mockMvc.perform(get("/api/publico/foro/hilos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.autorId").doesNotExist())
                .andExpect(jsonPath("$.autorActivo").doesNotExist())
                .andExpect(jsonPath("$.mensajes[0].esNotaOficialMsp").value(true))
                .andExpect(jsonPath("$.mensajes[0].autorId").doesNotExist())
                .andExpect(jsonPath("$.mensajes[0].autorActivo").doesNotExist());
    }

    @Test
    void responde404SiHiloNoExisteOEstarOculto() throws Exception {
        when(foroService.obtenerDetalleHiloPublico(99L))
                .thenThrow(new RecursoNoEncontradoException("El hilo indicado no existe"));

        mockMvc.perform(get("/api/publico/foro/hilos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("El hilo indicado no existe"));
    }
}
