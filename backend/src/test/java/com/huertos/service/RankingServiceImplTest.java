package com.huertos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.dto.RankingComunidadResponse;
import com.huertos.dto.RankingMiembroResponse;
import com.huertos.mapper.RankingMapper;
import com.huertos.model.Comunidad;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import com.huertos.model.NivelMiembro;
import com.huertos.model.TipoHuerto;
import com.huertos.model.TipoOrganizacion;
import com.huertos.repository.ComunidadMiembroRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.MiembroInsigniaRepository;
import com.huertos.repository.MiembroRepository;
import com.huertos.service.impl.RankingServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RankingServiceImplTest {

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private ComunidadMiembroRepository comunidadMiembroRepository;

    @Mock
    private MiembroRepository miembroRepository;

    @Mock
    private MiembroInsigniaRepository miembroInsigniaRepository;

    @Spy
    private RankingMapper rankingMapper = Mappers.getMapper(RankingMapper.class);

    private RankingService servicio;

    @BeforeEach
    void setUp() {
        servicio = new RankingServiceImpl(
                comunidadRepository,
                huertoRepository,
                comunidadMiembroRepository,
                miembroRepository,
                miembroInsigniaRepository,
                rankingMapper);
    }

    @Test
    void ordenaPorPuntajeNormalizadoDescendenteYAsignaPosicionesCorrelativas() {
        Comunidad grande = crearComunidad(
                1L, "Comunidad Grande", TipoOrganizacion.BARRIO, "Pichincha", "Calderón", 100,
                LocalDateTime.of(2026, 1, 1, 10, 0));
        Comunidad pequena = crearComunidad(
                2L, "Comunidad Pequeña", TipoOrganizacion.FAMILIA, "Imbabura", "Otavalo", 40,
                LocalDateTime.of(2026, 2, 1, 10, 0));

        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc())
                .thenReturn(List.of(grande, pequena));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(crearHuerto(101L, grande, TipoHuerto.INTEGRAL, DisenoPrincipal.VERTICAL)));
        when(huertoRepository.findByComunidadId(2L))
                .thenReturn(Optional.of(crearHuerto(102L, pequena, TipoHuerto.BASICO, DisenoPrincipal.EN_TIERRA)));
        when(comunidadMiembroRepository.countMiembrosActivos(1L)).thenReturn(10);
        when(comunidadMiembroRepository.countMiembrosActivos(2L)).thenReturn(2);

        List<RankingComunidadResponse> ranking = servicio.obtenerRankingComunidades(null, null);

        assertThat(ranking).hasSize(2);

        assertThat(ranking.get(0).posicion()).isEqualTo(1);
        assertThat(ranking.get(0).comunidadId()).isEqualTo(2L);
        assertThat(ranking.get(0).nombreComunidad()).isEqualTo("Comunidad Pequeña");
        assertThat(ranking.get(0).tipoOrganizacion()).isEqualTo(TipoOrganizacion.FAMILIA);
        assertThat(ranking.get(0).provincia()).isEqualTo("Imbabura");
        assertThat(ranking.get(0).parroquia()).isEqualTo("Otavalo");
        assertThat(ranking.get(0).puntosComunidad()).isEqualTo(40);
        assertThat(ranking.get(0).miembrosActivos()).isEqualTo(2);
        assertThat(ranking.get(0).puntajeNormalizado()).isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(ranking.get(0).tipoHuerto()).isEqualTo(TipoHuerto.BASICO);
        assertThat(ranking.get(0).disenoPrincipal()).isEqualTo(DisenoPrincipal.EN_TIERRA);

        assertThat(ranking.get(1).posicion()).isEqualTo(2);
        assertThat(ranking.get(1).comunidadId()).isEqualTo(1L);
        assertThat(ranking.get(1).puntosComunidad()).isEqualTo(100);
        assertThat(ranking.get(1).miembrosActivos()).isEqualTo(10);
        assertThat(ranking.get(1).puntajeNormalizado()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(ranking.get(1).tipoHuerto()).isEqualTo(TipoHuerto.INTEGRAL);
        assertThat(ranking.get(1).disenoPrincipal()).isEqualTo(DisenoPrincipal.VERTICAL);
    }

    @Test
    void calculaPuntajeSinDivisionPorCeroCuandoComunidadTieneCeroVoluntariosActivos() {
        Comunidad com = crearComunidad(
                5L, "Huerto Naciente", TipoOrganizacion.BARRIO, "Azuay", "Cuenca", 35,
                LocalDateTime.of(2026, 3, 1, 8, 0));

        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc()).thenReturn(List.of(com));
        when(huertoRepository.findByComunidadId(5L))
                .thenReturn(Optional.of(crearHuerto(50L, com, TipoHuerto.BASICO, DisenoPrincipal.EN_PISO)));
        when(comunidadMiembroRepository.countMiembrosActivos(5L)).thenReturn(0);

        List<RankingComunidadResponse> ranking = servicio.obtenerRankingComunidades(null, null);

        assertThat(ranking).hasSize(1);
        assertThat(ranking.getFirst().miembrosActivos()).isZero();
        assertThat(ranking.getFirst().puntajeNormalizado()).isEqualByComparingTo(new BigDecimal("35.00"));
    }

    @Test
    void aplicaRedondeoHalfUpYDesempateCompletoPorPuntosAntiguedadEId() {
        LocalDateTime fechaAntigua = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime fechaReciente = LocalDateTime.of(2026, 2, 1, 10, 0);

        Comunidad empataPuntosMayor = crearComunidad(
                10L, "Mayor Puntos", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 20, fechaReciente);
        Comunidad empataAntigua = crearComunidad(
                20L, "Más Antigua", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 10, fechaAntigua);
        Comunidad empataIdMenor = crearComunidad(
                15L, "Menor Id", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 10, fechaReciente);
        Comunidad empataIdMayor = crearComunidad(
                30L, "Mayor Id", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 10, fechaReciente);

        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc())
                .thenReturn(List.of(empataIdMayor, empataIdMenor, empataAntigua, empataPuntosMayor));
        for (Comunidad c : List.of(empataPuntosMayor, empataAntigua, empataIdMenor, empataIdMayor)) {
            when(huertoRepository.findByComunidadId(c.getId()))
                    .thenReturn(Optional.of(crearHuerto(c.getId() + 100, c, TipoHuerto.BASICO, DisenoPrincipal.EN_TIERRA)));
        }
        when(comunidadMiembroRepository.countMiembrosActivos(10L)).thenReturn(6);
        when(comunidadMiembroRepository.countMiembrosActivos(20L)).thenReturn(3);
        when(comunidadMiembroRepository.countMiembrosActivos(15L)).thenReturn(3);
        when(comunidadMiembroRepository.countMiembrosActivos(30L)).thenReturn(3);

        List<RankingComunidadResponse> ranking = servicio.obtenerRankingComunidades(null, null);

        assertThat(ranking).extracting(RankingComunidadResponse::comunidadId).containsExactly(10L, 20L, 15L, 30L);
        assertThat(ranking).extracting(RankingComunidadResponse::posicion).containsExactly(1, 2, 3, 4);
        assertThat(ranking).allSatisfy(item ->
                assertThat(item.puntajeNormalizado()).isEqualByComparingTo(new BigDecimal("3.33")));
    }

    @Test
    void filtraPorTipoHuertoYDisenoPrincipalDeFormaIndividualYCombinada() {
        Comunidad c1 = crearComunidad(1L, "Integral Vertical", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 60, LocalDateTime.of(2026, 1, 1, 10, 0));
        Comunidad c2 = crearComunidad(2L, "Integral Tierra", TipoOrganizacion.BARRIO, "Pichincha", "Quito", 90, LocalDateTime.of(2026, 1, 2, 10, 0));
        Comunidad c3 = crearComunidad(3L, "Básico Vertical", TipoOrganizacion.FAMILIA, "Azuay", "Cuenca", 50, LocalDateTime.of(2026, 1, 3, 10, 0));

        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc())
                .thenReturn(List.of(c1, c2, c3));
        when(huertoRepository.findByComunidadId(1L))
                .thenReturn(Optional.of(crearHuerto(11L, c1, TipoHuerto.INTEGRAL, DisenoPrincipal.VERTICAL)));
        when(huertoRepository.findByComunidadId(2L))
                .thenReturn(Optional.of(crearHuerto(12L, c2, TipoHuerto.INTEGRAL, DisenoPrincipal.EN_TIERRA)));
        when(huertoRepository.findByComunidadId(3L))
                .thenReturn(Optional.of(crearHuerto(13L, c3, TipoHuerto.BASICO, DisenoPrincipal.VERTICAL)));
        when(comunidadMiembroRepository.countMiembrosActivos(1L)).thenReturn(2);
        when(comunidadMiembroRepository.countMiembrosActivos(2L)).thenReturn(3);
        when(comunidadMiembroRepository.countMiembrosActivos(3L)).thenReturn(1);

        List<RankingComunidadResponse> porTipo = servicio.obtenerRankingComunidades(TipoHuerto.INTEGRAL, null);
        assertThat(porTipo).extracting(RankingComunidadResponse::comunidadId).containsExactly(2L, 1L);
        assertThat(porTipo).extracting(RankingComunidadResponse::posicion).containsExactly(1, 2);

        List<RankingComunidadResponse> porDiseno = servicio.obtenerRankingComunidades(null, DisenoPrincipal.VERTICAL);
        assertThat(porDiseno).extracting(RankingComunidadResponse::comunidadId).containsExactly(3L, 1L);
        assertThat(porDiseno).extracting(RankingComunidadResponse::posicion).containsExactly(1, 2);

        List<RankingComunidadResponse> combinado = servicio.obtenerRankingComunidades(TipoHuerto.INTEGRAL, DisenoPrincipal.VERTICAL);
        assertThat(combinado).hasSize(1);
        assertThat(combinado.getFirst().comunidadId()).isEqualTo(1L);
        assertThat(combinado.getFirst().posicion()).isEqualTo(1);
    }

    @Test
    void incluyeComunidadActivaSinHuertoSinFiltrosYLaExcluyeConFiltros() {
        Comunidad sinHuerto = crearComunidad(
                7L, "Comunidad Sin Huerto", TipoOrganizacion.COMITE_LOCAL, "Loja", "Vilcabamba", 25,
                LocalDateTime.of(2026, 1, 5, 10, 0));

        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc()).thenReturn(List.of(sinHuerto));
        when(huertoRepository.findByComunidadId(7L)).thenReturn(Optional.empty());
        when(comunidadMiembroRepository.countMiembrosActivos(7L)).thenReturn(5);

        List<RankingComunidadResponse> sinFiltros = servicio.obtenerRankingComunidades(null, null);
        assertThat(sinFiltros).hasSize(1);
        assertThat(sinFiltros.getFirst().tipoHuerto()).isNull();
        assertThat(sinFiltros.getFirst().disenoPrincipal()).isNull();
        assertThat(sinFiltros.getFirst().puntajeNormalizado()).isEqualByComparingTo(new BigDecimal("5.00"));

        assertThat(servicio.obtenerRankingComunidades(TipoHuerto.BASICO, null)).isEmpty();
        assertThat(servicio.obtenerRankingComunidades(null, DisenoPrincipal.COLGANTE)).isEmpty();
    }

    @Test
    void retornaListaVaciaCuandoNoExistenComunidadesActivas() {
        when(comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc())
                .thenReturn(List.of());

        List<RankingComunidadResponse> ranking = servicio.obtenerRankingComunidades(null, null);

        assertThat(ranking).isEmpty();
        verify(comunidadRepository).findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc();
    }

    @Test
    @DisplayName("GM-CU05: Asigna posiciones ordinales correlativas y mapea datos de voluntarios con medallas")
    void asignaPosicionesCorrelativasYOrdenaPorPuntosDescendenteVoluntarios() {
        Miembro m1 = crearMiembro(1L, "Carmen", "Chuquimarca", NivelMiembro.MAESTRO, 250, LocalDateTime.now());
        Miembro m2 = crearMiembro(2L, "Luis", "Guamán", NivelMiembro.OFICIAL, 120, LocalDateTime.now());
        Miembro m3 = crearMiembro(3L, "Ana", "Tipantuña", NivelMiembro.APRENDIZ, 40, LocalDateTime.now());

        when(miembroRepository.findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc())
                .thenReturn(List.of(m1, m2, m3));
        when(miembroInsigniaRepository.countByMiembroId(1L)).thenReturn(5L);
        when(miembroInsigniaRepository.countByMiembroId(2L)).thenReturn(2L);
        when(miembroInsigniaRepository.countByMiembroId(3L)).thenReturn(0L);

        List<RankingMiembroResponse> ranking = servicio.obtenerRankingMiembros();

        assertThat(ranking).hasSize(3);

        assertThat(ranking.get(0).posicion()).isEqualTo(1);
        assertThat(ranking.get(0).miembroId()).isEqualTo(1L);
        assertThat(ranking.get(0).nombres()).isEqualTo("Carmen");
        assertThat(ranking.get(0).apellidos()).isEqualTo("Chuquimarca");
        assertThat(ranking.get(0).nivel()).isEqualTo(NivelMiembro.MAESTRO);
        assertThat(ranking.get(0).puntosTotales()).isEqualTo(250);
        assertThat(ranking.get(0).totalInsignias()).isEqualTo(5L);

        assertThat(ranking.get(1).posicion()).isEqualTo(2);
        assertThat(ranking.get(1).miembroId()).isEqualTo(2L);
        assertThat(ranking.get(1).nombres()).isEqualTo("Luis");
        assertThat(ranking.get(1).apellidos()).isEqualTo("Guamán");
        assertThat(ranking.get(1).nivel()).isEqualTo(NivelMiembro.OFICIAL);
        assertThat(ranking.get(1).puntosTotales()).isEqualTo(120);
        assertThat(ranking.get(1).totalInsignias()).isEqualTo(2L);

        assertThat(ranking.get(2).posicion()).isEqualTo(3);
        assertThat(ranking.get(2).miembroId()).isEqualTo(3L);
        assertThat(ranking.get(2).nombres()).isEqualTo("Ana");
        assertThat(ranking.get(2).apellidos()).isEqualTo("Tipantuña");
        assertThat(ranking.get(2).nivel()).isEqualTo(NivelMiembro.APRENDIZ);
        assertThat(ranking.get(2).puntosTotales()).isEqualTo(40);
        assertThat(ranking.get(2).totalInsignias()).isEqualTo(0L);

        verify(miembroRepository).findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc();
        verify(miembroInsigniaRepository).countByMiembroId(1L);
        verify(miembroInsigniaRepository).countByMiembroId(2L);
        verify(miembroInsigniaRepository).countByMiembroId(3L);
    }

    @Test
    @DisplayName("GM-CU05: Retorna lista vacía cuando no existen miembros activos")
    void retornaListaVaciaCuandoNoExistenMiembrosActivos() {
        when(miembroRepository.findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc())
                .thenReturn(List.of());

        List<RankingMiembroResponse> ranking = servicio.obtenerRankingMiembros();

        assertThat(ranking).isEmpty();
        verify(miembroRepository).findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc();
    }

    @Test
    @DisplayName("GM-CU05: Asigna posiciones ordinales correlativas ante empate de puntos en voluntarios")
    void asignaPosicionesCorrelativasCorrectasAnteEmpateDePuntosVoluntarios() {
        Miembro m1 = crearMiembro(10L, "Carlos", "Paredes", NivelMiembro.OFICIAL, 100, LocalDateTime.of(2026, 1, 1, 10, 0));
        Miembro m2 = crearMiembro(20L, "Elena", "Ramos", NivelMiembro.OFICIAL, 100, LocalDateTime.of(2026, 2, 1, 10, 0));

        when(miembroRepository.findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc())
                .thenReturn(List.of(m1, m2));
        when(miembroInsigniaRepository.countByMiembroId(10L)).thenReturn(1L);
        when(miembroInsigniaRepository.countByMiembroId(20L)).thenReturn(1L);

        List<RankingMiembroResponse> ranking = servicio.obtenerRankingMiembros();

        assertThat(ranking).hasSize(2);
        assertThat(ranking.get(0).posicion()).isEqualTo(1);
        assertThat(ranking.get(0).miembroId()).isEqualTo(10L);
        assertThat(ranking.get(1).posicion()).isEqualTo(2);
        assertThat(ranking.get(1).miembroId()).isEqualTo(20L);
    }

    private Comunidad crearComunidad(
            Long id,
            String nombre,
            TipoOrganizacion tipo,
            String provincia,
            String parroquia,
            int puntos,
            LocalDateTime creadoEn) {
        Comunidad comunidad = new Comunidad();
        comunidad.setId(id);
        comunidad.setNombre(nombre);
        comunidad.setTipoOrganizacion(tipo);
        comunidad.setProvincia(provincia);
        comunidad.setParroquia(parroquia);
        comunidad.setPuntosComunidad(puntos);
        comunidad.setCreadoEn(creadoEn);
        comunidad.setActiva(true);
        return comunidad;
    }

    private Huerto crearHuerto(Long id, Comunidad comunidad, TipoHuerto tipoHuerto, DisenoPrincipal disenoPrincipal) {
        Huerto huerto = new Huerto();
        huerto.setId(id);
        huerto.setComunidad(comunidad);
        huerto.setTipoHuerto(tipoHuerto);
        huerto.setDisenoPrincipal(disenoPrincipal);
        return huerto;
    }

    private Miembro crearMiembro(
            Long id,
            String nombres,
            String apellidos,
            NivelMiembro nivel,
            int puntosTotales,
            LocalDateTime creadoEn) {
        Miembro miembro = new Miembro();
        miembro.setId(id);
        miembro.setNombres(nombres);
        miembro.setApellidos(apellidos);
        miembro.setNivel(nivel);
        miembro.setPuntosTotales(puntosTotales);
        miembro.setCreadoEn(creadoEn);
        miembro.setActivo(true);
        return miembro;
    }
}
