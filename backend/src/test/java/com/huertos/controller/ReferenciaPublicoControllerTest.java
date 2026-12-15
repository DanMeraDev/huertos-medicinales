package com.huertos.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.SecurityConfig;
import com.huertos.dto.ReferenciaBibliograficaResponse;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ReferenciaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReferenciaPublicoController.class)
@Import(SecurityConfig.class)
class ReferenciaPublicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReferenciaService referenciaService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void devuelveLasReferenciasSinToken() throws Exception {
        when(referenciaService.obtenerReferenciasConsolidadas()).thenReturn(List.of(
                new ReferenciaBibliograficaResponse(
                        "Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.", 0, 0, true,
                        "Se usa en: Calendario lunar"),
                new ReferenciaBibliograficaResponse(
                        "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.",
                        20, 0, false, "Se usa en: 20 plantas")));

        mockMvc.perform(get("/api/publico/referencias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].referenciaApa")
                        .value("Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell."))
                .andExpect(jsonPath("$[0].totalPlantas").value(0))
                .andExpect(jsonPath("$[0].totalSaberes").value(0))
                .andExpect(jsonPath("$[0].usadoEnCalendarioLunar").value(true))
                .andExpect(jsonPath("$[0].detalleUso").value("Se usa en: Calendario lunar"))
                .andExpect(jsonPath("$[1].referenciaApa").value(
                        "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP."))
                .andExpect(jsonPath("$[1].totalPlantas").value(20))
                .andExpect(jsonPath("$[1].detalleUso").value("Se usa en: 20 plantas"));
    }

    @Test
    void devuelveLasSugerenciasSinToken() throws Exception {
        when(referenciaService.obtenerSugerenciasFuentes()).thenReturn(List.of(
                "Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.",
                "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP."));

        mockMvc.perform(get("/api/publico/referencias/sugerencias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell."))
                .andExpect(jsonPath("$[1]").value(
                        "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP."));
    }
}
