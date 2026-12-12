package com.huertos.config;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.controller.PingController;
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.PingService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PingController.class)
@Import(SecurityConfig.class)
class SeguridadForoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private PingService pingService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void elUsuarioDelForoEntraALasRutasDelForoYCambiaSuClave() throws Exception {
        String token = tokenForo();

        mockMvc.perform(get("/api/foro/hilos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/usuarios/cambiar-clave")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void elUsuarioDelForoRecibe403EnLasRutasPrivadas() throws Exception {
        String token = tokenForo();

        mockMvc.perform(post("/api/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/comunidad/siembras").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/bodega/comunidades/1/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/msp/foro/hilos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/solicitudes-comunidad").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void sinTokenLasRutasDelForoDevuelven403() throws Exception {
        mockMvc.perform(get("/api/foro/hilos")).andExpect(status().isForbidden());
    }

    private String tokenForo() {
        Usuario usuario = new Usuario();
        usuario.setId(21L);
        usuario.setCorreo("foro@correo.com");
        usuario.setPasswordHash("$2a$10$hashDeLaClaveActual");
        usuario.setRol(Rol.USUARIO_FORO);
        usuario.setActivo(true);
        usuario.setRequiereCambioClave(false);
        when(usuarioRepository.findByCorreo(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        return jwtService.generarToken(usuario);
    }
}
