package com.huertos.config;

import com.huertos.model.Comunidad;
import com.huertos.model.ComunidadMiembro;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.FuenteAgua;
import com.huertos.model.Genero;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import com.huertos.model.NivelMiembro;
import com.huertos.model.Rol;
import com.huertos.model.TipoAbono;
import com.huertos.model.TipoCerca;
import com.huertos.model.TipoHuerto;
import com.huertos.model.TipoOrganizacion;
import com.huertos.model.TipoSuelo;
import com.huertos.model.Usuario;
import com.huertos.repository.ComunidadMiembroRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.MiembroRepository;
import com.huertos.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(1)
@RequiredArgsConstructor
public class SeedUsuariosDevRunner implements ApplicationRunner {

    static final String CLAVE_PRUEBA = "Pruebas123!";
    static final String CORREO_TECNICO_SIS = "tecnico.sis@huertos.gob.ec";
    static final String CORREO_TECNICO_MSP = "tecnico.msp@huertos.gob.ec";
    static final String CORREO_USUARIO_FORO = "ciudadano.foro@huertos.gob.ec";
    static final String CORREO_RESPONSABLE_PICHINCHA = "responsable.comunidad@huertos.gob.ec";
    static final String CORREO_RESPONSABLE_IMBABURA = "responsable.imbabura@huertos.gob.ec";
    static final String CORREO_RESPONSABLE_CHIMBORAZO = "responsable.chimborazo@huertos.gob.ec";
    static final String CORREO_RESPONSABLE_AZUAY = "responsable.azuay@huertos.gob.ec";
    static final String CORREO_RESPONSABLE_LOJA = "responsable.loja@huertos.gob.ec";

    private static final List<CuentaSemilla> CUENTAS = List.of(
            new CuentaSemilla(
                    "Tecnico de Sistemas (Pruebas)",
                    "1700000001",
                    LocalDate.of(1990, 1, 15),
                    Genero.OTRO,
                    CORREO_TECNICO_SIS,
                    "0990000001",
                    Rol.TECNICO_SIS),
            new CuentaSemilla(
                    "Tecnico MSP (Pruebas)",
                    "1700000002",
                    LocalDate.of(1991, 5, 20),
                    Genero.FEMENINO,
                    CORREO_TECNICO_MSP,
                    "0990000002",
                    Rol.TECNICO_MSP),
            new CuentaSemilla(
                    "Lucía Andrade",
                    null,
                    LocalDate.of(1995, 4, 18),
                    null,
                    CORREO_USUARIO_FORO,
                    "0990000004",
                    Rol.USUARIO_FORO),
            new CuentaSemilla(
                    "Responsable de Comunidad (Pruebas)",
                    "1700000003",
                    LocalDate.of(1992, 8, 10),
                    Genero.MASCULINO,
                    CORREO_RESPONSABLE_PICHINCHA,
                    "0990000003",
                    Rol.RESPONSABLE_COMUNIDAD),
            new CuentaSemilla(
                    "Segundo Maldonado",
                    "1000000001",
                    LocalDate.of(1985, 3, 12),
                    Genero.MASCULINO,
                    CORREO_RESPONSABLE_IMBABURA,
                    "0990000005",
                    Rol.RESPONSABLE_COMUNIDAD),
            new CuentaSemilla(
                    "María Chimbolema",
                    "0600000001",
                    LocalDate.of(1988, 11, 2),
                    Genero.FEMENINO,
                    CORREO_RESPONSABLE_CHIMBORAZO,
                    "0990000006",
                    Rol.RESPONSABLE_COMUNIDAD),
            new CuentaSemilla(
                    "Carlos Urgilés",
                    "0100000001",
                    LocalDate.of(1984, 7, 25),
                    Genero.MASCULINO,
                    CORREO_RESPONSABLE_AZUAY,
                    "0990000007",
                    Rol.RESPONSABLE_COMUNIDAD),
            new CuentaSemilla(
                    "Rosa Ordóñez",
                    "1100000001",
                    LocalDate.of(1993, 2, 14),
                    Genero.FEMENINO,
                    CORREO_RESPONSABLE_LOJA,
                    "0990000008",
                    Rol.RESPONSABLE_COMUNIDAD));

