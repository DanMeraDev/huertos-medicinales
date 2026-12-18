package com.huertos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huertos.repository.UsuarioRepository;
import com.huertos.config.SecurityConfig;
import com.huertos.dto.ActualizarEstadoSiembraRequest;
import com.huertos.dto.RegistrarSiembraRequest;
import com.huertos.dto.SiembraDetalleResponse;
import com.huertos.exception.GlobalExceptionHandler;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.CausaFracaso;
import com.huertos.model.CualidadTermica;
import com.huertos.model.EstadoCultivo;
import com.huertos.model.FaseLunar;
import com.huertos.service.SiembraService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SiembraController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SiembraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @MockitoBean
    private SiembraService siembraService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void registrarSiembra_retorna201CreatedParaResponsableComunidad() throws Exception {
        var request = new RegistrarSiembraRequest(
                10L,
                25L,
                new BigDecimal("4.50"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        var response = new SiembraDetalleResponse(
                1L,
                10L,
                "Zona Andina",
                25L,
                55L,
                "Manzanilla",
                CualidadTermica.CALIENTE,
                new BigDecimal("4.50"),
                request.fechaSiembra(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false,
                EstadoCultivo.SEMBRADO,
                null,
                null
        );

        when(siembraService.registrarSiembra(eq("resp@huertos.gob.ec"), any(RegistrarSiembraRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.subhuertoId").value(10L))
                .andExpect(jsonPath("$.nombreSubhuerto").value("Zona Andina"))
                .andExpect(jsonPath("$.bodegaMaterialId").value(25L))
                .andExpect(jsonPath("$.plantaId").value(55L))
                .andExpect(jsonPath("$.nombreComunPlanta").value("Manzanilla"))
                .andExpect(jsonPath("$.cualidadTermica").value("CALIENTE"))
                .andExpect(jsonPath("$.cantidadSembrada").value(4.50))
                .andExpect(jsonPath("$.tuvoAlertaAltitud").value(false))
                .andExpect(jsonPath("$.estadoCultivo").value("SEMBRADO"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void registrarSiembra_retorna400BadRequestCuandoCantidadEsNegativa() throws Exception {
        var request = new RegistrarSiembraRequest(
                10L,
                25L,
                new BigDecimal("-2.00"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void registrarSiembra_retorna400BadRequestCuandoStockInsuficiente() throws Exception {
        var request = new RegistrarSiembraRequest(
                10L,
                25L,
                new BigDecimal("20.00"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false
        );

        when(siembraService.registrarSiembra(eq("resp@huertos.gob.ec"), any(RegistrarSiembraRequest.class)))
                .thenThrow(new ReglaNegocioException("Stock insuficiente en bodega"));

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Stock insuficiente en bodega"));
    }

    @Test
    @WithMockUser(username = "tecnico@msp.gob.ec", roles = "TECNICO_MSP")
    void registrarSiembra_retorna403ForbiddenParaTecnicoMSP() throws Exception {
        var request = new RegistrarSiembraRequest(
                10L,
                25L,
                new BigDecimal("2.00"),
                LocalDate.now(),
                FaseLunar.PURA_KILLA_LLENA,
                false
        );

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarSiembra_retorna403ForbiddenParaAnonimo() throws Exception {
        var request = new RegistrarSiembraRequest(
                10L,
                25L,
                new BigDecimal("2.00"),
                LocalDate.now(),
                FaseLunar.PURA_KILLA_LLENA,
                false
        );

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void registrarSiembra_aceptaElCuerpoSinConfirmacionDeAltitud() throws Exception {
        when(siembraService.registrarSiembra(eq("resp@huertos.gob.ec"), any(RegistrarSiembraRequest.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/comunidad/siembras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"subhuertoId":10,"bodegaMaterialId":25,"cantidadSembrada":4.50,
                                 "fechaSiembra":"2026-11-10","faseLunarSiembra":"WINAK_KILLA_CRECIENTE"}
                                """))
                .andExpect(status().isCreated());
    }

    private SiembraDetalleResponse respuestaSiembra(EstadoCultivo estado, CausaFracaso causa, String observacion) {
        return new SiembraDetalleResponse(
                1L,
                10L,
                "Zona Andina",
                25L,
                55L,
                "Manzanilla",
                CualidadTermica.CALIENTE,
                new BigDecimal("4.50"),
                LocalDate.now(),
                FaseLunar.WINAK_KILLA_CRECIENTE,
                false,
                estado,
                causa,
                observacion);
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void listarSiembras_retorna200ParaResponsableComunidad() throws Exception {
        when(siembraService.listarPorResponsable("resp@huertos.gob.ec"))
                .thenReturn(List.of(respuestaSiembra(EstadoCultivo.SEMBRADO, null, null)));

        mockMvc.perform(get("/api/comunidad/siembras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].estadoCultivo").value("SEMBRADO"))
                .andExpect(jsonPath("$[0].causaPerdida").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$[0].observacionPerdida").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    @WithMockUser(username = "tecnico@msp.gob.ec", roles = "TECNICO_MSP")
    void listarSiembras_retorna403ParaTecnicoMSP() throws Exception {
        mockMvc.perform(get("/api/comunidad/siembras"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarSiembras_retorna403ParaAnonimo() throws Exception {
        mockMvc.perform(get("/api/comunidad/siembras"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna200ParaResponsableComunidad() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.EN_CRECIMIENTO, null, null);
        when(siembraService.actualizarEstado(eq("resp@huertos.gob.ec"), eq(1L), any(ActualizarEstadoSiembraRequest.class)))
                .thenReturn(respuestaSiembra(EstadoCultivo.EN_CRECIMIENTO, null, null));

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCultivo").value("EN_CRECIMIENTO"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_aPERDIDO_retorna200ConCausaYObservacion() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.PERDIDO, CausaFracaso.PLAGA_ENFERMEDAD, "Plaga detectada");
        when(siembraService.actualizarEstado(eq("resp@huertos.gob.ec"), eq(1L), any(ActualizarEstadoSiembraRequest.class)))
                .thenReturn(respuestaSiembra(EstadoCultivo.PERDIDO, CausaFracaso.PLAGA_ENFERMEDAD, "Plaga detectada"));

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCultivo").value("PERDIDO"))
                .andExpect(jsonPath("$.causaPerdida").value("PLAGA_ENFERMEDAD"))
                .andExpect(jsonPath("$.observacionPerdida").value("Plaga detectada"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna400CuandoTransicionInvalida() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.SEMBRADO, null, null);
        when(siembraService.actualizarEstado(eq("resp@huertos.gob.ec"), eq(1L), any(ActualizarEstadoSiembraRequest.class)))
                .thenThrow(new ReglaNegocioException("No se puede retroceder una siembra al estado sembrado"));

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("No se puede retroceder una siembra al estado sembrado"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna400CuandoFaltaCausaDePerdida() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.PERDIDO, null, null);
        when(siembraService.actualizarEstado(eq("resp@huertos.gob.ec"), eq(1L), any(ActualizarEstadoSiembraRequest.class)))
                .thenThrow(new ReglaNegocioException("La causa de pérdida es obligatoria cuando el cultivo se marca como perdido"));

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La causa de pérdida es obligatoria cuando el cultivo se marca como perdido"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna404CuandoSiembraNoExiste() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null);
        when(siembraService.actualizarEstado(eq("resp@huertos.gob.ec"), eq(999L), any(ActualizarEstadoSiembraRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("La siembra no existe en el huerto de tu comunidad"));

        mockMvc.perform(patch("/api/comunidad/siembras/999/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("La siembra no existe en el huerto de tu comunidad"));
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna400CuandoObservacionSupera300Caracteres() throws Exception {
        String observacionLarga = "x".repeat(301);
        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoCultivo\":\"PERDIDO\",\"causaPerdida\":\"PLAGA_ENFERMEDAD\",\"observacionPerdida\":\"" + observacionLarga + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "resp@huertos.gob.ec", roles = "RESPONSABLE_COMUNIDAD")
    void actualizarEstado_retorna400CuandoEstadoEsNulo() throws Exception {
        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"causaPerdida\":null,\"observacionPerdida\":null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "tecnico@msp.gob.ec", roles = "TECNICO_MSP")
    void actualizarEstado_retorna403ParaTecnicoMSP() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null);

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void actualizarEstado_retorna403ParaAnonimo() throws Exception {
        var request = new ActualizarEstadoSiembraRequest(EstadoCultivo.COSECHADO, null, null);

        mockMvc.perform(patch("/api/comunidad/siembras/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
