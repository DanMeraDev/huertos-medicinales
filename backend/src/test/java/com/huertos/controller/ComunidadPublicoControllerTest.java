package com.huertos.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.repository.UsuarioRepository;
import com.huertos.config.SecurityConfig;
import com.huertos.dto.DirectorioComunidadResponse;
import com.huertos.dto.MedioHuertoResponse;
import com.huertos.exception.GlobalExceptionHandler;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.TipoCerca;
import com.huertos.model.TipoHuerto;
import com.huertos.model.TipoMedioHuerto;
import com.huertos.service.ComunidadService;
import com.huertos.service.HuertoGaleriaService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ComunidadPublicoController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class ComunidadPublicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComunidadService comunidadService;

    @MockitoBean
    private HuertoGaleriaService huertoGaleriaService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void obtenerDirectorioRetorna200SinAutenticacionConListado() throws Exception {
        DirectorioComunidadResponse item = new DirectorioComunidadResponse(
                3L,
                "Huerto Comunitario Allpa Viva",
                "Segundo Tránsito Amaguaña",
                "0991234567",
                "comunidad.allpa@huertos.gob.ec",
                14,
                "Pichincha",
                "Calderon",
                "Calle de las Rosas y Pasaje Los Pinos, lote 14",
                new BigDecimal("-0.0987123"),
                new BigDecimal("-78.4321456"),
                2650,
                TipoHuerto.INTEGRAL,
                DisenoPrincipal.VERTICAL,
                TipoCerca.CERCA_VIVA,
                3
        );

        when(comunidadService.obtenerDirectorioPublico()).thenReturn(List.of(item));

        mockMvc.perform(get("/api/publico/comunidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].nombre").value("Huerto Comunitario Allpa Viva"))
                .andExpect(jsonPath("$[0].nombreResponsable").value("Segundo Tránsito Amaguaña"))
                .andExpect(jsonPath("$[0].telefonoContacto").value("0991234567"))
                .andExpect(jsonPath("$[0].correoContacto").value("comunidad.allpa@huertos.gob.ec"))
                .andExpect(jsonPath("$[0].totalMiembros").value(14))
                .andExpect(jsonPath("$[0].provincia").value("Pichincha"))
                .andExpect(jsonPath("$[0].parroquia").value("Calderon"))
                .andExpect(jsonPath("$[0].direccion").value("Calle de las Rosas y Pasaje Los Pinos, lote 14"))
                .andExpect(jsonPath("$[0].latitud").value(-0.0987123))
                .andExpect(jsonPath("$[0].longitud").value(-78.4321456))
                .andExpect(jsonPath("$[0].altitudMsnm").value(2650))
                .andExpect(jsonPath("$[0].tipoHuerto").value("INTEGRAL"))
                .andExpect(jsonPath("$[0].disenoPrincipal").value("VERTICAL"))
                .andExpect(jsonPath("$[0].tipoCerca").value("CERCA_VIVA"))
                .andExpect(jsonPath("$[0].totalMediosGaleria").value(3));

        verify(comunidadService).obtenerDirectorioPublico();
    }

    @Test
    void obtenerDirectorioRetornaListaVaciaCuandoNoExistenComunidades() throws Exception {
        when(comunidadService.obtenerDirectorioPublico()).thenReturn(List.of());

        mockMvc.perform(get("/api/publico/comunidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(comunidadService).obtenerDirectorioPublico();
    }

    @Test
    void obtenerGaleriaPublicaRetorna200SinAutenticacion() throws Exception {
        MedioHuertoResponse medio = new MedioHuertoResponse(
                5L, TipoMedioHuerto.YOUTUBE, null, "dQw4w9WgXcQ", "Recorrido", 1, LocalDateTime.of(2026, 12, 10, 18, 0));
        when(huertoGaleriaService.listarGaleriaPublica(3L)).thenReturn(List.of(medio));

        mockMvc.perform(get("/api/publico/comunidades/3/galeria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].tipo").value("YOUTUBE"))
                .andExpect(jsonPath("$[0].youtubeVideoId").value("dQw4w9WgXcQ"));

        verify(huertoGaleriaService).listarGaleriaPublica(3L);
    }

    @Test
    void obtenerGaleriaPublicaDeComunidadInexistenteDevuelve404() throws Exception {
        when(huertoGaleriaService.listarGaleriaPublica(999L))
                .thenThrow(new RecursoNoEncontradoException("La comunidad solicitada no existe"));

        mockMvc.perform(get("/api/publico/comunidades/999/galeria"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("La comunidad solicitada no existe"));
    }
}
