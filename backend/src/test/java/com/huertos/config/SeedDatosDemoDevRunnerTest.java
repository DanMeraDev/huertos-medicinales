package com.huertos.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.model.BodegaAbono;
import com.huertos.model.BodegaHerramienta;
import com.huertos.model.BodegaMaterialVegetal;
import com.huertos.model.CategoriaForo;
import com.huertos.model.Comunidad;
import com.huertos.model.EstadoCultivo;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Huerto;
import com.huertos.model.HuertoMultimedia;
import com.huertos.model.Planta;
import com.huertos.model.Siembra;
import com.huertos.model.Subhuerto;
import com.huertos.model.TipoMedioHuerto;
import com.huertos.model.Usuario;
import com.huertos.repository.BodegaAbonoRepository;
import com.huertos.repository.BodegaHerramientaRepository;
import com.huertos.repository.BodegaMaterialVegetalRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.ForoHiloRepository;
import com.huertos.repository.ForoMensajeRepository;
import com.huertos.repository.HuertoMultimediaRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.PlantaRepository;
import com.huertos.repository.SiembraRepository;
import com.huertos.repository.SubhuertoRepository;
import com.huertos.repository.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SeedDatosDemoDevRunnerTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private SubhuertoRepository subhuertoRepository;

    @Mock
    private HuertoMultimediaRepository huertoMultimediaRepository;

    @Mock
    private PlantaRepository plantaRepository;

    @Mock
    private BodegaMaterialVegetalRepository bodegaMaterialRepository;

    @Mock
    private BodegaHerramientaRepository bodegaHerramientaRepository;

    @Mock
    private BodegaAbonoRepository bodegaAbonoRepository;

    @Mock
    private SiembraRepository siembraRepository;

    @Mock
    private ForoHiloRepository foroHiloRepository;

    @Mock
    private ForoMensajeRepository foroMensajeRepository;

    @Test
    void poblaSubhuertosGaleriaBodegaSiembrasYCuatroHilosCuandoEstanVacios() {
        Map<String, Usuario> usuarios = crearUsuariosPrueba();
        Map<Long, Comunidad> comunidadesPorResponsable = new HashMap<>();
        Map<Long, Huerto> huertosPorComunidad = new HashMap<>();
        configurarCincoComunidadesYHuertos(usuarios, comunidadesPorResponsable, huertosPorComunidad);

        List<Planta> plantas = List.of(
                planta(1L, "Manzanilla"),
                planta(2L, "Romero"),
                planta(3L, "Menta"),
                planta(4L, "Toronjil"),
                planta(5L, "Llantén"),
                planta(6L, "Ortiga"),
                planta(7L, "Valeriana"),
                planta(8L, "Albahaca"),
                planta(9L, "Cedrón"),
                planta(10L, "Sábila"),
                planta(11L, "Matico"),
                planta(12L, "Paico"));

        when(plantaRepository.findAll()).thenReturn(plantas);
        when(usuarioRepository.findByCorreo(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(usuarios.get(inv.getArgument(0))));
        when(comunidadRepository.findByResponsableId(anyLong()))
                .thenAnswer(inv -> Optional.ofNullable(comunidadesPorResponsable.get(inv.getArgument(0))));
        when(huertoRepository.findByComunidadId(anyLong()))
                .thenAnswer(inv -> Optional.ofNullable(huertosPorComunidad.get(inv.getArgument(0))));

        AtomicLong seqSubhuerto = new AtomicLong(1);
        when(subhuertoRepository.findByHuertoIdAndActivoTrueOrderByCreadoEnAsc(anyLong())).thenReturn(List.of());
        when(subhuertoRepository.save(any(Subhuerto.class))).thenAnswer(inv -> {
            Subhuerto s = inv.getArgument(0);
            s.setId(seqSubhuerto.getAndIncrement());
            return s;
        });

        when(huertoMultimediaRepository.countByHuertoId(anyLong())).thenReturn(0L);

        AtomicLong seqMaterial = new AtomicLong(1);
        when(bodegaMaterialRepository.findByComunidadIdAndActivoTrue(anyLong())).thenReturn(List.of());
        when(bodegaMaterialRepository.save(any(BodegaMaterialVegetal.class))).thenAnswer(inv -> {
            BodegaMaterialVegetal b = inv.getArgument(0);
            b.setId(seqMaterial.getAndIncrement());
            return b;
        });

        when(bodegaHerramientaRepository.findByComunidadIdOrderByNombreAsc(anyLong())).thenReturn(List.of());
        when(bodegaAbonoRepository.findByComunidadIdOrderByNombreAsc(anyLong())).thenReturn(List.of());
        when(siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(anyLong()))
                .thenReturn(List.of());

        AtomicLong seqHilo = new AtomicLong(1);
        when(foroHiloRepository.count()).thenReturn(0L);
        when(foroHiloRepository.save(any(ForoHilo.class))).thenAnswer(inv -> {
            ForoHilo h = inv.getArgument(0);
            h.setId(seqHilo.getAndIncrement());
            return h;
        });

        runner().run(null);

        verify(subhuertoRepository, times(9)).save(any(Subhuerto.class));

        ArgumentCaptor<HuertoMultimedia> mediaCaptor = ArgumentCaptor.forClass(HuertoMultimedia.class);
        verify(huertoMultimediaRepository, times(10)).save(mediaCaptor.capture());
        List<HuertoMultimedia> medios = mediaCaptor.getAllValues();
        assertThat(medios).filteredOn(m -> m.getTipo() == TipoMedioHuerto.FOTO)
                .hasSize(5)
                .allSatisfy(m -> {
                    assertThat(m.getRutaFoto()).startsWith("huertos/").endsWith(".jpg");
                    assertThat(m.getYoutubeVideoId()).isNull();
                    assertThat(m.getCreadoEn()).isNotNull();
                });
        assertThat(medios).filteredOn(m -> m.getTipo() == TipoMedioHuerto.YOUTUBE)
                .hasSize(5)
                .allSatisfy(m -> {
                    assertThat(m.getYoutubeVideoId()).isEqualTo("uMI7kSW8JDI");
                    assertThat(m.getRutaFoto()).isNull();
                    assertThat(m.getCreadoEn()).isNotNull();
                });

        verify(bodegaMaterialRepository, times(12)).save(any(BodegaMaterialVegetal.class));
        verify(bodegaHerramientaRepository, times(15)).save(any(BodegaHerramienta.class));
        verify(bodegaAbonoRepository, times(10)).save(any(BodegaAbono.class));

        ArgumentCaptor<Siembra> siembraCaptor = ArgumentCaptor.forClass(Siembra.class);
        verify(siembraRepository, times(12)).save(siembraCaptor.capture());
        assertThat(siembraCaptor.getAllValues())
                .extracting(Siembra::getEstadoCultivo)
                .contains(
                        EstadoCultivo.SEMBRADO,
                        EstadoCultivo.EN_CRECIMIENTO,
                        EstadoCultivo.COSECHADO,
                        EstadoCultivo.PERDIDO);
        assertThat(siembraCaptor.getAllValues())
                .filteredOn(s -> s.getEstadoCultivo() == EstadoCultivo.PERDIDO)
                .allSatisfy(s -> assertThat(s.getCausaPerdida()).isNotNull());

        ArgumentCaptor<ForoHilo> hiloCaptor = ArgumentCaptor.forClass(ForoHilo.class);
        verify(foroHiloRepository, times(4)).save(hiloCaptor.capture());
        assertThat(hiloCaptor.getAllValues())
                .extracting(ForoHilo::getCategoria)
                .containsExactlyInAnyOrder(
                        CategoriaForo.CULTIVO,
                        CategoriaForo.PLANTAS_MEDICINALES,
                        CategoriaForo.SABERES_ANCESTRALES,
                        CategoriaForo.GENERAL);

        ArgumentCaptor<ForoMensaje> mensajeCaptor = ArgumentCaptor.forClass(ForoMensaje.class);
        verify(foroMensajeRepository, times(6)).save(mensajeCaptor.capture());
        assertThat(mensajeCaptor.getAllValues())
                .filteredOn(ForoMensaje::isEsNotaOficialMsp)
                .hasSize(2);
    }

    @Test
    void noDuplicaDatosDemoCuandoYaExisten() {
        Map<String, Usuario> usuarios = crearUsuariosPrueba();
        Map<Long, Comunidad> comunidadesPorResponsable = new HashMap<>();
        Map<Long, Huerto> huertosPorComunidad = new HashMap<>();
        configurarCincoComunidadesYHuertos(usuarios, comunidadesPorResponsable, huertosPorComunidad);

        when(plantaRepository.findAll()).thenReturn(List.of(planta(1L, "Manzanilla")));
        when(usuarioRepository.findByCorreo(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(usuarios.get(inv.getArgument(0))));
        when(comunidadRepository.findByResponsableId(anyLong()))
                .thenAnswer(inv -> Optional.ofNullable(comunidadesPorResponsable.get(inv.getArgument(0))));
        when(huertoRepository.findByComunidadId(anyLong()))
                .thenAnswer(inv -> Optional.ofNullable(huertosPorComunidad.get(inv.getArgument(0))));

        when(subhuertoRepository.findByHuertoIdAndActivoTrueOrderByCreadoEnAsc(anyLong()))
                .thenReturn(List.of(new Subhuerto()));
        when(huertoMultimediaRepository.countByHuertoId(anyLong())).thenReturn(2L);
        when(bodegaMaterialRepository.findByComunidadIdAndActivoTrue(anyLong()))
                .thenReturn(List.of(new BodegaMaterialVegetal()));
        when(bodegaHerramientaRepository.findByComunidadIdOrderByNombreAsc(anyLong()))
                .thenReturn(List.of(new BodegaHerramienta()));
        when(bodegaAbonoRepository.findByComunidadIdOrderByNombreAsc(anyLong()))
                .thenReturn(List.of(new BodegaAbono()));
        when(siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(anyLong()))
                .thenReturn(List.of(new Siembra()));
        when(foroHiloRepository.count()).thenReturn(4L);

        runner().run(null);

        verify(subhuertoRepository, never()).save(any());
        verify(huertoMultimediaRepository, never()).save(any());
        verify(bodegaMaterialRepository, never()).save(any());
        verify(bodegaHerramientaRepository, never()).save(any());
        verify(bodegaAbonoRepository, never()).save(any());
        verify(siembraRepository, never()).save(any());
        verify(foroHiloRepository, never()).save(any());
        verify(foroMensajeRepository, never()).save(any());
    }

    private Map<String, Usuario> crearUsuariosPrueba() {
        Map<String, Usuario> mapa = new HashMap<>();
        mapa.put(SeedUsuariosDevRunner.CORREO_TECNICO_MSP, usuario(2L, SeedUsuariosDevRunner.CORREO_TECNICO_MSP));
        mapa.put(SeedUsuariosDevRunner.CORREO_USUARIO_FORO, usuario(3L, SeedUsuariosDevRunner.CORREO_USUARIO_FORO));
        mapa.put(SeedUsuariosDevRunner.CORREO_RESPONSABLE_PICHINCHA, usuario(4L, SeedUsuariosDevRunner.CORREO_RESPONSABLE_PICHINCHA));
        mapa.put(SeedUsuariosDevRunner.CORREO_RESPONSABLE_IMBABURA, usuario(5L, SeedUsuariosDevRunner.CORREO_RESPONSABLE_IMBABURA));
        mapa.put(SeedUsuariosDevRunner.CORREO_RESPONSABLE_CHIMBORAZO, usuario(6L, SeedUsuariosDevRunner.CORREO_RESPONSABLE_CHIMBORAZO));
        mapa.put(SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY, usuario(7L, SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY));
        mapa.put(SeedUsuariosDevRunner.CORREO_RESPONSABLE_LOJA, usuario(8L, SeedUsuariosDevRunner.CORREO_RESPONSABLE_LOJA));
        return mapa;
    }

    private void configurarCincoComunidadesYHuertos(
            Map<String, Usuario> usuarios,
            Map<Long, Comunidad> comunidadesPorResponsable,
            Map<Long, Huerto> huertosPorComunidad) {
        List<String> correos = List.of(
                SeedUsuariosDevRunner.CORREO_RESPONSABLE_PICHINCHA,
                SeedUsuariosDevRunner.CORREO_RESPONSABLE_IMBABURA,
                SeedUsuariosDevRunner.CORREO_RESPONSABLE_CHIMBORAZO,
                SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY,
                SeedUsuariosDevRunner.CORREO_RESPONSABLE_LOJA);
        long id = 10L;
        for (String correo : correos) {
            Usuario resp = usuarios.get(correo);
            Comunidad c = new Comunidad();
            c.setId(id);
            c.setResponsable(resp);
            Huerto h = new Huerto();
            h.setId(id + 100);
            h.setComunidad(c);
            comunidadesPorResponsable.put(resp.getId(), c);
            huertosPorComunidad.put(c.getId(), h);
            id++;
        }
    }

    private static Usuario usuario(Long id, String correo) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setCorreo(correo);
        return u;
    }

    private static Planta planta(Long id, String nombreComun) {
        Planta p = new Planta();
        p.setId(id);
        p.setNombreComun(nombreComun);
        return p;
    }

    private SeedDatosDemoDevRunner runner() {
        return new SeedDatosDemoDevRunner(
                usuarioRepository,
                comunidadRepository,
                huertoRepository,
                subhuertoRepository,
                huertoMultimediaRepository,
                plantaRepository,
                bodegaMaterialRepository,
                bodegaHerramientaRepository,
                bodegaAbonoRepository,
                siembraRepository,
                foroHiloRepository,
                foroMensajeRepository,
                RELOJ);
    }
}
