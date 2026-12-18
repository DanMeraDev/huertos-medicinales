package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import com.huertos.exception.ConflictoException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.BodegaMapper;
import com.huertos.model.BajaMaterialVegetal;
import com.huertos.model.BodegaAbono;
import com.huertos.model.BodegaHerramienta;
import com.huertos.model.BodegaMaterialVegetal;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.model.CausaFracaso;
import com.huertos.model.Comunidad;
import com.huertos.model.Planta;
import com.huertos.model.TipoMaterialVegetal;
import com.huertos.model.UnidadAbono;
import com.huertos.model.UnidadMedida;
import com.huertos.repository.BajaMaterialVegetalRepository;
import com.huertos.repository.BodegaAbonoRepository;
import com.huertos.repository.BodegaHerramientaRepository;
import com.huertos.repository.BodegaMaterialVegetalRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.PlantaRepository;
import com.huertos.service.impl.BodegaServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class BodegaServiceImplTest {

    private static final String CORREO_RESPONSABLE = "responsable@correo.com";

    @Mock
    private BodegaMaterialVegetalRepository bodegaRepository;

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private PlantaRepository plantaRepository;

    @Mock
    private BajaMaterialVegetalRepository bajaMaterialVegetalRepository;

    @Mock
    private BodegaHerramientaRepository bodegaHerramientaRepository;

    @Mock
    private BodegaAbonoRepository bodegaAbonoRepository;

    @Mock
    private BodegaMapper bodegaMapper;

    @InjectMocks
    private BodegaServiceImpl bodegaService;

    private Comunidad comunidad;
    private Planta planta;
    private RegistrarMaterialVegetalRequest request;

    @BeforeEach
    void setUp() {
        comunidad = new Comunidad();
        comunidad.setId(1L);
        comunidad.setNombre("Comunidad San Pedro");

        planta = new Planta();
        planta.setId(10L);
        planta.setNombreComun("Manzanilla");
        planta.setNombreCientifico("Matricaria chamomilla");
        planta.setActiva(true);

        request = new RegistrarMaterialVegetalRequest(
                10L,
                TipoMaterialVegetal.SEMILLAS,
                new BigDecimal("50.00"),
                UnidadMedida.GRAMOS,
                "Donación vivero local",
                LocalDate.now()
        );
    }

    @Test
    void registrarIngresoMaterialExitoso() {
        BodegaMaterialVegetal entidadGuardada = new BodegaMaterialVegetal();
        entidadGuardada.setId(100L);
        entidadGuardada.setComunidad(comunidad);
        entidadGuardada.setPlanta(planta);
        entidadGuardada.setTipoMaterial(request.tipoMaterial());
        entidadGuardada.setCantidadDisponible(request.cantidad());
        entidadGuardada.setUnidadMedida(request.unidadMedida());
        entidadGuardada.setLoteOrigen(request.loteOrigen());
        entidadGuardada.setFechaIngreso(request.fechaIngreso());

        MaterialVegetalResponse respuestaEsperada = new MaterialVegetalResponse(
                100L,
                1L,
                10L,
                "Manzanilla",
                "Matricaria chamomilla",
                TipoMaterialVegetal.SEMILLAS,
                new BigDecimal("50.00"),
                UnidadMedida.GRAMOS,
                "Donación vivero local",
                request.fechaIngreso()
        );

        when(comunidadRepository.findById(1L)).thenReturn(Optional.of(comunidad));
        when(plantaRepository.findByIdAndActivaTrue(10L)).thenReturn(Optional.of(planta));
        when(bodegaRepository.save(any(BodegaMaterialVegetal.class))).thenReturn(entidadGuardada);
        when(bodegaMapper.toMaterialVegetalResponse(entidadGuardada)).thenReturn(respuestaEsperada);

        MaterialVegetalResponse resultado = bodegaService.registrarIngresoMaterial(1L, request);

        assertThat(resultado).isNotNull();
        assertThat(resultado.id()).isEqualTo(100L);
        assertThat(resultado.comunidadId()).isEqualTo(1L);
        assertThat(resultado.plantaId()).isEqualTo(10L);
        assertThat(resultado.nombreComunPlanta()).isEqualTo("Manzanilla");
        assertThat(resultado.cantidadDisponible()).isEqualTo(new BigDecimal("50.00"));
        assertThat(resultado.unidadMedida()).isEqualTo(UnidadMedida.GRAMOS);

        verify(bodegaRepository).save(any(BodegaMaterialVegetal.class));
    }

    @Test
    void registrarIngresoMaterialLanzaExcepcionCuandoPlantaNoExiste() {
        when(comunidadRepository.findById(1L)).thenReturn(Optional.of(comunidad));
        when(plantaRepository.findByIdAndActivaTrue(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.registrarIngresoMaterial(1L, request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La planta seleccionada no existe en el catálogo");
    }

    @Test
    void registrarIngresoMaterialLanzaExcepcionCuandoComunidadNoExiste() {
        when(comunidadRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.registrarIngresoMaterial(99L, request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La comunidad indicada no existe");
    }

    @Test
    void obtenerComunidadIdPorCorreoExitoso() {
        when(comunidadRepository.findByResponsableCorreo("responsable@correo.com")).thenReturn(Optional.of(comunidad));

        Long comunidadId = bodegaService.obtenerComunidadIdPorCorreo("responsable@correo.com");

        assertThat(comunidadId).isEqualTo(1L);
    }

    @Test
    void obtenerComunidadIdPorCorreoLanzaExcepcionSiNoExiste() {
        when(comunidadRepository.findByResponsableCorreo("ajeno@correo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.obtenerComunidadIdPorCorreo("ajeno@correo.com"))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe una comunidad asociada al usuario");
    }

    @Test
    void listarMaterialPorComunidadRetornaListaMapeada() {
        BodegaMaterialVegetal entidad = new BodegaMaterialVegetal();
        entidad.setId(1L);
        entidad.setComunidad(comunidad);
        entidad.setPlanta(planta);
        entidad.setTipoMaterial(TipoMaterialVegetal.SEMILLAS);
        entidad.setCantidadDisponible(new BigDecimal("10.00"));
        entidad.setUnidadMedida(UnidadMedida.GRAMOS);

        MaterialVegetalResponse respuesta = new MaterialVegetalResponse(
                1L,
                1L,
                10L,
                "Manzanilla",
                "Matricaria chamomilla",
                TipoMaterialVegetal.SEMILLAS,
                new BigDecimal("10.00"),
                UnidadMedida.GRAMOS,
                "Lote-1",
                LocalDate.of(2026, 11, 10)
        );

        when(bodegaRepository.findByComunidadIdAndActivoTrueOrderByPlantaNombreComunAsc(1L))
                .thenReturn(List.of(entidad));
        when(bodegaMapper.toListMaterialVegetalResponse(List.of(entidad)))
                .thenReturn(List.of(respuesta));

        List<MaterialVegetalResponse> resultado = bodegaService.listarMaterialPorComunidad(1L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.getFirst().nombreComunPlanta()).isEqualTo("Manzanilla");
        verify(bodegaRepository).findByComunidadIdAndActivoTrueOrderByPlantaNombreComunAsc(1L);
    }

    @Test
    void listarMaterialPorComunidadRetornaListaVaciaCuandoNoHayRegistros() {
        when(bodegaRepository.findByComunidadIdAndActivoTrueOrderByPlantaNombreComunAsc(1L))
                .thenReturn(List.of());
        when(bodegaMapper.toListMaterialVegetalResponse(List.of()))
                .thenReturn(List.of());

        List<MaterialVegetalResponse> resultado = bodegaService.listarMaterialPorComunidad(1L);

        assertThat(resultado).isEmpty();
    }

    @Test
    void validarAccesoComunidadPermiteAccesoATecnicoMsp() {
        assertThatCode(() -> bodegaService.validarAccesoComunidad(99L, "tecnico@msp.gob.ec", true))
                .doesNotThrowAnyException();
    }

    @Test
    void validarAccesoComunidadPermiteAccesoAResponsableDeSuComunidad() {
        when(comunidadRepository.findByResponsableCorreo("responsable@correo.com")).thenReturn(Optional.of(comunidad));

        assertThatCode(() -> bodegaService.validarAccesoComunidad(1L, "responsable@correo.com", false))
                .doesNotThrowAnyException();
    }

    @Test
    void validarAccesoComunidadLanzaExcepcionParaResponsableDeOtraComunidad() {
        when(comunidadRepository.findByResponsableCorreo("responsable@correo.com")).thenReturn(Optional.of(comunidad));

        assertThatThrownBy(() -> bodegaService.validarAccesoComunidad(2L, "responsable@correo.com", false))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("No tiene permisos para consultar el inventario de otra comunidad");
    }

    @Test
    void registrarBajaMaterialExitoso() {
        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setId(10L);
        material.setComunidad(comunidad);
        material.setPlanta(planta);
        material.setTipoMaterial(TipoMaterialVegetal.SEMILLAS);
        material.setCantidadDisponible(new BigDecimal("50.00"));
        material.setUnidadMedida(UnidadMedida.GRAMOS);

        RegistrarBajaMaterialRequest bajaRequest = new RegistrarBajaMaterialRequest(
                new BigDecimal("15.00"),
                CausaFracaso.PLAGA_ENFERMEDAD,
                "Lote con plaga de pulgones"
        );

        BajaMaterialVegetal bajaGuardada = new BajaMaterialVegetal();
        bajaGuardada.setId(100L);
        bajaGuardada.setBodegaMaterial(material);
        bajaGuardada.setCantidadBaja(new BigDecimal("15.00"));
        bajaGuardada.setCausa(CausaFracaso.PLAGA_ENFERMEDAD);
        bajaGuardada.setObservacion("Lote con plaga de pulgones");
        bajaGuardada.setFechaBaja(LocalDateTime.now());

        BajaMaterialResponse respuestaEsperada = new BajaMaterialResponse(
                100L,
                10L,
                new BigDecimal("15.00"),
                CausaFracaso.PLAGA_ENFERMEDAD,
                "Lote con plaga de pulgones",
                bajaGuardada.getFechaBaja()
        );

        when(bodegaRepository.findById(10L)).thenReturn(Optional.of(material));
        when(bodegaRepository.save(material)).thenReturn(material);
        when(bajaMaterialVegetalRepository.save(any(BajaMaterialVegetal.class))).thenReturn(bajaGuardada);
        when(bodegaMapper.toBajaMaterialResponse(bajaGuardada)).thenReturn(respuestaEsperada);

        String correo = "responsable@correo.com";
        when(comunidadRepository.findByResponsableCorreo("responsable@correo.com")).thenReturn(Optional.of(comunidad));

        BajaMaterialResponse resultado = bodegaService.registrarBajaMaterial(10L, bajaRequest, correo);

        assertThat(resultado).isNotNull();
        assertThat(resultado.id()).isEqualTo(100L);
        assertThat(resultado.bodegaMaterialId()).isEqualTo(10L);
        assertThat(resultado.cantidadBaja()).isEqualTo(new BigDecimal("15.00"));
        assertThat(resultado.causaFracaso()).isEqualTo(CausaFracaso.PLAGA_ENFERMEDAD);
        assertThat(resultado.observacion()).isEqualTo("Lote con plaga de pulgones");
        assertThat(material.getCantidadDisponible()).isEqualByComparingTo("35.00");

        verify(bodegaRepository).save(material);
        verify(bajaMaterialVegetalRepository).save(any(BajaMaterialVegetal.class));
    }

    @Test
    void registrarBajaMaterialLanzaExcepcionCuandoNoExisteMaterial() {
        RegistrarBajaMaterialRequest bajaRequest = new RegistrarBajaMaterialRequest(
                new BigDecimal("10.00"),
                CausaFracaso.CADUCIDAD_PUDRICION,
                null
        );

        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        String correo = "responsable@correo.com";
        assertThatThrownBy(() -> bodegaService.registrarBajaMaterial(99L, bajaRequest, correo))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El material vegetal indicado no existe en bodega");
    }

    @Test
    void registrarBajaMaterialLanzaExcepcionCuandoSuperaStockDisponible() {
        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setId(10L);
        material.setComunidad(comunidad);
        material.setPlanta(planta);
        material.setCantidadDisponible(new BigDecimal("10.00"));

        RegistrarBajaMaterialRequest bajaRequest = new RegistrarBajaMaterialRequest(
                new BigDecimal("15.00"),
                CausaFracaso.SEQUIA_FALTA_RIEGO,
                null
        );

        when(bodegaRepository.findById(10L)).thenReturn(Optional.of(material));

        String correo = "responsable@correo.com";
        when(comunidadRepository.findByResponsableCorreo("responsable@correo.com")).thenReturn(Optional.of(comunidad));

        assertThatThrownBy(() -> bodegaService.registrarBajaMaterial(10L, bajaRequest, correo))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("La cantidad a dar de baja supera el stock disponible en bodega");
    }

    @Test
    void registrarBajaMaterialValidaComunidadDeResponsable() {
        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setId(10L);
        material.setComunidad(comunidad);
        material.setPlanta(planta);
        material.setCantidadDisponible(new BigDecimal("50.00"));

        RegistrarBajaMaterialRequest bajaRequest = new RegistrarBajaMaterialRequest(
                new BigDecimal("5.00"),
                CausaFracaso.DANIO_EXTERNO,
                null
        );

        String correo = "ajeno@correo.com";
        when(comunidadRepository.findByResponsableCorreo("ajeno@correo.com")).thenReturn(Optional.empty());

        when(bodegaRepository.findById(10L)).thenReturn(Optional.of(material));

        assertThatThrownBy(() -> bodegaService.registrarBajaMaterial(10L, bajaRequest, correo))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe una comunidad asociada al usuario");
    }

    @Test
    void descontarStockPorSiembraExitoso() {
        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setId(5L);
        material.setCantidadDisponible(new BigDecimal("20.00"));
        material.setActivo(true);

        when(bodegaRepository.findByIdAndActivoTrue(5L)).thenReturn(Optional.of(material));
        when(bodegaRepository.save(material)).thenReturn(material);

        bodegaService.descontarStockPorSiembra(5L, new BigDecimal("7.50"));

        assertThat(material.getCantidadDisponible()).isEqualByComparingTo("12.50");
        verify(bodegaRepository).findByIdAndActivoTrue(5L);
        verify(bodegaRepository).save(material);
    }

    @Test
    void descontarStockPorSiembraLanzaExcepcionCuandoStockInsuficiente() {
        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setId(5L);
        material.setCantidadDisponible(new BigDecimal("10.00"));
        material.setActivo(true);

        when(bodegaRepository.findByIdAndActivoTrue(5L)).thenReturn(Optional.of(material));

        assertThatThrownBy(() -> bodegaService.descontarStockPorSiembra(5L, new BigDecimal("15.00")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Stock insuficiente en bodega para realizar la siembra. Disponible: 10.00, Solicitado: 15.00");
    }

    @Test
    void descontarStockPorSiembraLanzaExcepcionCuandoMaterialNoExisteOInactivo() {
        when(bodegaRepository.findByIdAndActivoTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.descontarStockPorSiembra(99L, new BigDecimal("5.00")))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El material vegetal especificado no existe en la bodega de la comunidad");
    }

    @Test
    void registrarIngresoHerramientaSumaAlRegistroExistenteYDevuelveLaFechaDeActualizacionNueva() {
        LocalDateTime fechaAnterior = LocalDateTime.of(2026, 11, 20, 8, 0);
        LocalDateTime fechaDelFlush = LocalDateTime.of(2026, 12, 3, 9, 30);
        BodegaHerramienta pala = herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala", 15);
        pala.setActualizadoEn(fechaAnterior);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(1L, CategoriaHerramienta.HERRAMIENTA, "Pala"))
                .thenReturn(Optional.of(pala));
        doAnswer(invocacion -> {
            pala.setActualizadoEn(fechaDelFlush);
            return null;
        }).when(bodegaHerramientaRepository).flush();
        mapearHerramientas();

        IngresoHerramientaResponse resultado = bodegaService.registrarIngresoHerramienta(CORREO_RESPONSABLE,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, "Pala", 1));

        assertThat(resultado.nueva()).isFalse();
        assertThat(resultado.herramienta().id()).isEqualTo(7L);
        assertThat(resultado.herramienta().cantidad()).isEqualTo(16);
        assertThat(resultado.herramienta().actualizadoEn()).isEqualTo(fechaDelFlush);
        assertThat(pala.getCantidad()).isEqualTo(16);
        verify(bodegaHerramientaRepository, never()).saveAndFlush(any(BodegaHerramienta.class));
    }

    @Test
    void registrarIngresoHerramientaCreaUnRegistroNuevoEnLaComunidadDelResponsable() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(1L, CategoriaHerramienta.HERRAMIENTA, "Rastrillo"))
                .thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaHerramientaRepository.saveAndFlush(any(BodegaHerramienta.class))).thenAnswer(invocacion -> {
            BodegaHerramienta nueva = invocacion.getArgument(0);
            nueva.setId(8L);
            return nueva;
        });
        mapearHerramientas();

        IngresoHerramientaResponse resultado = bodegaService.registrarIngresoHerramienta(CORREO_RESPONSABLE,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, "Rastrillo", 3));

        assertThat(resultado.nueva()).isTrue();
        assertThat(resultado.herramienta().id()).isEqualTo(8L);
        assertThat(resultado.herramienta().comunidadId()).isEqualTo(1L);
        assertThat(resultado.herramienta().categoria()).isEqualTo(CategoriaHerramienta.HERRAMIENTA);
        assertThat(resultado.herramienta().nombre()).isEqualTo("Rastrillo");
        assertThat(resultado.herramienta().cantidad()).isEqualTo(3);
    }

    @Test
    void registrarIngresoHerramientaNormalizaLosEspaciosDelNombreAntesDeBuscar() {
        BodegaHerramienta pala = herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala de punta", 15);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaHerramienta.HERRAMIENTA, "Pala de punta"))
                .thenReturn(Optional.of(pala));
        mapearHerramientas();

        IngresoHerramientaResponse resultado = bodegaService.registrarIngresoHerramienta(CORREO_RESPONSABLE,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, "  Pala   de  punta ", 2));

        assertThat(resultado.nueva()).isFalse();
        assertThat(resultado.herramienta().cantidad()).isEqualTo(17);
    }

    @Test
    void registrarIngresoHerramientaGuardaElNombreNuevoSinEspaciosSobrantes() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaHerramienta.IMPLEMENTO, "Malla de sombra"))
                .thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaHerramientaRepository.saveAndFlush(any(BodegaHerramienta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        mapearHerramientas();

        IngresoHerramientaResponse resultado = bodegaService.registrarIngresoHerramienta(CORREO_RESPONSABLE,
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.IMPLEMENTO, " Malla  de   sombra  ", 4));

        assertThat(resultado.nueva()).isTrue();
        assertThat(resultado.herramienta().nombre()).isEqualTo("Malla de sombra");
    }

    @Test
    void registrarIngresoHerramientaConvierteElChoqueConLaRestriccionUnicaEnConflicto() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(1L, CategoriaHerramienta.HERRAMIENTA, "Rastrillo"))
                .thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaHerramientaRepository.saveAndFlush(any(BodegaHerramienta.class)))
                .thenThrow(new DataIntegrityViolationException("uk_bodega_herramientas_comunidad_categoria_nombre"));

        RegistrarIngresoHerramientaRequest ingreso =
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, "Rastrillo", 3);

        assertThatThrownBy(() -> bodegaService.registrarIngresoHerramienta(CORREO_RESPONSABLE, ingreso))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Esta herramienta se acaba de registrar. Vuelve a buscarla para sumar el ingreso");
    }

    @Test
    void registrarIngresoHerramientaSinComunidadLanzaRecursoNoEncontrado() {
        when(comunidadRepository.findByResponsableCorreo("ajeno@correo.com")).thenReturn(Optional.empty());

        RegistrarIngresoHerramientaRequest ingreso =
                new RegistrarIngresoHerramientaRequest(CategoriaHerramienta.HERRAMIENTA, "Pala", 1);

        assertThatThrownBy(() -> bodegaService.registrarIngresoHerramienta("ajeno@correo.com", ingreso))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe una comunidad asociada al usuario");
        verifyNoInteractions(bodegaHerramientaRepository);
    }

    @Test
    void buscarCoincidenciasHerramientaDevuelveListaVaciaConMenosDeDosCaracteres() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));

        List<HerramientaResponse> resultado =
                bodegaService.buscarCoincidenciasHerramienta(CORREO_RESPONSABLE, CategoriaHerramienta.HERRAMIENTA, " p ");

        assertThat(resultado).isEmpty();
        verifyNoInteractions(bodegaHerramientaRepository);
    }

    @Test
    void buscarCoincidenciasHerramientaFiltraPorLaComunidadDelResponsableYLaCategoria() {
        BodegaHerramienta tornillo = herramienta(9L, CategoriaHerramienta.IMPLEMENTO, "Tornillo", 40);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(
                1L, CategoriaHerramienta.IMPLEMENTO, "illo"))
                .thenReturn(List.of(tornillo));
        mapearHerramientas();

        List<HerramientaResponse> resultado =
                bodegaService.buscarCoincidenciasHerramienta(CORREO_RESPONSABLE, CategoriaHerramienta.IMPLEMENTO, " illo ");

        assertThat(resultado).extracting(HerramientaResponse::nombre).containsExactly("Tornillo");
        assertThat(resultado.getFirst().comunidadId()).isEqualTo(1L);
        assertThat(resultado.getFirst().cantidad()).isEqualTo(40);
    }

    @Test
    void buscarCoincidenciasHerramientaSinComunidadLanzaRecursoNoEncontrado() {
        when(comunidadRepository.findByResponsableCorreo("ajeno@correo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.buscarCoincidenciasHerramienta(
                "ajeno@correo.com", CategoriaHerramienta.HERRAMIENTA, "pa"))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("No existe una comunidad asociada al usuario");
    }

    @Test
    void reducirCantidadHerramientaRestaYGuardaSinEliminar() {
        BodegaHerramienta pala = herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala", 16);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByIdAndComunidadId(7L, 1L)).thenReturn(Optional.of(pala));
        mapearHerramientas();

        HerramientaResponse resultado = bodegaService.reducirCantidadHerramienta(
                CORREO_RESPONSABLE, 7L, new ReducirCantidadHerramientaRequest(3));

        assertThat(pala.getCantidad()).isEqualTo(13);
        assertThat(resultado.cantidad()).isEqualTo(13);
        verify(bodegaHerramientaRepository).flush();
        verify(bodegaHerramientaRepository, never()).delete(any());
        verify(bodegaHerramientaRepository, never()).deleteById(any());
    }

    @Test
    void reducirCantidadHerramientaDejaEnCeroSinEliminar() {
        BodegaHerramienta pala = herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala", 5);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByIdAndComunidadId(7L, 1L)).thenReturn(Optional.of(pala));
        mapearHerramientas();

        HerramientaResponse resultado = bodegaService.reducirCantidadHerramienta(
                CORREO_RESPONSABLE, 7L, new ReducirCantidadHerramientaRequest(5));

        assertThat(pala.getCantidad()).isZero();
        assertThat(resultado.cantidad()).isZero();
        verify(bodegaHerramientaRepository).flush();
        verify(bodegaHerramientaRepository, never()).delete(any());
    }

    @Test
    void reducirCantidadHerramientaLanzaExcepcionCuandoSuperaCantidadActual() {
        BodegaHerramienta pala = herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala", 16);
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByIdAndComunidadId(7L, 1L)).thenReturn(Optional.of(pala));

        assertThatThrownBy(() -> bodegaService.reducirCantidadHerramienta(
                CORREO_RESPONSABLE, 7L, new ReducirCantidadHerramientaRequest(20)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Solo hay 16 en bodega. No se puede reducir más de esa cantidad");
        assertThat(pala.getCantidad()).isEqualTo(16);
    }

    @Test
    void reducirCantidadHerramientaLanzaExcepcionCuandoNoExisteOEsDeOtraComunidad() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaHerramientaRepository.findByIdAndComunidadId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.reducirCantidadHerramienta(
                CORREO_RESPONSABLE, 99L, new ReducirCantidadHerramientaRequest(1)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("La herramienta o implemento no existe en la bodega de tu comunidad");
    }

    @Test
    void registrarIngresoAbonoSumaEnLaUnidadDelRegistroEIgnoraUnidadYDescripcionEnviadas() {
        BodegaAbono existente = abono(5L, CategoriaAbono.ABONO_ORGANICO, "Bokashi",
                UnidadAbono.KILOGRAMOS, "Fermentado", new BigDecimal("25.00"));
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaAbono.ABONO_ORGANICO, "Bokashi")).thenReturn(Optional.of(existente));
        mapearAbonos();

        IngresoAbonoResponse resultado = bodegaService.registrarIngresoAbono(CORREO_RESPONSABLE,
                new RegistrarIngresoAbonoRequest(CategoriaAbono.ABONO_ORGANICO, "  Bokashi ",
                        UnidadAbono.LITROS, "Otra descripción", new BigDecimal("10.50")));

        assertThat(resultado.nueva()).isFalse();
        assertThat(resultado.abono().cantidad()).isEqualByComparingTo("35.50");
        assertThat(resultado.abono().unidad()).isEqualTo(UnidadAbono.KILOGRAMOS);
        assertThat(resultado.abono().descripcion()).isEqualTo("Fermentado");
        verify(bodegaAbonoRepository).flush();
    }

    @Test
    void registrarIngresoAbonoCreaNuevoConUnidadYDescripcionYNormalizaNombre() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaAbono.ABONO_ORGANICO, "Biol de alfalfa")).thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaAbonoRepository.saveAndFlush(any(BodegaAbono.class))).thenAnswer(inv -> {
            BodegaAbono guardado = inv.getArgument(0);
            guardado.setId(8L);
            return guardado;
        });
        mapearAbonos();

        IngresoAbonoResponse resultado = bodegaService.registrarIngresoAbono(CORREO_RESPONSABLE,
                new RegistrarIngresoAbonoRequest(CategoriaAbono.ABONO_ORGANICO, " Biol   de  alfalfa ",
                        UnidadAbono.LITROS, "  Abono foliar  ", new BigDecimal("20.00")));

        assertThat(resultado.nueva()).isTrue();
        assertThat(resultado.abono().id()).isEqualTo(8L);
        assertThat(resultado.abono().nombre()).isEqualTo("Biol de alfalfa");
        assertThat(resultado.abono().unidad()).isEqualTo(UnidadAbono.LITROS);
        assertThat(resultado.abono().descripcion()).isEqualTo("Abono foliar");
        assertThat(resultado.abono().cantidad()).isEqualByComparingTo("20.00");
    }

    @Test
    void registrarIngresoAbonoConDescripcionVaciaLaGuardaComoNull() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaAbono.COMPOST, "Compost casero")).thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaAbonoRepository.saveAndFlush(any(BodegaAbono.class))).thenAnswer(inv -> inv.getArgument(0));
        mapearAbonos();

        IngresoAbonoResponse resultado = bodegaService.registrarIngresoAbono(CORREO_RESPONSABLE,
                new RegistrarIngresoAbonoRequest(CategoriaAbono.COMPOST, "Compost casero",
                        UnidadAbono.KILOGRAMOS, "   ", new BigDecimal("5.25")));

        assertThat(resultado.nueva()).isTrue();
        assertThat(resultado.abono().descripcion()).isNull();
    }

    @Test
    void registrarIngresoAbonoConvierteChoqueConRestriccionUnicaEnConflicto() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByComunidadIdAndCategoriaAndNombre(
                1L, CategoriaAbono.ABONO_ORGANICO, "Bokashi")).thenReturn(Optional.empty());
        when(comunidadRepository.getReferenceById(1L)).thenReturn(comunidad);
        when(bodegaAbonoRepository.saveAndFlush(any(BodegaAbono.class)))
                .thenThrow(new DataIntegrityViolationException("uk_bodega_abonos_comunidad_categoria_nombre"));

        RegistrarIngresoAbonoRequest ingreso = new RegistrarIngresoAbonoRequest(
                CategoriaAbono.ABONO_ORGANICO, "Bokashi", UnidadAbono.KILOGRAMOS, null, new BigDecimal("3.00"));

        assertThatThrownBy(() -> bodegaService.registrarIngresoAbono(CORREO_RESPONSABLE, ingreso))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso");
    }

    @Test
    void buscarCoincidenciasAbonoDevuelveListaVaciaConMenosDeDosCaracteres() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));

        List<AbonoResponse> resultado = bodegaService.buscarCoincidenciasAbono(
                CORREO_RESPONSABLE, CategoriaAbono.ABONO_ORGANICO, " b ");

        assertThat(resultado).isEmpty();
        verifyNoInteractions(bodegaAbonoRepository);
    }

    @Test
    void buscarCoincidenciasAbonoFiltraPorComunidadYCategoria() {
        BodegaAbono humus = abono(11L, CategoriaAbono.ABONO_ORGANICO, "Humus de lombriz",
                UnidadAbono.KILOGRAMOS, null, new BigDecimal("12.00"));
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(
                1L, CategoriaAbono.ABONO_ORGANICO, "mus")).thenReturn(List.of(humus));
        mapearAbonos();

        List<AbonoResponse> resultado = bodegaService.buscarCoincidenciasAbono(
                CORREO_RESPONSABLE, CategoriaAbono.ABONO_ORGANICO, " mus ");

        assertThat(resultado).extracting(AbonoResponse::nombre).containsExactly("Humus de lombriz");
    }

    @Test
    void reducirCantidadAbonoRestaConDecimalesYGuardaSinEliminar() {
        BodegaAbono bokashi = abono(5L, CategoriaAbono.ABONO_ORGANICO, "Bokashi",
                UnidadAbono.KILOGRAMOS, "Fermentado", new BigDecimal("35.50"));
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByIdAndComunidadId(5L, 1L)).thenReturn(Optional.of(bokashi));
        mapearAbonos();

        AbonoResponse resultado = bodegaService.reducirCantidadAbono(
                CORREO_RESPONSABLE, 5L, new ReducirCantidadAbonoRequest(new BigDecimal("5.25")));

        assertThat(bokashi.getCantidad()).isEqualByComparingTo("30.25");
        assertThat(resultado.cantidad()).isEqualByComparingTo("30.25");
        verify(bodegaAbonoRepository).flush();
        verify(bodegaAbonoRepository, never()).delete(any());
        verify(bodegaAbonoRepository, never()).deleteById(any());
    }

    @Test
    void reducirCantidadAbonoDejaEnCeroSinEliminar() {
        BodegaAbono biol = abono(6L, CategoriaAbono.ABONO_ORGANICO, "Biol",
                UnidadAbono.LITROS, null, new BigDecimal("10.00"));
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByIdAndComunidadId(6L, 1L)).thenReturn(Optional.of(biol));
        mapearAbonos();

        AbonoResponse resultado = bodegaService.reducirCantidadAbono(
                CORREO_RESPONSABLE, 6L, new ReducirCantidadAbonoRequest(new BigDecimal("10.00")));

        assertThat(biol.getCantidad()).isEqualByComparingTo("0.00");
        assertThat(resultado.cantidad()).isEqualByComparingTo("0.00");
        verify(bodegaAbonoRepository).flush();
        verify(bodegaAbonoRepository, never()).delete(any());
    }

    @Test
    void reducirCantidadAbonoLanzaExcepcionCuandoSuperaCantidadActualSinCerosSobrantes() {
        BodegaAbono bokashi = abono(5L, CategoriaAbono.ABONO_ORGANICO, "Bokashi",
                UnidadAbono.KILOGRAMOS, null, new BigDecimal("35.50"));
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByIdAndComunidadId(5L, 1L)).thenReturn(Optional.of(bokashi));

        assertThatThrownBy(() -> bodegaService.reducirCantidadAbono(
                CORREO_RESPONSABLE, 5L, new ReducirCantidadAbonoRequest(new BigDecimal("40.00"))))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("Solo hay 35.5 kg en bodega. No se puede reducir más de esa cantidad");
        assertThat(bokashi.getCantidad()).isEqualByComparingTo("35.50");
    }

    @Test
    void reducirCantidadAbonoLanzaExcepcionCuandoNoExisteOEsDeOtraComunidad() {
        when(comunidadRepository.findByResponsableCorreo(CORREO_RESPONSABLE)).thenReturn(Optional.of(comunidad));
        when(bodegaAbonoRepository.findByIdAndComunidadId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bodegaService.reducirCantidadAbono(
                CORREO_RESPONSABLE, 99L, new ReducirCantidadAbonoRequest(new BigDecimal("1.00"))))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("El abono o compost no existe en la bodega de tu comunidad");
    }

    private BodegaAbono abono(Long id, CategoriaAbono categoria, String nombre,
            UnidadAbono unidad, String descripcion, BigDecimal cantidad) {
        BodegaAbono abono = new BodegaAbono();
        abono.setId(id);
        abono.setComunidad(comunidad);
        abono.setCategoria(categoria);
        abono.setNombre(nombre);
        abono.setUnidad(unidad);
        abono.setDescripcion(descripcion);
        abono.setCantidad(cantidad);
        return abono;
    }

    private void mapearAbonos() {
        when(bodegaMapper.toAbonoResponse(any(BodegaAbono.class))).thenAnswer(invocacion -> {
            BodegaAbono abono = invocacion.getArgument(0);
            return new AbonoResponse(abono.getId(), abono.getComunidad().getId(), abono.getCategoria(),
                    abono.getNombre(), abono.getUnidad(), abono.getDescripcion(), abono.getCantidad(),
                    abono.getActualizadoEn());
        });
    }

    @Test
    void listarHerramientasPorComunidadDevuelveLosRegistrosOrdenadosIncluyendoLosQueEstanEnCero() {
        List<BodegaHerramienta> herramientas = List.of(
                herramienta(8L, CategoriaHerramienta.IMPLEMENTO, "Malla de sombra", 0),
                herramienta(7L, CategoriaHerramienta.HERRAMIENTA, "Pala", 15));
        when(bodegaHerramientaRepository.findByComunidadIdOrderByNombreAsc(1L)).thenReturn(herramientas);
        when(bodegaMapper.toHerramientaResponseList(herramientas))
                .thenReturn(herramientas.stream().map(this::respuestaDe).toList());

        List<HerramientaResponse> resultado = bodegaService.listarHerramientasPorComunidad(1L);

        assertThat(resultado).extracting(HerramientaResponse::nombre).containsExactly("Malla de sombra", "Pala");
        assertThat(resultado).extracting(HerramientaResponse::cantidad).containsExactly(0, 15);
    }

    @Test
    void listarAbonosPorComunidadDevuelveLosRegistrosOrdenadosConSuUnidadIncluyendoLosQueEstanEnCero() {
        List<BodegaAbono> abonos = List.of(
                abono(8L, CategoriaAbono.ABONO_ORGANICO, "Biol de alfalfa", UnidadAbono.LITROS, null,
                        new BigDecimal("20.00")),
                abono(5L, CategoriaAbono.COMPOST, "Compost de cocina", UnidadAbono.KILOGRAMOS, "Restos vegetales",
                        BigDecimal.ZERO),
                abono(6L, CategoriaAbono.ABONO_ORGANICO, "Humus de lombriz", UnidadAbono.KILOGRAMOS, "Fermentado",
                        new BigDecimal("35.50")));
        when(bodegaAbonoRepository.findByComunidadIdOrderByNombreAsc(1L)).thenReturn(abonos);
        when(bodegaMapper.toAbonoResponseList(abonos)).thenReturn(abonos.stream()
                .map(abono -> new AbonoResponse(abono.getId(), abono.getComunidad().getId(), abono.getCategoria(),
                        abono.getNombre(), abono.getUnidad(), abono.getDescripcion(), abono.getCantidad(),
                        abono.getActualizadoEn()))
                .toList());

        List<AbonoResponse> resultado = bodegaService.listarAbonosPorComunidad(1L);

        assertThat(resultado).extracting(AbonoResponse::nombre)
                .containsExactly("Biol de alfalfa", "Compost de cocina", "Humus de lombriz");
        assertThat(resultado).extracting(AbonoResponse::unidad)
                .containsExactly(UnidadAbono.LITROS, UnidadAbono.KILOGRAMOS, UnidadAbono.KILOGRAMOS);
        assertThat(resultado).extracting(AbonoResponse::cantidad)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("20"), BigDecimal.ZERO, new BigDecimal("35.5"));
    }

    private BodegaHerramienta herramienta(Long id, CategoriaHerramienta categoria, String nombre, int cantidad) {
        BodegaHerramienta herramienta = new BodegaHerramienta();
        herramienta.setId(id);
        herramienta.setComunidad(comunidad);
        herramienta.setCategoria(categoria);
        herramienta.setNombre(nombre);
        herramienta.setCantidad(cantidad);
        return herramienta;
    }

    private void mapearHerramientas() {
        when(bodegaMapper.toHerramientaResponse(any(BodegaHerramienta.class)))
                .thenAnswer(invocacion -> respuestaDe(invocacion.getArgument(0)));
    }

    private HerramientaResponse respuestaDe(BodegaHerramienta herramienta) {
        return new HerramientaResponse(herramienta.getId(), herramienta.getComunidad().getId(),
                herramienta.getCategoria(), herramienta.getNombre(), herramienta.getCantidad(),
                herramienta.getActualizadoEn());
    }
}
