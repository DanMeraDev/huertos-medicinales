package com.huertos.controller;

import java.util.Optional;
import com.huertos.repository.UsuarioRepository;
import com.huertos.model.Usuario;
import com.huertos.model.Rol;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.huertos.config.JwtService;
import com.huertos.config.SecurityConfig;
import com.huertos.dto.AbonoResponse;
import com.huertos.dto.BajaMaterialResponse;
import com.huertos.dto.HerramientaResponse;
import com.huertos.dto.IngresoAbonoResponse;
import com.huertos.dto.IngresoHerramientaResponse;
import com.huertos.dto.MaterialVegetalResponse;
import com.huertos.dto.ReducirCantidadAbonoRequest;
import com.huertos.dto.ReducirCantidadHerramientaRequest;
import com.huertos.dto.RegistrarBajaMaterialRequest;
import com.huertos.dto.RegistrarIngresoAbonoRequest;
import com.huertos.dto.RegistrarIngresoHerramientaRequest;
import com.huertos.dto.RegistrarMaterialVegetalRequest;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.model.CausaFracaso;
import com.huertos.model.TipoMaterialVegetal;
import com.huertos.model.UnidadAbono;
import com.huertos.model.UnidadMedida;
import com.huertos.service.BodegaService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BodegaController.class)
@Import(SecurityConfig.class)
class BodegaControllerTest {

    private static final String RUTA_INGRESOS_HERRAMIENTA = "/api/bodega/herramientas/ingresos";
    private static final String RUTA_COINCIDENCIAS_HERRAMIENTA = "/api/bodega/herramientas/coincidencias";
    private static final String RUTA_REDUCIR_HERRAMIENTA = "/api/bodega/herramientas/7/reducciones";
    private static final String RUTA_INGRESOS_ABONO = "/api/bodega/abonos/ingresos";
    private static final String RUTA_COINCIDENCIAS_ABONO = "/api/bodega/abonos/coincidencias";
    private static final String RUTA_REDUCIR_ABONO = "/api/bodega/abonos/9/reducciones";
    private static final String INGRESO_HERRAMIENTA_VALIDO = """
            {"categoria": "HERRAMIENTA", "nombre": "Pala", "cantidadIngreso": 1}
            """;
    private static final String REDUCCION_HERRAMIENTA_VALIDA = """
            {"cantidadReducir": 3}
            """;
    private static final String INGRESO_ABONO_VALIDO = """
            {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS", "cantidadIngreso": 10.5}
            """;
    private static final String REDUCCION_ABONO_VALIDA = """
            {"cantidadReducir": 5.25}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private BodegaService bodegaService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    private String tokenResponsable;
    private String tokenMiembro;
    private String tokenTecnico;

    @BeforeEach
    void setUp() {
        tokenResponsable = tokenPara("responsable@correo.com", Rol.RESPONSABLE_COMUNIDAD);
        tokenMiembro = tokenPara("sistemas@correo.com", Rol.TECNICO_SIS);
        tokenTecnico = tokenPara("tecnico@msp.gob.ec", Rol.TECNICO_MSP);
    }

    private String tokenPara(String correo, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setPasswordHash("hash");
        usuario.setRol(rol);
        usuario.setActivo(true);
        when(usuarioRepository.findByCorreo(correo)).thenReturn(Optional.of(usuario));
        return jwtService.generarToken(usuario);
    }

    @Test
    void registrarIngresoMaterialConRolResponsableComunidadDevuelve201() throws Exception {
        MaterialVegetalResponse respuesta = new MaterialVegetalResponse(
                1L,
                10L,
                5L,
                "Menta",
                "Mentha spicata",
                TipoMaterialVegetal.ESQUEJES,
                new BigDecimal("15.50"),
                UnidadMedida.GRAMOS,
                "Lote A",
                LocalDate.of(2026, 11, 11)
        );

        when(bodegaService.obtenerComunidadIdPorCorreo("responsable@correo.com")).thenReturn(10L);
        when(bodegaService.registrarIngresoMaterial(eq(10L), any(RegistrarMaterialVegetalRequest.class)))
                .thenReturn(respuesta);

        String json = """
                {
                    "plantaId": 5,
                    "tipoMaterial": "ESQUEJES",
                    "cantidad": 15.50,
                    "unidadMedida": "GRAMOS",
                    "loteOrigen": "Lote A",
                    "fechaIngreso": "2026-11-11"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.comunidadId").value(10L))
                .andExpect(jsonPath("$.plantaId").value(5L))
                .andExpect(jsonPath("$.nombreComunPlanta").value("Menta"))
                .andExpect(jsonPath("$.cantidadDisponible").value(15.50))
                .andExpect(jsonPath("$.unidadMedida").value("GRAMOS"));
    }