    private static final List<ComunidadSemilla> COMUNIDADES = List.of(
            new ComunidadSemilla(
                    CORREO_RESPONSABLE_PICHINCHA,
                    "Comunidad San Pedro de Pruebas",
                    TipoOrganizacion.BARRIO,
                    "Pichincha",
                    "Iñaquito",
                    "Av. Amazonas N34-120",
                    "0990000003",
                    360,
                    "Huerto San Pedro de Pruebas",
                    new BigDecimal("-0.1806530"),
                    new BigDecimal("-78.4678340"),
                    2850,
                    "Norte",
                    new BigDecimal("120.00"),
                    TipoHuerto.INTEGRAL,
                    DisenoPrincipal.EN_TIERRA,
                    TipoSuelo.MARGOSO,
                    FuenteAgua.GRIFO_REPOSADO,
                    TipoAbono.COMPOST,
                    TipoCerca.CERCA_VIVA,
                    "Cerca viva de romero y chilca",
                    180,
                    List.of(
                            new MiembroSemilla("1710000001", "Ana", "Quishpe", LocalDate.of(1991, 6, 12), Genero.FEMENINO, "0981000001", NivelMiembro.MAESTRO, 140),
                            new MiembroSemilla("1710000002", "Luis", "Tipán", LocalDate.of(1989, 9, 4), Genero.MASCULINO, "0981000002", NivelMiembro.OFICIAL, 120),
                            new MiembroSemilla("1710000003", "Elena", "Cárdenas", LocalDate.of(1996, 1, 21), Genero.FEMENINO, "0981000003", NivelMiembro.APRENDIZ, 100))),
            new ComunidadSemilla(
                    CORREO_RESPONSABLE_IMBABURA,
                    "Comunidad Yachay Otavalo",
                    TipoOrganizacion.COMITE_LOCAL,
                    "Imbabura",
                    "Jordán",
                    "Calle Bolívar y Sucre",
                    "0990000005",
                    450,
                    "Huerto Medicinal Yachay Otavalo",
                    new BigDecimal("0.2345700"),
                    new BigDecimal("-78.2624800"),
                    2550,
                    "Este",
                    new BigDecimal("150.00"),
                    TipoHuerto.INTEGRAL,
                    DisenoPrincipal.EN_TIERRA,
                    TipoSuelo.LIMOSO,
                    FuenteAgua.VERTIENTE_LLUVIA,
                    TipoAbono.RESTOS_VEGETALES,
                    TipoCerca.MATERIAL_NATURAL,
                    "Cerca de madera de eucalipto",
                    220,
                    List.of(
                            new MiembroSemilla("1010000001", "Inti", "Cachiguango", LocalDate.of(1987, 5, 19), Genero.MASCULINO, "0982000001", NivelMiembro.MAESTRO, 175),
                            new MiembroSemilla("1010000002", "Killa", "Lema", LocalDate.of(1994, 8, 28), Genero.FEMENINO, "0982000002", NivelMiembro.OFICIAL, 150),
                            new MiembroSemilla("1010000003", "José", "Muenala", LocalDate.of(1990, 12, 3), Genero.MASCULINO, "0982000003", NivelMiembro.OFICIAL, 125))),
            new ComunidadSemilla(
                    CORREO_RESPONSABLE_CHIMBORAZO,
                    "Comunidad Sumak Kawsay Riobamba",
                    TipoOrganizacion.COMITE_LOCAL,
                    "Chimborazo",
                    "Licán",
                    "Vía a Licán km 3",
                    "0990000006",
                    220,
                    "Huerto Andino Sumak Kawsay",
                    new BigDecimal("-1.6635500"),
                    new BigDecimal("-78.6546500"),
                    2754,
                    "Noreste",
                    new BigDecimal("90.00"),
                    TipoHuerto.BASICO,
                    DisenoPrincipal.EN_TIERRA,
                    TipoSuelo.ARCILLOSO,
                    FuenteAgua.CANAL,
                    TipoAbono.ESTIERCOL_SECADO,
                    TipoCerca.CERCA_VIVA,
                    "Cerco vivo de chilca y marco",
                    110,
                    List.of(
                            new MiembroSemilla("0610000001", "Manuel", "Guamán", LocalDate.of(1983, 4, 15), Genero.MASCULINO, "0983000001", NivelMiembro.OFICIAL, 120),
                            new MiembroSemilla("0610000002", "Carmen", "Tenelema", LocalDate.of(1992, 10, 8), Genero.FEMENINO, "0983000002", NivelMiembro.APRENDIZ, 100))),
            new ComunidadSemilla(
                    CORREO_RESPONSABLE_AZUAY,
                    "Comunidad Yanuncay Cuenca",
                    TipoOrganizacion.BARRIO,
                    "Azuay",
                    "Baños",
                    "Av. Ricardo Durán 4-25",
                    "0990000007",
                    390,
                    "Huerto Vertical Yanuncay",
                    new BigDecimal("-2.9234100"),
                    new BigDecimal("-79.0558200"),
                    2560,
                    "Oeste",
                    new BigDecimal("60.00"),
                    TipoHuerto.INTEGRAL,
                    DisenoPrincipal.VERTICAL,
                    TipoSuelo.MARGOSO,
                    FuenteAgua.GOTEO,
                    TipoAbono.COMPOST,
                    TipoCerca.MATERIAL_RECICLADO,
                    "Cerramiento con madera reutilizada",
                    195,
                    List.of(
                            new MiembroSemilla("0110000001", "Sofía", "Peralta", LocalDate.of(1993, 7, 17), Genero.FEMENINO, "0984000001", NivelMiembro.MAESTRO, 210),
                            new MiembroSemilla("0110000002", "Diego", "Cordero", LocalDate.of(1988, 2, 22), Genero.MASCULINO, "0984000002", NivelMiembro.OFICIAL, 180))),
            new ComunidadSemilla(
                    CORREO_RESPONSABLE_LOJA,
                    "Comunidad Valle de Vilcabamba",
                    TipoOrganizacion.FAMILIA,
                    "Loja",
                    "Vilcabamba",
                    "Barrio Cucanamá s/n",
                    "0990000008",
                    280,
                    "Huerto Colgante Vilcabamba",
                    new BigDecimal("-4.2608500"),
                    new BigDecimal("-79.2225300"),
                    1540,
                    "Sur",
                    new BigDecimal("45.00"),
                    TipoHuerto.BASICO,
                    DisenoPrincipal.COLGANTE,
                    TipoSuelo.ARENOSO,
                    FuenteAgua.RIO,
                    TipoAbono.PURIN_LIQUIDO,
                    TipoCerca.MATERIAL_NATURAL,
                    "Cerca de caña guadúa",
                    140,
                    List.of(
                            new MiembroSemilla("1110000001", "Patricia", "Rojas", LocalDate.of(1990, 9, 30), Genero.FEMENINO, "0985000001", NivelMiembro.OFICIAL, 155),
                            new MiembroSemilla("1110000002", "Andrés", "Jaramillo", LocalDate.of(1995, 11, 11), Genero.MASCULINO, "0985000002", NivelMiembro.APRENDIZ, 125))));

