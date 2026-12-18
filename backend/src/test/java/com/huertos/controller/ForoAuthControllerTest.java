package com.huertos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.SecurityConfig;
import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.model.Rol;
import com.huertos.repository.UsuarioRepository;
import com.huertos.service.ForoRegistroService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ForoAuthController.class)
@Import(SecurityConfig.class)
class ForoAuthControllerTest {

    private static final String REGISTRO = "/api/publico/foro/registro";
    private static final String CUERPO_VALIDO = """
            {"nombreCompleto":"María Ciudadana","correo":"ciudadana@correo.com",
             "fechaNacimiento":"1995-03-20","password":"PasswordSegura2026",
             "confirmarPassword":"PasswordSegura2026","aceptaTerminos":true,
             "consentimientoDatos":true,"aceptaReglasForo":true}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ForoRegistroService foroRegistroService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void registraUnUsuarioDelForoYRecibe201SinDatosNulosDeIdentidad() throws Exception {
        when(foroRegistroService.registrar(any(RegistrarUsuarioForoRequest.class)))
                .thenReturn(new UsuarioDetalleResponse(7L, "María Ciudadana", null, LocalDate.of(1995, 3, 20),
                        null, "ciudadana@correo.com", null, Rol.USUARIO_FORO, true, false,
                        LocalDateTime.of(2026, 11, 11, 15, 0)));

        mockMvc.perform(post(REGISTRO).contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.rol").value("USUARIO_FORO"))
                .andExpect(jsonPath("$.requiereCambioClave").value(false))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void rechazaElRegistroSinAceptarLosDocumentosLegalesCon400() throws Exception {
        mockMvc.perform(post(REGISTRO).contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO.replace("true", "false")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.aceptaTerminos").value("Debe aceptar los Términos y Condiciones"))
                .andExpect(jsonPath("$.errores.consentimientoDatos")
                        .value("Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP"))
                .andExpect(jsonPath("$.errores.aceptaReglasForo")
                        .value("Debe aceptar las Reglas de participación del Foro"));
        verifyNoInteractions(foroRegistroService);
    }

    @Test
    void rechazaLosDatosIncompletosCon400() throws Exception {
        mockMvc.perform(post(REGISTRO).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombreCompleto").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.fechaNacimiento").exists())
                .andExpect(jsonPath("$.errores.confirmarPassword").exists());
        verifyNoInteractions(foroRegistroService);
    }

    @Test
    void rechazaUnaContrasenaDebilCon400() throws Exception {
        mockMvc.perform(post(REGISTRO).contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO.replace("PasswordSegura2026", "passwordsegura")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.password").value(
                        "La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, "
                                + "una minúscula y un número"));
        verifyNoInteractions(foroRegistroService);
    }
}