    @Test
    void registrarIngresoMaterialSinAutenticacionDevuelve403() throws Exception {
        String json = """
                {
                    "plantaId": 5,
                    "tipoMaterial": "ESQUEJES",
                    "cantidad": 15.50,
                    "unidadMedida": "GRAMOS",
                    "fechaIngreso": "2026-11-11"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarIngresoMaterialConRolNoAutorizadoDevuelve403() throws Exception {
        String json = """
                {
                    "plantaId": 5,
                    "tipoMaterial": "ESQUEJES",
                    "cantidad": 15.50,
                    "unidadMedida": "GRAMOS",
                    "fechaIngreso": "2026-11-11"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenMiembro)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarIngresoMaterialConCantidadCeroDevuelve400() throws Exception {
        String json = """
                {
                    "plantaId": 5,
                    "tipoMaterial": "ESQUEJES",
                    "cantidad": 0,
                    "unidadMedida": "GRAMOS",
                    "fechaIngreso": "2026-11-11"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cantidad").value("La cantidad debe ser mayor a cero"));
    }

    @Test
    void listarMaterialPorComunidadConRolResponsableComunidadDevuelve200() throws Exception {
        MaterialVegetalResponse item = new MaterialVegetalResponse(
                1L,
                10L,
                5L,
                "Menta",
                "Mentha spicata",
                TipoMaterialVegetal.ESQUEJES,
                new BigDecimal("15.50"),
                UnidadMedida.GRAMOS,
                "Lote A",
                LocalDate.of(2026, 11, 11)
        );

        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(false));
        when(bodegaService.listarMaterialPorComunidad(10L)).thenReturn(List.of(item));

        mockMvc.perform(get("/api/bodega/comunidades/10/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].comunidadId").value(10L))
                .andExpect(jsonPath("$[0].plantaId").value(5L))
                .andExpect(jsonPath("$[0].nombreComunPlanta").value("Menta"))
                .andExpect(jsonPath("$[0].nombreCientificoPlanta").value("Mentha spicata"))
                .andExpect(jsonPath("$[0].tipoMaterial").value("ESQUEJES"))
                .andExpect(jsonPath("$[0].cantidadDisponible").value(15.50))
                .andExpect(jsonPath("$[0].unidadMedida").value("GRAMOS"))
                .andExpect(jsonPath("$[0].loteOrigen").value("Lote A"))
                .andExpect(jsonPath("$[0].fechaIngreso").value("2026-11-11"));
    }

    @Test
    void listarMaterialPorComunidadConRolTecnicoMspDevuelve200() throws Exception {
        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(true));
        when(bodegaService.listarMaterialPorComunidad(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/bodega/comunidades/10/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void listarMaterialPorComunidadSinAutenticacionDevuelve403() throws Exception {
        mockMvc.perform(get("/api/bodega/comunidades/10/material-vegetal"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarMaterialPorComunidadConRolNoAutorizadoDevuelve403() throws Exception {
        mockMvc.perform(get("/api/bodega/comunidades/10/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenMiembro))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarMaterialPorComunidadDeOtraComunidadDevuelve403() throws Exception {
        doThrow(new AccessDeniedException("No tiene permisos para consultar el inventario de otra comunidad"))
                .when(bodegaService).validarAccesoComunidad(eq(99L), anyString(), eq(false));

        mockMvc.perform(get("/api/bodega/comunidades/99/material-vegetal")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tiene permisos para consultar el inventario de otra comunidad"));
    }

    @Test
    void registrarBajaMaterialConRolResponsableComunidadDevuelve201() throws Exception {
        BajaMaterialResponse respuesta = new BajaMaterialResponse(
                1L,
                10L,
                new BigDecimal("5.00"),
                CausaFracaso.PLAGA_ENFERMEDAD,
                "Afectado por plaga",
                LocalDateTime.of(2026, 11, 12, 10, 0)
        );

        when(bodegaService.registrarBajaMaterial(eq(10L), any(RegistrarBajaMaterialRequest.class), anyString()))
                .thenReturn(respuesta);

        String json = """
                {
                    "cantidadBaja": 5.00,
                    "causaFracaso": "PLAGA_ENFERMEDAD",
                    "observacion": "Afectado por plaga"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal/10/bajas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.bodegaMaterialId").value(10L))
                .andExpect(jsonPath("$.cantidadBaja").value(5.00))
                .andExpect(jsonPath("$.causaFracaso").value("PLAGA_ENFERMEDAD"))
                .andExpect(jsonPath("$.observacion").value("Afectado por plaga"))
                .andExpect(jsonPath("$.fechaBaja").value("2026-11-12T10:00:00"));
    }

    @Test
    void registrarBajaMaterialSinAutenticacionDevuelve403() throws Exception {
        String json = """
                {
                    "cantidadBaja": 5.00,
                    "causaFracaso": "PLAGA_ENFERMEDAD",
                    "observacion": "Afectado por plaga"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal/10/bajas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarBajaMaterialConRolNoAutorizadoDevuelve403() throws Exception {
        String json = """
                {
                    "cantidadBaja": 5.00,
                    "causaFracaso": "PLAGA_ENFERMEDAD"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal/10/bajas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenMiembro)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarBajaMaterialConCantidadInvalidaDevuelve400() throws Exception {
        String json = """
                {
                    "cantidadBaja": -1,
                    "causaFracaso": "PLAGA_ENFERMEDAD"
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal/10/bajas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cantidadBaja").value("La cantidad a dar de baja debe ser mayor a cero"));
    }

    @Test
    void registrarBajaMaterialSinCausaFracasoDevuelve400() throws Exception {
        String json = """
                {
                    "cantidadBaja": 5.00
                }
                """;

        mockMvc.perform(post("/api/bodega/material-vegetal/10/bajas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.causaFracaso").value("Debe seleccionar una causa de fracaso válida para el registro de la baja"));
    }

    @Test
    void registrarIngresoHerramientaNuevaDevuelve201() throws Exception {
        when(bodegaService.registrarIngresoHerramienta(eq("responsable@correo.com"), any(RegistrarIngresoHerramientaRequest.class)))
                .thenReturn(new IngresoHerramientaResponse(herramientaResponse("Rastrillo", 3), true));

        mockMvc.perform(post(RUTA_INGRESOS_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_HERRAMIENTA_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nueva").value(true))
                .andExpect(jsonPath("$.herramienta.id").value(7L))
                .andExpect(jsonPath("$.herramienta.comunidadId").value(10L))
                .andExpect(jsonPath("$.herramienta.categoria").value("HERRAMIENTA"))
                .andExpect(jsonPath("$.herramienta.nombre").value("Rastrillo"))
                .andExpect(jsonPath("$.herramienta.cantidad").value(3))
                .andExpect(jsonPath("$.herramienta.actualizadoEn").value("2026-12-01T09:30:00"));
    }

    @Test
    void registrarIngresoHerramientaExistenteDevuelve200() throws Exception {
        when(bodegaService.registrarIngresoHerramienta(eq("responsable@correo.com"), any(RegistrarIngresoHerramientaRequest.class)))
                .thenReturn(new IngresoHerramientaResponse(herramientaResponse("Pala", 16), false));

        mockMvc.perform(post(RUTA_INGRESOS_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_HERRAMIENTA_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nueva").value(false))
                .andExpect(jsonPath("$.herramienta.nombre").value("Pala"))
                .andExpect(jsonPath("$.herramienta.cantidad").value(16));
    }

    @ParameterizedTest
    @MethodSource("ingresosHerramientaInvalidos")
    void registrarIngresoHerramientaInvalidoDevuelve400ConElMensajeDelCampo(
            String json, String campo, String mensaje) throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores." + campo).value(mensaje));
    }

    static Stream<Arguments> ingresosHerramientaInvalidos() {
        return Stream.of(
                Arguments.of("""
                        {"nombre": "Pala", "cantidadIngreso": 1}
                        """, "categoria", "La categoría es obligatoria"),
                Arguments.of("""
                        {"categoria": "HERRAMIENTA", "nombre": "   ", "cantidadIngreso": 1}
                        """, "nombre", "El nombre de la herramienta o implemento es obligatorio"),
                Arguments.of("""
                        {"categoria": "HERRAMIENTA", "nombre": "%s", "cantidadIngreso": 1}
                        """.formatted("a".repeat(101)), "nombre", "El nombre admite hasta 100 caracteres"),
                Arguments.of("""
                        {"categoria": "HERRAMIENTA", "nombre": "Pala"}
                        """, "cantidadIngreso", "La cantidad de ingreso es obligatoria"),
                Arguments.of("""
                        {"categoria": "HERRAMIENTA", "nombre": "Pala", "cantidadIngreso": 0}
                        """, "cantidadIngreso", "La cantidad de ingreso debe estar entre 1 y 9999"),
                Arguments.of("""
                        {"categoria": "HERRAMIENTA", "nombre": "Pala", "cantidadIngreso": 10000}
                        """, "cantidadIngreso", "La cantidad de ingreso debe estar entre 1 y 9999"));
    }

    @Test
    void registrarIngresoHerramientaConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_HERRAMIENTA_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarIngresoHerramientaSinTokenDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_HERRAMIENTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_HERRAMIENTA_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void buscarCoincidenciasHerramientaDevuelve200ConLasDeLaComunidadDelToken() throws Exception {
        when(bodegaService.buscarCoincidenciasHerramienta("responsable@correo.com", CategoriaHerramienta.HERRAMIENTA, "pa"))
                .thenReturn(List.of(herramientaResponse("Pala", 15)));

        mockMvc.perform(get(RUTA_COINCIDENCIAS_HERRAMIENTA)
                        .param("categoria", "HERRAMIENTA")
                        .param("texto", "pa")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7L))
                .andExpect(jsonPath("$[0].nombre").value("Pala"))
                .andExpect(jsonPath("$[0].cantidad").value(15));
    }

    @Test
    void buscarCoincidenciasHerramientaConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(get(RUTA_COINCIDENCIAS_HERRAMIENTA)
                        .param("categoria", "HERRAMIENTA")
                        .param("texto", "pa")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
    }

    @Test
    void buscarCoincidenciasHerramientaSinTokenDevuelve403() throws Exception {
        mockMvc.perform(get(RUTA_COINCIDENCIAS_HERRAMIENTA)
                        .param("categoria", "HERRAMIENTA")
                        .param("texto", "pa"))
                .andExpect(status().isForbidden());
    }

    @Test
    void reducirCantidadHerramientaDevuelve200ConRegistroActualizado() throws Exception {
        when(bodegaService.reducirCantidadHerramienta(
                eq("responsable@correo.com"), eq(7L), eq(new ReducirCantidadHerramientaRequest(3))))
                .thenReturn(herramientaResponse("Pala", 13));

        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_HERRAMIENTA_VALIDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7L))
                .andExpect(jsonPath("$.nombre").value("Pala"))
                .andExpect(jsonPath("$.cantidad").value(13));
    }

    @ParameterizedTest
    @MethodSource("reduccionesHerramientaInvalidas")
    void reducirCantidadHerramientaInvalidaDevuelve400ConElMensajeDelCampo(String json, String mensaje) throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cantidadReducir").value(mensaje));
    }

    static Stream<Arguments> reduccionesHerramientaInvalidas() {
        return Stream.of(
                Arguments.of("{}", "La cantidad a reducir es obligatoria"),
                Arguments.of("""
                        {"cantidadReducir": 0}
                        """, "La cantidad a reducir debe ser al menos 1"),
                Arguments.of("""
                        {"cantidadReducir": -2}
                        """, "La cantidad a reducir debe ser al menos 1"));
    }

    @Test
    void reducirCantidadHerramientaQueSuperaStockDevuelve400ConDetalle() throws Exception {
        when(bodegaService.reducirCantidadHerramienta(
                eq("responsable@correo.com"), eq(7L), eq(new ReducirCantidadHerramientaRequest(20))))
                .thenThrow(new ReglaNegocioException("Solo hay 16 en bodega. No se puede reducir más de esa cantidad"));

        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cantidadReducir": 20}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Solo hay 16 en bodega. No se puede reducir más de esa cantidad"));
    }

    @Test
    void reducirCantidadHerramientaInexistenteDevuelve404ConDetalle() throws Exception {
        when(bodegaService.reducirCantidadHerramienta(
                eq("responsable@correo.com"), eq(7L), eq(new ReducirCantidadHerramientaRequest(3))))
                .thenThrow(new RecursoNoEncontradoException(
                        "La herramienta o implemento no existe en la bodega de tu comunidad"));

        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_HERRAMIENTA_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("La herramienta o implemento no existe en la bodega de tu comunidad"));
    }

    @Test
    void reducirCantidadHerramientaConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_HERRAMIENTA_VALIDA))
                .andExpect(status().isForbidden());
    }

    @Test
    void reducirCantidadHerramientaSinTokenDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_HERRAMIENTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_HERRAMIENTA_VALIDA))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarIngresoAbonoNuevoDevuelve201() throws Exception {
        when(bodegaService.registrarIngresoAbono(
                eq("responsable@correo.com"), any(RegistrarIngresoAbonoRequest.class)))
                .thenReturn(new IngresoAbonoResponse(abonoResponse("Bokashi", new BigDecimal("10.50")), true));

        mockMvc.perform(post(RUTA_INGRESOS_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_ABONO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nueva").value(true))
                .andExpect(jsonPath("$.abono.nombre").value("Bokashi"))
                .andExpect(jsonPath("$.abono.cantidad").value(10.50));
    }

    @Test
    void registrarIngresoAbonoExistenteDevuelve200() throws Exception {
        when(bodegaService.registrarIngresoAbono(
                eq("responsable@correo.com"), any(RegistrarIngresoAbonoRequest.class)))
                .thenReturn(new IngresoAbonoResponse(abonoResponse("Bokashi", new BigDecimal("35.50")), false));

        mockMvc.perform(post(RUTA_INGRESOS_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_ABONO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nueva").value(false))
                .andExpect(jsonPath("$.abono.cantidad").value(35.50));
    }

    @ParameterizedTest
    @MethodSource("ingresosAbonoInvalidos")
    void registrarIngresoAbonoInvalidoDevuelve400ConElMensajeDelCampo(
            String json, String campo, String mensaje) throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores." + campo).value(mensaje));
    }

    static Stream<Arguments> ingresosAbonoInvalidos() {
        return Stream.of(
                Arguments.of("""
                        {"nombre": "Bokashi", "unidad": "KILOGRAMOS", "cantidadIngreso": 5}
                        """, "categoria", "La categoría es obligatoria"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "  ", "unidad": "KILOGRAMOS", "cantidadIngreso": 5}
                        """, "nombre", "El nombre del abono o compost es obligatorio"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "%s", "unidad": "KILOGRAMOS", "cantidadIngreso": 5}
                        """.formatted("a".repeat(101)), "nombre", "El nombre admite hasta 100 caracteres"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "cantidadIngreso": 5}
                        """, "unidad", "La unidad es obligatoria"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS", "descripcion": "%s", "cantidadIngreso": 5}
                        """.formatted("a".repeat(301)), "descripcion", "La descripción admite hasta 300 caracteres"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS"}
                        """, "cantidadIngreso", "La cantidad de ingreso es obligatoria"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS", "cantidadIngreso": 0}
                        """, "cantidadIngreso", "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS", "cantidadIngreso": 10000}
                        """, "cantidadIngreso", "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99"),
                Arguments.of("""
                        {"categoria": "ABONO_ORGANICO", "nombre": "Bokashi", "unidad": "KILOGRAMOS", "cantidadIngreso": 1.234}
                        """, "cantidadIngreso", "La cantidad admite hasta 2 decimales"));
    }

