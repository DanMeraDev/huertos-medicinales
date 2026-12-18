package com.huertos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.JwtService;
import com.huertos.config.SecurityConfig;
import com.huertos.dto.MedioHuertoResponse;
import com.huertos.dto.RegistrarVideoHuertoRequest;
import com.huertos.exception.FormatoImagenNoAdmitidoException;
import com.huertos.exception.GlobalExceptionHandler;
import com.huertos.exception.ImagenDemasiadoGrandeException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.Rol;
import com.huertos.model.TipoMedioHuerto;
import com.huertos.model.Usuario;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.HuertoGaleriaService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HuertoGaleriaController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class HuertoGaleriaControllerTest {

    private static final String RUTA_BASE = "/api/comunidad/huerto/galeria";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private HuertoGaleriaService huertoGaleriaService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String tokenResponsable;
    private String tokenTecnico;

    @BeforeEach
    void setUp() {
        tokenResponsable = generarToken("responsable@correo.com", Rol.RESPONSABLE_COMUNIDAD);
        tokenTecnico = generarToken("tecnico@correo.com", Rol.TECNICO_MSP);
    }

    @Test
    void listarMiGaleriaDevuelve200ParaResponsable() throws Exception {
        MedioHuertoResponse medio = new MedioHuertoResponse(
                1L, TipoMedioHuerto.FOTO, "huertos/a.jpg", null, "Camas", 1, LocalDateTime.of(2026, 12, 10, 18, 0));
        when(huertoGaleriaService.listarMiGaleria("responsable@correo.com")).thenReturn(List.of(medio));

        mockMvc.perform(get(RUTA_BASE).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].rutaFoto").value("huertos/a.jpg"));
    }

    @Test
    void listarMiGaleriaSinTokenOConTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(get(RUTA_BASE)).andExpect(status().isForbidden());
        mockMvc.perform(get(RUTA_BASE).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
    }

    @Test
    void subirFotoValidaDevuelve201() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "huerto.jpg", "image/jpeg", new byte[] {1, 2});
        MedioHuertoResponse creado = new MedioHuertoResponse(
                2L, TipoMedioHuerto.FOTO, "huertos/b.jpg", null, "Invernadero", 1, LocalDateTime.of(2026, 12, 10, 18, 0));
        when(huertoGaleriaService.subirFoto(eq("responsable@correo.com"), any(), eq("Invernadero"))).thenReturn(creado);

        mockMvc.perform(multipart(RUTA_BASE + "/fotos")
                        .file(archivo)
                        .param("descripcion", "Invernadero")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.rutaFoto").value("huertos/b.jpg"));
    }

    @Test
    void subirFotoConArchivoInvalidoOGandeDevuelve415Y413() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "falsa.jpg", "image/jpeg", new byte[] {1});
        when(huertoGaleriaService.subirFoto(eq("responsable@correo.com"), any(), any()))
                .thenThrow(new FormatoImagenNoAdmitidoException())
                .thenThrow(new ImagenDemasiadoGrandeException());

        mockMvc.perform(multipart(RUTA_BASE + "/fotos")
                        .file(archivo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isUnsupportedMediaType());

        mockMvc.perform(multipart(RUTA_BASE + "/fotos")
                        .file(archivo)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isContentTooLarge());
    }

    @Test
    void subirFotoConDescripcionLargaDevuelve400() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "huerto.jpg", "image/jpeg", new byte[] {1});

        mockMvc.perform(multipart(RUTA_BASE + "/fotos")
                        .file(archivo)
                        .param("descripcion", "a".repeat(201))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La descripción admite hasta 200 caracteres"));
    }

    @Test
    void registrarVideoValidoDevuelve201() throws Exception {
        MedioHuertoResponse creado = new MedioHuertoResponse(
                3L, TipoMedioHuerto.YOUTUBE, null, "dQw4w9WgXcQ", "Tour", 1, LocalDateTime.of(2026, 12, 10, 18, 0));
        when(huertoGaleriaService.registrarVideo(
                eq("responsable@correo.com"), any(RegistrarVideoHuertoRequest.class))).thenReturn(creado);

        mockMvc.perform(post(RUTA_BASE + "/videos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://youtu.be/dQw4w9WgXcQ", "descripcion": "Tour"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.youtubeVideoId").value("dQw4w9WgXcQ"));
    }

    @Test
    void registrarVideoConUrlVaciaOLimiteDevuelve400() throws Exception {
        mockMvc.perform(post(RUTA_BASE + "/videos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.url").value("El enlace de YouTube es obligatorio"));

        when(huertoGaleriaService.registrarVideo(eq("responsable@correo.com"), any()))
                .thenThrow(new ReglaNegocioException(
                        "La galería del huerto alcanzó el límite máximo de 10 elementos multimedia"));

        mockMvc.perform(post(RUTA_BASE + "/videos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://youtu.be/dQw4w9WgXcQ"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("La galería del huerto alcanzó el límite máximo de 10 elementos multimedia"));
    }

    @Test
    void eliminarDevuelve204O404SiNoExiste() throws Exception {
        doNothing().when(huertoGaleriaService).eliminar("responsable@correo.com", 5L);
        doThrow(new RecursoNoEncontradoException("El elemento multimedia no existe en la galería de tu comunidad"))
                .when(huertoGaleriaService).eliminar("responsable@correo.com", 99L);

        mockMvc.perform(delete(RUTA_BASE + "/5")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete(RUTA_BASE + "/99")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("El elemento multimedia no existe en la galería de tu comunidad"));
    }

    private String generarToken(String correo, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setPasswordHash("hash");
        usuario.setRol(rol);
        usuario.setActivo(true);
        when(usuarioRepository.findByCorreo(correo)).thenReturn(Optional.of(usuario));
        return jwtService.generarToken(usuario);
    }
}
