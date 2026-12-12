package com.huertos.service.impl;

import com.huertos.dto.RankingComunidadResponse;
import com.huertos.dto.RankingMiembroResponse;
import com.huertos.mapper.RankingMapper;
import com.huertos.model.Comunidad;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.Huerto;
import com.huertos.model.Miembro;
import com.huertos.model.TipoHuerto;
import com.huertos.repository.ComunidadMiembroRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.HuertoRepository;
import com.huertos.repository.MiembroInsigniaRepository;
import com.huertos.repository.MiembroRepository;
import com.huertos.service.RankingService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RankingServiceImpl implements RankingService {

    private static final Comparator<EntradaRanking> ORDEN_RANKING = Comparator
            .comparing(EntradaRanking::puntajeNormalizado, Comparator.reverseOrder())
            .thenComparing(e -> e.comunidad().getPuntosComunidad(), Comparator.reverseOrder())
            .thenComparing(e -> e.comunidad().getCreadoEn(), Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(e -> e.comunidad().getId(), Comparator.nullsLast(Comparator.naturalOrder()));

    private final ComunidadRepository comunidadRepository;
    private final HuertoRepository huertoRepository;
    private final ComunidadMiembroRepository comunidadMiembroRepository;
    private final MiembroRepository miembroRepository;
    private final MiembroInsigniaRepository miembroInsigniaRepository;
    private final RankingMapper rankingMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RankingComunidadResponse> obtenerRankingComunidades(
            TipoHuerto tipoHuerto, DisenoPrincipal disenoPrincipal) {
        List<Comunidad> comunidades = comunidadRepository.findByActivaTrueOrderByPuntosComunidadDescCreadoEnAsc();
        List<EntradaRanking> entradas = new ArrayList<>();

        for (Comunidad comunidad : comunidades) {
            Huerto huerto = huertoRepository.findByComunidadId(comunidad.getId()).orElse(null);
            if (!cumpleFiltros(huerto, tipoHuerto, disenoPrincipal)) {
                continue;
            }
            int miembrosActivos = comunidadMiembroRepository.countMiembrosActivos(comunidad.getId());
            BigDecimal puntajeNormalizado = calcularPuntajeNormalizado(comunidad.getPuntosComunidad(), miembrosActivos);
            entradas.add(new EntradaRanking(comunidad, huerto, miembrosActivos, puntajeNormalizado));
        }

        entradas.sort(ORDEN_RANKING);

        List<RankingComunidadResponse> resultado = new ArrayList<>(entradas.size());
        for (int i = 0; i < entradas.size(); i++) {
            EntradaRanking entrada = entradas.get(i);
            resultado.add(rankingMapper.toResponse(
                    entrada.comunidad(),
                    entrada.huerto(),
                    i + 1,
                    entrada.miembrosActivos(),
                    entrada.puntajeNormalizado()));
        }
        return resultado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RankingMiembroResponse> obtenerRankingMiembros() {
        List<Miembro> miembros = miembroRepository.findByActivoTrueOrderByPuntosTotalesDescCreadoEnAsc();
        List<RankingMiembroResponse> resultado = new ArrayList<>(miembros.size());
        for (int i = 0; i < miembros.size(); i++) {
            Miembro miembro = miembros.get(i);
            long totalInsignias = miembroInsigniaRepository.countByMiembroId(miembro.getId());
            resultado.add(rankingMapper.toResponse(miembro, i + 1, totalInsignias));
        }
        return resultado;
    }

    private static boolean cumpleFiltros(Huerto huerto, TipoHuerto tipoHuerto, DisenoPrincipal disenoPrincipal) {
        if (tipoHuerto != null && (huerto == null || huerto.getTipoHuerto() != tipoHuerto)) {
            return false;
        }
        return disenoPrincipal == null || (huerto != null && huerto.getDisenoPrincipal() == disenoPrincipal);
    }

    private static BigDecimal calcularPuntajeNormalizado(int puntosComunidad, int miembrosActivos) {
        return BigDecimal.valueOf(puntosComunidad)
                .divide(BigDecimal.valueOf(Math.max(1, miembrosActivos)), 2, RoundingMode.HALF_UP);
    }

    private record EntradaRanking(
            Comunidad comunidad,
            Huerto huerto,
            int miembrosActivos,
            BigDecimal puntajeNormalizado) {}
}