    @Test
    void registrarIngresoAbonoConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_ABONO_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarIngresoAbonoSinTokenDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_INGRESOS_ABONO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INGRESO_ABONO_VALIDO))
                .andExpect(status().isForbidden());
    }

    @Test
    void buscarCoincidenciasAbonoDevuelve200() throws Exception {
        when(bodegaService.buscarCoincidenciasAbono(
                "responsable@correo.com", CategoriaAbono.ABONO_ORGANICO, "bok"))
                .thenReturn(List.of(abonoResponse("Bokashi", new BigDecimal("25.00"))));

        mockMvc.perform(get(RUTA_COINCIDENCIAS_ABONO)
                        .param("categoria", "ABONO_ORGANICO")
                        .param("texto", "bok")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9L))
                .andExpect(jsonPath("$[0].nombre").value("Bokashi"))
                .andExpect(jsonPath("$[0].unidad").value("KILOGRAMOS"));
    }

    @Test
    void buscarCoincidenciasAbonoConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(get(RUTA_COINCIDENCIAS_ABONO)
                        .param("categoria", "ABONO_ORGANICO")
                        .param("texto", "bok")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isForbidden());
    }

    @Test
    void buscarCoincidenciasAbonoSinTokenDevuelve403() throws Exception {
        mockMvc.perform(get(RUTA_COINCIDENCIAS_ABONO)
                        .param("categoria", "ABONO_ORGANICO")
                        .param("texto", "bok"))
                .andExpect(status().isForbidden());
    }

    @Test
    void reducirCantidadAbonoDevuelve200ConRegistroActualizado() throws Exception {
        when(bodegaService.reducirCantidadAbono(
                eq("responsable@correo.com"), eq(9L), eq(new ReducirCantidadAbonoRequest(new BigDecimal("5.25")))))
                .thenReturn(abonoResponse("Bokashi", new BigDecimal("30.25")));

        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_ABONO_VALIDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9L))
                .andExpect(jsonPath("$.nombre").value("Bokashi"))
                .andExpect(jsonPath("$.cantidad").value(30.25));
    }

    @ParameterizedTest
    @MethodSource("reduccionesAbonoInvalidas")
    void reducirCantidadAbonoInvalidaDevuelve400ConElMensajeDelCampo(String json, String mensaje) throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.cantidadReducir").value(mensaje));
    }

    static Stream<Arguments> reduccionesAbonoInvalidas() {
        return Stream.of(
                Arguments.of("{}", "La cantidad a reducir es obligatoria"),
                Arguments.of("""
                        {"cantidadReducir": 0}
                        """, "La cantidad a reducir debe ser mayor a 0"),
                Arguments.of("""
                        {"cantidadReducir": 1.234}
                        """, "La cantidad admite hasta 2 decimales"));
    }

    @Test
    void reducirCantidadAbonoQueSuperaStockDevuelve400ConDetalle() throws Exception {
        when(bodegaService.reducirCantidadAbono(
                eq("responsable@correo.com"), eq(9L), eq(new ReducirCantidadAbonoRequest(new BigDecimal("40")))))
                .thenThrow(new ReglaNegocioException("Solo hay 35.5 kg en bodega. No se puede reducir más de esa cantidad"));

        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cantidadReducir": 40}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Solo hay 35.5 kg en bodega. No se puede reducir más de esa cantidad"));
    }

    @Test
    void reducirCantidadAbonoInexistenteDevuelve404ConDetalle() throws Exception {
        when(bodegaService.reducirCantidadAbono(
                eq("responsable@correo.com"), eq(9L), eq(new ReducirCantidadAbonoRequest(new BigDecimal("5.25")))))
                .thenThrow(new RecursoNoEncontradoException(
                        "El abono o compost no existe en la bodega de tu comunidad"));

        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_ABONO_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("El abono o compost no existe en la bodega de tu comunidad"));
    }

    @Test
    void reducirCantidadAbonoConRolTecnicoMspDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_ABONO_VALIDA))
                .andExpect(status().isForbidden());
    }

    @Test
    void reducirCantidadAbonoSinTokenDevuelve403() throws Exception {
        mockMvc.perform(post(RUTA_REDUCIR_ABONO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REDUCCION_ABONO_VALIDA))
                .andExpect(status().isForbidden());
    }

    private AbonoResponse abonoResponse(String nombre, BigDecimal cantidad) {
        return new AbonoResponse(9L, 10L, CategoriaAbono.ABONO_ORGANICO, nombre, UnidadAbono.KILOGRAMOS,
                "Fermentado", cantidad, LocalDateTime.of(2026, 12, 3, 19, 0));
    }

    @Test
    void listarHerramientasPorComunidadConRolResponsableDeSuComunidadDevuelve200() throws Exception {
        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(false));
        when(bodegaService.listarHerramientasPorComunidad(10L)).thenReturn(List.of(herramientaResponse("Pala", 15)));

        mockMvc.perform(get("/api/bodega/comunidades/10/herramientas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7L))
                .andExpect(jsonPath("$[0].comunidadId").value(10L))
                .andExpect(jsonPath("$[0].categoria").value("HERRAMIENTA"))
                .andExpect(jsonPath("$[0].nombre").value("Pala"))
                .andExpect(jsonPath("$[0].cantidad").value(15))
                .andExpect(jsonPath("$[0].actualizadoEn").value("2026-12-01T09:30:00"));
    }

    @Test
    void listarHerramientasPorComunidadConRolTecnicoMspDevuelve200() throws Exception {
        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(true));
        when(bodegaService.listarHerramientasPorComunidad(10L)).thenReturn(List.of(herramientaResponse("Pala", 0)));

        mockMvc.perform(get("/api/bodega/comunidades/10/herramientas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Pala"))
                .andExpect(jsonPath("$[0].cantidad").value(0));
    }

    @Test
    void listarHerramientasPorComunidadDeOtraComunidadDevuelve403() throws Exception {
        doThrow(new AccessDeniedException("No tiene permisos para consultar el inventario de otra comunidad"))
                .when(bodegaService).validarAccesoComunidad(eq(99L), anyString(), eq(false));

        mockMvc.perform(get("/api/bodega/comunidades/99/herramientas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tiene permisos para consultar el inventario de otra comunidad"));
    }

    @Test
    void listarHerramientasPorComunidadSinTokenDevuelve403() throws Exception {
        mockMvc.perform(get("/api/bodega/comunidades/10/herramientas"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarAbonosPorComunidadConRolResponsableDeSuComunidadDevuelve200() throws Exception {
        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(false));
        when(bodegaService.listarAbonosPorComunidad(10L))
                .thenReturn(List.of(abonoResponse("Bokashi", new BigDecimal("35.50"))));

        mockMvc.perform(get("/api/bodega/comunidades/10/abonos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9L))
                .andExpect(jsonPath("$[0].comunidadId").value(10L))
                .andExpect(jsonPath("$[0].categoria").value("ABONO_ORGANICO"))
                .andExpect(jsonPath("$[0].nombre").value("Bokashi"))
                .andExpect(jsonPath("$[0].unidad").value("KILOGRAMOS"))
                .andExpect(jsonPath("$[0].descripcion").value("Fermentado"))
                .andExpect(jsonPath("$[0].cantidad").value(35.50))
                .andExpect(jsonPath("$[0].actualizadoEn").value("2026-12-03T19:00:00"));
    }

    @Test
    void listarAbonosPorComunidadConRolTecnicoMspDevuelve200() throws Exception {
        doNothing().when(bodegaService).validarAccesoComunidad(eq(10L), anyString(), eq(true));
        when(bodegaService.listarAbonosPorComunidad(10L))
                .thenReturn(List.of(abonoResponse("Bokashi", BigDecimal.ZERO)));

        mockMvc.perform(get("/api/bodega/comunidades/10/abonos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenTecnico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Bokashi"))
                .andExpect(jsonPath("$[0].cantidad").value(0));
    }

    @Test
    void listarAbonosPorComunidadDeOtraComunidadDevuelve403() throws Exception {
        doThrow(new AccessDeniedException("No tiene permisos para consultar el inventario de otra comunidad"))
                .when(bodegaService).validarAccesoComunidad(eq(99L), anyString(), eq(false));

        mockMvc.perform(get("/api/bodega/comunidades/99/abonos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenResponsable))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tiene permisos para consultar el inventario de otra comunidad"));
    }

    @Test
    void listarAbonosPorComunidadSinTokenDevuelve403() throws Exception {
        mockMvc.perform(get("/api/bodega/comunidades/10/abonos"))
                .andExpect(status().isForbidden());
    }

    private HerramientaResponse herramientaResponse(String nombre, int cantidad) {
        return new HerramientaResponse(7L, 10L, CategoriaHerramienta.HERRAMIENTA, nombre, cantidad,
                LocalDateTime.of(2026, 12, 1, 9, 30));
    }
}