    private final UsuarioRepository usuarioRepository;
    private final ComunidadRepository comunidadRepository;
    private final HuertoRepository huertoRepository;
    private final MiembroRepository miembroRepository;
    private final ComunidadMiembroRepository comunidadMiembroRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        LocalDateTime ahora = LocalDateTime.now(clock);
        for (CuentaSemilla cuenta : CUENTAS) {
            if (!usuarioRepository.existsByCorreo(cuenta.correo())
                    && (cuenta.identificacion() == null
                            || !usuarioRepository.existsByIdentificacion(cuenta.identificacion()))) {
                usuarioRepository.save(construirUsuario(cuenta, ahora));
            }
        }
        for (ComunidadSemilla spec : COMUNIDADES) {
            asegurarComunidadHuertoYMiembros(spec, ahora);
        }
    }

    private Usuario construirUsuario(CuentaSemilla cuenta, LocalDateTime ahora) {
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(cuenta.nombreCompleto());
        usuario.setIdentificacion(cuenta.identificacion());
        usuario.setFechaNacimiento(cuenta.fechaNacimiento());
        usuario.setGenero(cuenta.genero());
        usuario.setCorreo(cuenta.correo());
        usuario.setTelefono(cuenta.telefono());
        usuario.setPasswordHash(passwordEncoder.encode(CLAVE_PRUEBA));
        usuario.setRequiereCambioClave(false);
        usuario.setRol(cuenta.rol());
        usuario.setActivo(true);
        usuario.setAceptaTerminosEn(ahora);
        usuario.setConsentimientoDatosEn(ahora);
        usuario.setAceptaReglasForoEn(ahora);
        usuario.setCreadoEn(ahora);
        return usuario;
    }

    private void asegurarComunidadHuertoYMiembros(ComunidadSemilla spec, LocalDateTime ahora) {
        usuarioRepository.findByCorreo(spec.correoResponsable()).ifPresent(responsable -> {
            Comunidad comunidad = comunidadRepository.findByResponsableId(responsable.getId()).orElseGet(() -> {
                if (comunidadRepository.existsByNombre(spec.nombreComunidad())) {
                    return null;
                }
                Comunidad creada = comunidadRepository.save(construirComunidad(spec, responsable, ahora));
                huertoRepository.save(construirHuerto(spec, creada));
                return creada;
            });
            if (comunidad != null) {
                asegurarMiembros(comunidad, spec.miembros(), ahora);
            }
        });
    }

    private Comunidad construirComunidad(ComunidadSemilla spec, Usuario responsable, LocalDateTime ahora) {
        Comunidad comunidad = new Comunidad();
        comunidad.setNombre(spec.nombreComunidad());
        comunidad.setTipoOrganizacion(spec.tipoOrganizacion());
        comunidad.setProvincia(spec.provincia());
        comunidad.setParroquia(spec.parroquia());
        comunidad.setDireccion(spec.direccion());
        comunidad.setTelefonoContacto(spec.telefonoContacto());
        comunidad.setCorreoContacto(spec.correoResponsable());
        comunidad.setResponsable(responsable);
        comunidad.setPuntosComunidad(spec.puntosComunidad());
        comunidad.setActiva(true);
        comunidad.setCreadoEn(ahora);
        return comunidad;
    }

    private Huerto construirHuerto(ComunidadSemilla spec, Comunidad comunidad) {
        Huerto huerto = new Huerto();
        huerto.setComunidad(comunidad);
        huerto.setNombreHuerto(spec.nombreHuerto());
        huerto.setLatitud(spec.latitud());
        huerto.setLongitud(spec.longitud());
        huerto.setAltitudMsnm(spec.altitudMsnm());
        huerto.setOrientacion(spec.orientacion());
        huerto.setAreaTotalM2(spec.areaTotalM2());
        huerto.setTipoHuerto(spec.tipoHuerto());
        huerto.setDisenoPrincipal(spec.disenoPrincipal());
        huerto.setTipoSuelo(spec.tipoSuelo());
        huerto.setFuenteAgua(spec.fuenteAgua());
        huerto.setTipoAbono(spec.tipoAbono());
        huerto.setTipoCerca(spec.tipoCerca());
        huerto.setDetalleCerca(spec.detalleCerca());
        huerto.setPuntosHuerto(spec.puntosHuerto());
        huerto.setActivo(true);
        return huerto;
    }

    private void asegurarMiembros(Comunidad comunidad, List<MiembroSemilla> miembros, LocalDateTime ahora) {
        LocalDate fechaIngreso = ahora.toLocalDate().minusDays(45);
        for (MiembroSemilla spec : miembros) {
            Miembro miembro = miembroRepository.findByCedula(spec.cedula())
                    .orElseGet(() -> miembroRepository.save(construirMiembro(spec, ahora)));
            if (comunidadMiembroRepository.findByComunidadIdAndMiembroId(comunidad.getId(), miembro.getId()).isEmpty()) {
                ComunidadMiembro vinculo = new ComunidadMiembro();
                vinculo.setComunidad(comunidad);
                vinculo.setMiembro(miembro);
                vinculo.setActivoEnComunidad(true);
                vinculo.setFechaIngreso(fechaIngreso);
                comunidadMiembroRepository.save(vinculo);
            }
        }
    }

    private Miembro construirMiembro(MiembroSemilla spec, LocalDateTime ahora) {
        Miembro miembro = new Miembro();
        miembro.setCedula(spec.cedula());
        miembro.setNombres(spec.nombres());
        miembro.setApellidos(spec.apellidos());
        miembro.setFechaNacimiento(spec.fechaNacimiento());
        miembro.setGenero(spec.genero());
        miembro.setTelefono(spec.telefono());
        miembro.setNivel(spec.nivel());
        miembro.setPuntosTotales(spec.puntosTotales());
        miembro.setConsentimientoDatos(true);
        miembro.setConsentimientoEn(ahora);
        miembro.setActivo(true);
        miembro.setCreadoEn(ahora);
        return miembro;
    }

    private record CuentaSemilla(
            String nombreCompleto,
            String identificacion,
            LocalDate fechaNacimiento,
            Genero genero,
            String correo,
            String telefono,
            Rol rol) {}

    private record ComunidadSemilla(
            String correoResponsable,
            String nombreComunidad,
            TipoOrganizacion tipoOrganizacion,
            String provincia,
            String parroquia,
            String direccion,
            String telefonoContacto,
            int puntosComunidad,
            String nombreHuerto,
            BigDecimal latitud,
            BigDecimal longitud,
            int altitudMsnm,
            String orientacion,
            BigDecimal areaTotalM2,
            TipoHuerto tipoHuerto,
            DisenoPrincipal disenoPrincipal,
            TipoSuelo tipoSuelo,
            FuenteAgua fuenteAgua,
            TipoAbono tipoAbono,
            TipoCerca tipoCerca,
            String detalleCerca,
            int puntosHuerto,
            List<MiembroSemilla> miembros) {}

    private record MiembroSemilla(
            String cedula,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            Genero genero,
            String telefono,
            NivelMiembro nivel,
            int puntosTotales) {}
}
