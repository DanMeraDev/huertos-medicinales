package com.huertos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.SecurityConfig;
import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.exception.DemasiadosIntentosException;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ForoController.class)
@Import(SecurityConfig.class)
class ForoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ForoService foroService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void rechazaCrearHiloSinAutenticacionCon403() throws Exception {
        mockMvc.perform(post("/api/foro/hilos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoria\":\"CULTIVO\",\"titulo\":\"Riego\",\"contenido\":\"Contenido válido largo\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(foroService);
    }

    @Test
    void creaHiloConUsuarioAutenticadoYResponde201() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 12, 15, 0);
        when(foroService.crearHilo(eq("ciudadana@correo.com"), any(CrearHiloForoRequest.class)))
                .thenReturn(new HiloForoDetalleResponse(
                        3L, "Riego en verano", "¿Cada cuántos días regar?", CategoriaForo.CULTIVO,
                        5L, "María P.", Rol.USUARIO_FORO, true, fecha, List.of()));

        mockMvc.perform(post("/api/foro/hilos")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoria":"CULTIVO","titulo":"Riego en verano","contenido":"¿Cada cuántos días regar?"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.autorNombre").value("María P."));
    }

    @Test
    void validaCamposVaciosYFueraDeRangoAlCrearHiloConMensajesExactos() throws Exception {
        mockMvc.perform(post("/api/foro/hilos")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"contenido\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.categoria").value("La categoría es obligatoria"))
                .andExpect(jsonPath("$.errores.titulo").value("El título es obligatorio"))
                .andExpect(jsonPath("$.errores.contenido").value("El contenido es obligatorio"));

        mockMvc.perform(post("/api/foro/hilos")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoria\":\"GENERAL\",\"titulo\":\"Hola\",\"contenido\":\"Corto\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").value("El título debe tener entre 5 y 150 caracteres"))
                .andExpect(jsonPath("$.errores.contenido").value("El contenido debe tener entre 10 y 2000 caracteres"));
    }

    @Test
    void publicaRespuestaConUsuarioAutenticadoYResponde201() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 12, 15, 10);
        when(foroService.responderHilo(eq("resp@correo.com"), eq(3L), any(CrearMensajeForoRequest.class)))
                .thenReturn(new MensajeForoResponse(
                        8L, "Conviene regar temprano en la mañana.", 7L, "Juan R.",
                        Rol.RESPONSABLE_COMUNIDAD, true, false, fecha));

        mockMvc.perform(post("/api/foro/hilos/3/mensajes")
                        .with(user("resp@correo.com").roles("RESPONSABLE_COMUNIDAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Conviene regar temprano en la mañana.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.esNotaOficialMsp").value(false));
    }

    @Test
    void crearHiloSuperaLimiteDePublicacionesResponde429() throws Exception {
        when(foroService.crearHilo(eq("ciudadana@correo.com"), any(CrearHiloForoRequest.class)))
                .thenThrow(new DemasiadosIntentosException(
                        "Alcanzaste el límite de 10 publicaciones por hora. Intenta nuevamente más tarde."));

        mockMvc.perform(post("/api/foro/hilos")
                        .with(user("ciudadana@correo.com").roles("USUARIO_FORO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoria":"CULTIVO","titulo":"Riego en verano","contenido":"¿Cada cuántos días regar?"}
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail")
                        .value("Alcanzaste el límite de 10 publicaciones por hora. Intenta nuevamente más tarde."));
    }

    @Test
    void validaContenidoVacioAlResponderHilo() throws Exception {
        mockMvc.perform(post("/api/foro/hilos/3/mensajes")
                        .with(user("resp@correo.com").roles("RESPONSABLE_COMUNIDAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contenido").value("El contenido es obligatorio"));
    }
}
