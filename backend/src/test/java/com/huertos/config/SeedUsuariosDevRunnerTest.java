package com.huertos.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.huertos.model.Comunidad;
import com.huertos.model.ComunidadMiembro;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import com.huertos.model.Rol;
import com.huertos.model.Usuario;
import com.huertos.repository.ComunidadMiembroRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.MiembroRepository;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class SeedUsuariosDevRunnerTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-12T12:00:00Z"), ZoneOffset.UTC);

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ComunidadRepository comunidadRepository;

    @Mock
    private HuertoRepository huertoRepository;

    @Mock
    private MiembroRepository miembroRepository;

    @Mock
    private ComunidadMiembroRepository comunidadMiembroRepository;

    @Test
    void creaCuentasDeLosCincoPerfilesCincoComunidadesHuertosYMiembrosCuandoNoExisten() {
        AtomicLong secuenciaUsuario = new AtomicLong(1);
        AtomicLong secuenciaComunidad = new AtomicLong(10);
        AtomicLong secuenciaMiembro = new AtomicLong(100);
        Map<String, Usuario> usuariosPorCorreo = new HashMap<>();
        Map<Long, Comunidad> comunidadesPorResponsable = new HashMap<>();

        when(usuarioRepository.existsByCorreo(anyString())).thenReturn(false);
        when(usuarioRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(secuenciaUsuario.getAndIncrement());
            usuariosPorCorreo.put(u.getCorreo(), u);
            return u;
        });
        when(usuarioRepository.findByCorreo(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(usuariosPorCorreo.get(inv.getArgument(0))));

        when(comunidadRepository.findByResponsableId(anyLong()))
                .thenAnswer(inv -> Optional.ofNullable(comunidadesPorResponsable.get(inv.getArgument(0))));
        when(comunidadRepository.existsByNombre(anyString())).thenReturn(false);
        when(comunidadRepository.save(any(Comunidad.class))).thenAnswer(inv -> {
            Comunidad c = inv.getArgument(0);
            c.setId(secuenciaComunidad.getAndIncrement());
            comunidadesPorResponsable.put(c.getResponsable().getId(), c);
            return c;
        });

        when(miembroRepository.findByCedula(anyString())).thenReturn(Optional.empty());
        when(miembroRepository.save(any(Miembro.class))).thenAnswer(inv -> {
            Miembro m = inv.getArgument(0);
            m.setId(secuenciaMiembro.getAndIncrement());
            return m;
        });
        when(comunidadMiembroRepository.findByComunidadIdAndMiembroId(anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        runner().run(null);

        ArgumentCaptor<Usuario> usuariosCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository, times(8)).save(usuariosCaptor.capture());

        List<Usuario> usuarios = usuariosCaptor.getAllValues();
        assertThat(usuarios).extracting(Usuario::getRol).contains(
                Rol.TECNICO_SIS, Rol.TECNICO_MSP, Rol.USUARIO_FORO, Rol.RESPONSABLE_COMUNIDAD);
        assertThat(usuarios).filteredOn(u -> u.getRol() == Rol.RESPONSABLE_COMUNIDAD).hasSize(5);
        assertThat(usuarios).allSatisfy(usuario -> {
            assertThat(usuario.isActivo()).isTrue();
            assertThat(usuario.isRequiereCambioClave()).isFalse();
            assertThat(usuario.getAceptaTerminosEn()).isNotNull();
            assertThat(usuario.getConsentimientoDatosEn()).isNotNull();
            assertThat(usuario.getAceptaReglasForoEn()).isNotNull();
            assertThat(passwordEncoder.matches("Pruebas123!", usuario.getPasswordHash())).isTrue();
        });

        ArgumentCaptor<Comunidad> comunidadCaptor = ArgumentCaptor.forClass(Comunidad.class);
        verify(comunidadRepository, times(5)).save(comunidadCaptor.capture());
        assertThat(comunidadCaptor.getAllValues())
                .extracting(Comunidad::getProvincia)
                .containsExactlyInAnyOrder("Pichincha", "Imbabura", "Chimborazo", "Azuay", "Loja");

        ArgumentCaptor<Huerto> huertoCaptor = ArgumentCaptor.forClass(Huerto.class);
        verify(huertoRepository, times(5)).save(huertoCaptor.capture());
        assertThat(huertoCaptor.getAllValues()).allSatisfy(huerto -> {
            assertThat(huerto.getLatitud()).isNotNull();
            assertThat(huerto.getLongitud()).isNotNull();
            assertThat(huerto.getAreaTotalM2()).isPositive();
            assertThat(huerto.isActivo()).isTrue();
        });

        verify(miembroRepository, times(12)).save(any(Miembro.class));
        verify(comunidadMiembroRepository, times(12)).save(any(ComunidadMiembro.class));
    }

    @Test
    void noDuplicaRegistrosCuandoYaExisten() {
        Usuario responsableExistente = new Usuario();
        responsableExistente.setId(3L);
        Comunidad comunidadExistente = new Comunidad();
        comunidadExistente.setId(10L);
        Miembro miembroExistente = new Miembro();
        miembroExistente.setId(100L);

        when(usuarioRepository.existsByCorreo(anyString())).thenReturn(true);
        when(usuarioRepository.findByCorreo(anyString())).thenReturn(Optional.of(responsableExistente));
        when(comunidadRepository.findByResponsableId(3L)).thenReturn(Optional.of(comunidadExistente));
        when(miembroRepository.findByCedula(anyString())).thenReturn(Optional.of(miembroExistente));
        when(comunidadMiembroRepository.findByComunidadIdAndMiembroId(10L, 100L))
                .thenReturn(Optional.of(new ComunidadMiembro()));

        runner().run(null);

        verify(usuarioRepository, never()).save(any());
        verify(comunidadRepository, never()).save(any());
        verify(huertoRepository, never()).save(any());
        verify(miembroRepository, never()).save(any());
        verify(comunidadMiembroRepository, never()).save(any());
    }

    private SeedUsuariosDevRunner runner() {
        return new SeedUsuariosDevRunner(
                usuarioRepository,
                comunidadRepository,
                huertoRepository,
                miembroRepository,
                comunidadMiembroRepository,
                passwordEncoder,
                RELOJ);
    }
}
