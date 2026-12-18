package com.huertos.config;

import com.huertos.model.BodegaAbono;
import com.huertos.model.BodegaHerramienta;
import com.huertos.model.BodegaMaterialVegetal;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.CategoriaForo;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.model.CausaFracaso;
import com.huertos.model.Comunidad;
import com.huertos.model.EstadoCultivo;
import com.huertos.model.FaseLunar;
import com.huertos.model.ForoHilo;
import com.huertos.model.ForoMensaje;
import com.huertos.model.Huerto;
import com.huertos.model.HuertoMultimedia;
import com.huertos.model.Planta;
import com.huertos.model.Siembra;
import com.huertos.model.Subhuerto;
import com.huertos.model.SubtipoSubhuerto;
import com.huertos.model.TipoMaterialVegetal;
import com.huertos.model.TipoMedioHuerto;
import com.huertos.model.UnidadAbono;
import com.huertos.model.UnidadMedida;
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
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(2)
@RequiredArgsConstructor
public class SeedDatosDemoDevRunner implements ApplicationRunner {

    private static final String YOUTUBE_VIDEO_DEMO = "uMI7kSW8JDI";

    private static final List<ComunidadDemoSpec> COMUNIDADES_DEMO = List.of(
            new ComunidadDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_PICHINCHA,
                    "huertos/pichincha-san-pedro.jpg",
                    "Camas elevadas y surcos de manzanilla, romero y menta en Quito",
                    "Recorrido por las prácticas del huerto medicinal comunitario",
                    List.of(
                            new SubhuertoSpec("Zona Aromáticas Norte", SubtipoSubhuerto.SURCOS_WACHU, new BigDecimal("40.00")),
                            new SubhuertoSpec("Terrazas Medicinales", SubtipoSubhuerto.TERRAZAS_ANTI, new BigDecimal("35.00"))),
                    List.of(
                            new MaterialSpec("Manzanilla", TipoMaterialVegetal.SEMILLAS, new BigDecimal("120.00"), UnidadMedida.GRAMOS, "Intercambio comunitario Pichincha"),
                            new MaterialSpec("Romero", TipoMaterialVegetal.ESQUEJES, new BigDecimal("30.00"), UnidadMedida.UNIDADES, "Vivero parroquial Iñaquito"),
                            new MaterialSpec("Menta", TipoMaterialVegetal.PLANTULAS, new BigDecimal("25.00"), UnidadMedida.UNIDADES, "Banco comunitario Quito"),
                            new MaterialSpec("Toronjil", TipoMaterialVegetal.PLANTULAS, new BigDecimal("20.00"), UnidadMedida.UNIDADES, "Minga barrial San Pedro")),
                    List.of(
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Azadón de mango corto", 4),
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Tijera de podar", 3),
                            new HerramientaSpec(CategoriaHerramienta.IMPLEMENTO, "Regadera de 10 litros", 5)),
                    List.of(
                            new AbonoSpec(CategoriaAbono.COMPOST, "Compost vegetal maduro", UnidadAbono.KILOGRAMOS, new BigDecimal("45.00"), "Compost elaborado con restos vegetales del barrio"),
                            new AbonoSpec(CategoriaAbono.ABONO_ORGANICO, "Biol fermentado", UnidadAbono.LITROS, new BigDecimal("18.50"), "Biofertilizante líquido preparado en la comunidad")),
                    List.of(
                            new SiembraSpec(0, 0, new BigDecimal("15.00"), 5, FaseLunar.WINAK_KILLA_CRECIENTE, EstadoCultivo.SEMBRADO, null, null),
                            new SiembraSpec(0, 1, new BigDecimal("8.00"), 18, FaseLunar.PURA_KILLA_LLENA, EstadoCultivo.EN_CRECIMIENTO, null, null),
                            new SiembraSpec(1, 2, new BigDecimal("10.00"), 42, FaseLunar.WANUK_KILLA_MENGUANTE, EstadoCultivo.COSECHADO, null, null),
                            new SiembraSpec(1, 3, new BigDecimal("6.00"), 30, FaseLunar.YANA_KILLA_OSCURA, EstadoCultivo.PERDIDO, CausaFracaso.HELADA_CLIMA_EXTREMO, "Helada nocturna afectó las plántulas jóvenes"))),
            new ComunidadDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_IMBABURA,
                    "huertos/imbabura-otavalo.jpg",
                    "Surcos andinos de llantén, toronjil y hierbas aromáticas en Otavalo",
                    "Video educativo sobre cuidado de huertos medicinales",
                    List.of(
                            new SubhuertoSpec("Camellones Andinos", SubtipoSubhuerto.CAMELLONES_INKA_WACHU, new BigDecimal("60.00")),
                            new SubhuertoSpec("Surcos de Infusiones", SubtipoSubhuerto.SURCOS_WACHU, new BigDecimal("45.00"))),
                    List.of(
                            new MaterialSpec("Llantén", TipoMaterialVegetal.SEMILLAS, new BigDecimal("95.00"), UnidadMedida.GRAMOS, "Semillero tradicional Otavalo"),
                            new MaterialSpec("Manzanilla", TipoMaterialVegetal.PLANTULAS, new BigDecimal("35.00"), UnidadMedida.UNIDADES, "Vivero comunitario Jordán")),
                    List.of(
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Pala de trasplante", 6),
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Rastrillo metálico", 3),
                            new HerramientaSpec(CategoriaHerramienta.IMPLEMENTO, "Guantes de jardinería", 10)),
                    List.of(
                            new AbonoSpec(CategoriaAbono.COMPOST, "Compost de residuos agrícolas", UnidadAbono.KILOGRAMOS, new BigDecimal("60.00"), "Compostera comunitaria Yachay"),
                            new AbonoSpec(CategoriaAbono.ABONO_ORGANICO, "Humus de lombriz", UnidadAbono.KILOGRAMOS, new BigDecimal("25.00"), "Lombricultura local")),
                    List.of(
                            new SiembraSpec(0, 0, new BigDecimal("20.00"), 22, FaseLunar.WINAK_KILLA_CRECIENTE, EstadoCultivo.EN_CRECIMIENTO, null, null),
                            new SiembraSpec(1, 1, new BigDecimal("12.00"), 50, FaseLunar.PURA_KILLA_LLENA, EstadoCultivo.COSECHADO, null, null))),
            new ComunidadDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_CHIMBORAZO,
                    "huertos/chimborazo-riobamba.jpg",
                    "Terrazas de altura con ortiga, valeriana y cerca viva en Riobamba",
                    "Prácticas comunitarias para cultivo en clima andino",
                    List.of(
                            new SubhuertoSpec("Terrazas de Altura", SubtipoSubhuerto.TERRAZAS_ANTI, new BigDecimal("50.00"))),
                    List.of(
                            new MaterialSpec("Ortiga", TipoMaterialVegetal.PLANTULAS, new BigDecimal("28.00"), UnidadMedida.UNIDADES, "Recolección responsable Licán"),
                            new MaterialSpec("Valeriana", TipoMaterialVegetal.SEMILLAS, new BigDecimal("80.00"), UnidadMedida.GRAMOS, "Intercambio provincial Chimborazo")),
                    List.of(
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Azadón andino", 5),
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Hoz de cosecha", 4),
                            new HerramientaSpec(CategoriaHerramienta.IMPLEMENTO, "Canasto de recolección", 6)),
                    List.of(
                            new AbonoSpec(CategoriaAbono.COMPOST, "Compost de altura", UnidadAbono.KILOGRAMOS, new BigDecimal("40.00"), "Mezcla madura con restos de poda"),
                            new AbonoSpec(CategoriaAbono.ABONO_ORGANICO, "Purín de ortiga", UnidadAbono.LITROS, new BigDecimal("12.00"), "Preparado orgánico fortalecedor")),
                    List.of(
                            new SiembraSpec(0, 0, new BigDecimal("10.00"), 8, FaseLunar.WINAK_KILLA_CRECIENTE, EstadoCultivo.SEMBRADO, null, null),
                            new SiembraSpec(0, 1, new BigDecimal("12.00"), 34, FaseLunar.YANA_KILLA_OSCURA, EstadoCultivo.PERDIDO, CausaFracaso.HELADA_CLIMA_EXTREMO, "Descenso brusco de temperatura en madrugada"))),
            new ComunidadDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY,
                    "huertos/azuay-cuenca.jpg",
                    "Estructura vertical de madera con albahaca, menta y cedrón en Cuenca",
                    "Guía audiovisual de huertos medicinales urbanos",
                    List.of(
                            new SubhuertoSpec("Muro Vertical Norte", SubtipoSubhuerto.VERTICAL_PARED, new BigDecimal("25.00")),
                            new SubhuertoSpec("Macetas de Patio", SubtipoSubhuerto.MACETAS_PISO, new BigDecimal("20.00"))),
                    List.of(
                            new MaterialSpec("Albahaca", TipoMaterialVegetal.SEMILLAS, new BigDecimal("65.00"), UnidadMedida.GRAMOS, "Semillero urbano Baños"),
                            new MaterialSpec("Cedrón", TipoMaterialVegetal.ESTACAS, new BigDecimal("18.00"), UnidadMedida.UNIDADES, "Vivero barrial Yanuncay")),
                    List.of(
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Palín manual", 6),
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Tijera de precisión", 4),
                            new HerramientaSpec(CategoriaHerramienta.IMPLEMENTO, "Atomizador foliar", 5)),
                    List.of(
                            new AbonoSpec(CategoriaAbono.COMPOST, "Compost fino para macetas", UnidadAbono.KILOGRAMOS, new BigDecimal("30.00"), "Sustrato tamizado para estructuras verticales"),
                            new AbonoSpec(CategoriaAbono.ABONO_ORGANICO, "Té de compost", UnidadAbono.LITROS, new BigDecimal("15.00"), "Abono líquido para riego por goteo")),
                    List.of(
                            new SiembraSpec(0, 0, new BigDecimal("10.00"), 16, FaseLunar.WINAK_KILLA_CRECIENTE, EstadoCultivo.EN_CRECIMIENTO, null, null),
                            new SiembraSpec(1, 1, new BigDecimal("6.00"), 48, FaseLunar.WANUK_KILLA_MENGUANTE, EstadoCultivo.COSECHADO, null, null))),
            new ComunidadDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_LOJA,
                    "huertos/loja-vilcabamba.jpg",
                    "Macetas colgantes con sábila, matico y paico en Vilcabamba",
                    "Experiencia de huerto medicinal familiar en valle templado",
                    List.of(
                            new SubhuertoSpec("Cestas Colgantes", SubtipoSubhuerto.COLGANTE_TECHO, new BigDecimal("18.00")),
                            new SubhuertoSpec("Llantas Recicladas", SubtipoSubhuerto.LLANTAS_RECICLADAS, new BigDecimal("15.00"))),
                    List.of(
                            new MaterialSpec("Sábila", TipoMaterialVegetal.PLANTULAS, new BigDecimal("22.00"), UnidadMedida.UNIDADES, "Hijuelos del valle de Vilcabamba"),
                            new MaterialSpec("Matico", TipoMaterialVegetal.ESTACAS, new BigDecimal("16.00"), UnidadMedida.UNIDADES, "Intercambio familiar Loja")),
                    List.of(
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Pala de mano", 4),
                            new HerramientaSpec(CategoriaHerramienta.HERRAMIENTA, "Podadora pequeña", 2),
                            new HerramientaSpec(CategoriaHerramienta.IMPLEMENTO, "Manguera de riego", 2)),
                    List.of(
                            new AbonoSpec(CategoriaAbono.COMPOST, "Compost de hojarasca", UnidadAbono.KILOGRAMOS, new BigDecimal("35.00"), "Compost liviano para macetas colgantes"),
                            new AbonoSpec(CategoriaAbono.ABONO_ORGANICO, "Biol de frutas", UnidadAbono.LITROS, new BigDecimal("10.00"), "Fermento orgánico casero")),
                    List.of(
                            new SiembraSpec(0, 0, new BigDecimal("6.00"), 6, FaseLunar.PURA_KILLA_LLENA, EstadoCultivo.SEMBRADO, null, null),
                            new SiembraSpec(1, 1, new BigDecimal("5.00"), 24, FaseLunar.WINAK_KILLA_CRECIENTE, EstadoCultivo.EN_CRECIMIENTO, null, null))));

    private static final List<HiloDemoSpec> HILOS_DEMO = List.of(
            new HiloDemoSpec(
                    SeedUsuariosDevRunner.CORREO_USUARIO_FORO,
                    "¿Cómo proteger la manzanilla de las heladas en la Sierra?",
                    "En nuestro barrio estamos empezando un huerto comunitario sobre los 2800 metros y las madrugadas frías han quemado las hojas jóvenes de manzanilla. ¿Qué prácticas recomiendan para cuidarla sin usar químicos?",
                    CategoriaForo.CULTIVO,
                    72,
                    List.of(
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_PICHINCHA,
                                    "En San Pedro nos funcionó muy bien colocar acolchado de paja seca en la base de los surcos y regar únicamente temprano en la mañana para evitar que el agua se congele en la noche.",
                                    false,
                                    60),
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_TECNICO_MSP,
                                    "Nota técnica MSP: para zonas altas se recomienda ubicar la manzanilla junto a cercas vivas que reduzcan el viento frío, cubrir las plántulas con tela agrícola liviana en noches despejadas y consultar los rangos de altitud en la ficha del catálogo.",
                                    true,
                                    48))),
            new HiloDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_IMBABURA,
                    "Intercambio de esquejes de romero y cedrón en Imbabura",
                    "En la Comunidad Yachay Otavalo tenemos esquejes sanos de romero y estacas de cedrón listas para compartir con otros huertos comunitarios. ¿Alguien tiene experiencia enraizándolos antes del trasplante definitivo?",
                    CategoriaForo.PLANTAS_MEDICINALES,
                    50,
                    List.of(
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY,
                                    "En Cuenca enraizamos el romero en sustrato margoso mezclado con compost tamizado, manteniendo sombra parcial durante los primeros quince días y humedad constante sin encharcar.",
                                    false,
                                    36))),
            new HiloDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_CHIMBORAZO,
                    "Experiencia sembrando llantén y valeriana en luna creciente",
                    "Seguimos los lineamientos del calendario lunar del MSP durante la última minga en Licán y notamos una germinación pareja del llantén. Queremos compartir la experiencia y consultar cómo registran su checklist educativo.",
                    CategoriaForo.SABERES_ANCESTRALES,
                    30,
                    List.of(
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_USUARIO_FORO,
                                    "Qué valiosa experiencia. Revisé la sección de Saberes Ancestrales y el calendario lunar y me ayudó mucho a entender las fases para plantas de hojas y raíces.",
                                    false,
                                    20),
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_TECNICO_MSP,
                                    "Recordatorio educativo MSP: los saberes ancestrales y el calendario lunar acompañan la práctica agroecológica comunitaria, y el uso tradicional de plantas medicinales es complementario y no sustituye la atención médica profesional.",
                                    true,
                                    12))),
            new HiloDemoSpec(
                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_LOJA,
                    "Recomendaciones para empezar un huerto colgante en espacios pequeños",
                    "En Vilcabamba adaptamos cestas colgantes y llantas recicladas para familias con patios reducidos. Si alguna comunidad quiere replicar este diseño, podemos intercambiar recomendaciones sobre drenaje y sustrato liviano.",
                    CategoriaForo.GENERAL,
                    10,
                    List.of(
                            new MensajeDemoSpec(
                                    SeedUsuariosDevRunner.CORREO_RESPONSABLE_AZUAY,
                                    "Excelente iniciativa. En nuestro huerto vertical en Cuenca agregamos grava fina en el fondo de cada maceta y compost liviano para evitar exceso de peso y facilitar el drenaje.",
                                    false,
                                    4))));

    private final UsuarioRepository usuarioRepository;
    private final ComunidadRepository comunidadRepository;
    private final HuertoRepository huertoRepository;
    private final SubhuertoRepository subhuertoRepository;
    private final HuertoMultimediaRepository huertoMultimediaRepository;
    private final PlantaRepository plantaRepository;
    private final BodegaMaterialVegetalRepository bodegaMaterialRepository;
    private final BodegaHerramientaRepository bodegaHerramientaRepository;
    private final BodegaAbonoRepository bodegaAbonoRepository;
    private final SiembraRepository siembraRepository;
    private final ForoHiloRepository foroHiloRepository;
    private final ForoMensajeRepository foroMensajeRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        LocalDateTime ahora = LocalDateTime.now(clock);
        Map<String, Planta> plantasPorNombre = cargarPlantasPorNombre();
        for (ComunidadDemoSpec spec : COMUNIDADES_DEMO) {
            poblarComunidad(spec, plantasPorNombre, ahora);
        }
        poblarForo(ahora);
    }

    private Map<String, Planta> cargarPlantasPorNombre() {
        Map<String, Planta> mapa = new HashMap<>();
        for (Planta planta : plantaRepository.findAll()) {
            if (planta.getNombreComun() != null) {
                mapa.putIfAbsent(planta.getNombreComun(), planta);
            }
        }
        return mapa;
    }

    private void poblarComunidad(ComunidadDemoSpec spec, Map<String, Planta> plantasPorNombre, LocalDateTime ahora) {
        usuarioRepository.findByCorreo(spec.correoResponsable())
                .flatMap(resp -> comunidadRepository.findByResponsableId(resp.getId()))
                .ifPresent(comunidad -> huertoRepository.findByComunidadId(comunidad.getId())
                        .ifPresent(huerto -> {
                            List<Subhuerto> subhuertos = asegurarSubhuertos(huerto, spec.subhuertos());
                            asegurarGaleria(huerto, spec, ahora);
                            List<BodegaMaterialVegetal> lotes = asegurarMaterialVegetal(
                                    comunidad, spec.materiales(), plantasPorNombre, ahora.toLocalDate());
                            asegurarHerramientas(comunidad, spec.herramientas());
                            asegurarAbonos(comunidad, spec.abonos());
                            asegurarSiembras(comunidad, subhuertos, lotes, spec.siembras(), ahora.toLocalDate());
                        }));
    }

    private List<Subhuerto> asegurarSubhuertos(Huerto huerto, List<SubhuertoSpec> specs) {
        List<Subhuerto> existentes = subhuertoRepository.findByHuertoIdAndActivoTrueOrderByCreadoEnAsc(huerto.getId());
        if (!existentes.isEmpty()) {
            return existentes;
        }
        List<Subhuerto> creados = new ArrayList<>();
        for (SubhuertoSpec spec : specs) {
            Subhuerto subhuerto = new Subhuerto();
            subhuerto.setHuerto(huerto);
            subhuerto.setNombreZona(spec.nombreZona());
            subhuerto.setSubtipo(spec.subtipo());
            subhuerto.setAreaM2(spec.areaM2());
            subhuerto.setActivo(true);
            creados.add(subhuertoRepository.save(subhuerto));
        }
        return creados;
    }

    private void asegurarGaleria(Huerto huerto, ComunidadDemoSpec spec, LocalDateTime ahora) {
        if (huertoMultimediaRepository.countByHuertoId(huerto.getId()) > 0) {
            return;
        }
        HuertoMultimedia foto = new HuertoMultimedia();
        foto.setHuerto(huerto);
        foto.setTipo(TipoMedioHuerto.FOTO);
        foto.setRutaFoto(spec.rutaFoto());
        foto.setDescripcion(spec.descripcionFoto());
        foto.setOrden(1);
        foto.setCreadoEn(ahora.minusDays(5));
        huertoMultimediaRepository.save(foto);

        HuertoMultimedia video = new HuertoMultimedia();
        video.setHuerto(huerto);
        video.setTipo(TipoMedioHuerto.YOUTUBE);
        video.setYoutubeVideoId(YOUTUBE_VIDEO_DEMO);
        video.setDescripcion(spec.descripcionVideo());
        video.setOrden(2);
        video.setCreadoEn(ahora.minusDays(4));
        huertoMultimediaRepository.save(video);
    }

    private List<BodegaMaterialVegetal> asegurarMaterialVegetal(
            Comunidad comunidad,
            List<MaterialSpec> specs,
            Map<String, Planta> plantasPorNombre,
            LocalDate hoy) {
        List<BodegaMaterialVegetal> existentes = bodegaMaterialRepository.findByComunidadIdAndActivoTrue(comunidad.getId());
        if (!existentes.isEmpty() || plantasPorNombre.isEmpty()) {
            return existentes;
        }
        Planta respaldo = plantasPorNombre.values().iterator().next();
        List<BodegaMaterialVegetal> creados = new ArrayList<>();
        for (MaterialSpec spec : specs) {
            BodegaMaterialVegetal lote = new BodegaMaterialVegetal();
            lote.setComunidad(comunidad);
            lote.setPlanta(plantasPorNombre.getOrDefault(spec.nombrePlanta(), respaldo));
            lote.setTipoMaterial(spec.tipoMaterial());
            lote.setCantidadDisponible(spec.cantidad());
            lote.setUnidadMedida(spec.unidadMedida());
            lote.setLoteOrigen(spec.loteOrigen());
            lote.setFechaIngreso(hoy.minusDays(25));
            lote.setActivo(true);
            creados.add(bodegaMaterialRepository.save(lote));
        }
        return creados;
    }

    private void asegurarHerramientas(Comunidad comunidad, List<HerramientaSpec> specs) {
        if (!bodegaHerramientaRepository.findByComunidadIdOrderByNombreAsc(comunidad.getId()).isEmpty()) {
            return;
        }
        for (HerramientaSpec spec : specs) {
            BodegaHerramienta herramienta = new BodegaHerramienta();
            herramienta.setComunidad(comunidad);
            herramienta.setCategoria(spec.categoria());
            herramienta.setNombre(spec.nombre());
            herramienta.setCantidad(spec.cantidad());
            bodegaHerramientaRepository.save(herramienta);
        }
    }

    private void asegurarAbonos(Comunidad comunidad, List<AbonoSpec> specs) {
        if (!bodegaAbonoRepository.findByComunidadIdOrderByNombreAsc(comunidad.getId()).isEmpty()) {
            return;
        }
        for (AbonoSpec spec : specs) {
            BodegaAbono abono = new BodegaAbono();
            abono.setComunidad(comunidad);
            abono.setCategoria(spec.categoria());
            abono.setNombre(spec.nombre());
            abono.setUnidad(spec.unidad());
            abono.setCantidad(spec.cantidad());
            abono.setDescripcion(spec.descripcion());
            bodegaAbonoRepository.save(abono);
        }
    }

    private void asegurarSiembras(
            Comunidad comunidad,
            List<Subhuerto> subhuertos,
            List<BodegaMaterialVegetal> lotes,
            List<SiembraSpec> specs,
            LocalDate hoy) {
        if (subhuertos.isEmpty()
                || lotes.isEmpty()
                || !siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(comunidad.getId())
                        .isEmpty()) {
            return;
        }
        for (SiembraSpec spec : specs) {
            if (spec.indiceSubhuerto() < subhuertos.size() && spec.indiceLote() < lotes.size()) {
                Siembra siembra = new Siembra();
                siembra.setSubhuerto(subhuertos.get(spec.indiceSubhuerto()));
                siembra.setBodegaMaterial(lotes.get(spec.indiceLote()));
                siembra.setCantidadSembrada(spec.cantidadSembrada());
                siembra.setFechaSiembra(hoy.minusDays(spec.diasAtras()));
                siembra.setFaseLunarSiembra(spec.faseLunar());
                siembra.setTuvoAlertaAltitud(false);
                siembra.setEstadoCultivo(spec.estadoCultivo());
                siembra.setCausaPerdida(spec.causaPerdida());
                siembra.setObservacionPerdida(spec.observacionPerdida());
                siembraRepository.save(siembra);
            }
        }
    }

    private void poblarForo(LocalDateTime ahora) {
        if (foroHiloRepository.count() > 0) {
            return;
        }
        for (HiloDemoSpec spec : HILOS_DEMO) {
            usuarioRepository.findByCorreo(spec.correoAutor()).ifPresent(autor -> {
                LocalDateTime fechaHilo = ahora.minusHours(spec.horasAtras());
                ForoHilo hilo = new ForoHilo();
                hilo.setAutor(autor);
                hilo.setTitulo(spec.titulo());
                hilo.setContenido(spec.contenido());
                hilo.setCategoria(spec.categoria());
                hilo.setOculto(false);
                hilo.setCreadoEn(fechaHilo);
                hilo.setActualizadoEn(fechaHilo);
                ForoHilo guardado = foroHiloRepository.save(hilo);
                for (MensajeDemoSpec respuestaSpec : spec.respuestas()) {
                    usuarioRepository.findByCorreo(respuestaSpec.correoAutor()).ifPresent(autorRespuesta -> {
                        ForoMensaje mensaje = new ForoMensaje();
                        mensaje.setHilo(guardado);
                        mensaje.setAutor(autorRespuesta);
                        mensaje.setContenido(respuestaSpec.contenido());
                        mensaje.setEsNotaOficialMsp(respuestaSpec.esNotaOficialMsp());
                        mensaje.setOculto(false);
                        mensaje.setCreadoEn(ahora.minusHours(respuestaSpec.horasAtras()));
                        foroMensajeRepository.save(mensaje);
                    });
                }
            });
        }
    }

    private record ComunidadDemoSpec(
            String correoResponsable,
            String rutaFoto,
            String descripcionFoto,
            String descripcionVideo,
            List<SubhuertoSpec> subhuertos,
            List<MaterialSpec> materiales,
            List<HerramientaSpec> herramientas,
            List<AbonoSpec> abonos,
            List<SiembraSpec> siembras) {}

    private record SubhuertoSpec(String nombreZona, SubtipoSubhuerto subtipo, BigDecimal areaM2) {}

    private record MaterialSpec(
            String nombrePlanta,
            TipoMaterialVegetal tipoMaterial,
            BigDecimal cantidad,
            UnidadMedida unidadMedida,
            String loteOrigen) {}

    private record HerramientaSpec(CategoriaHerramienta categoria, String nombre, int cantidad) {}

    private record AbonoSpec(
            CategoriaAbono categoria,
            String nombre,
            UnidadAbono unidad,
            BigDecimal cantidad,
            String descripcion) {}

    private record SiembraSpec(
            int indiceSubhuerto,
            int indiceLote,
            BigDecimal cantidadSembrada,
            int diasAtras,
            FaseLunar faseLunar,
            EstadoCultivo estadoCultivo,
            CausaFracaso causaPerdida,
            String observacionPerdida) {}

    private record HiloDemoSpec(
            String correoAutor,
            String titulo,
            String contenido,
            CategoriaForo categoria,
            long horasAtras,
            List<MensajeDemoSpec> respuestas) {}

    private record MensajeDemoSpec(
            String correoAutor,
            String contenido,
            boolean esNotaOficialMsp,
            long horasAtras) {}
}
