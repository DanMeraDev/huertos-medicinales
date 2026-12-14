package com.huertos.service.impl;

import com.huertos.dto.ReferenciaBibliograficaResponse;
import com.huertos.repository.CalendarioLunarRepository;
import com.huertos.repository.PlantaRepository;
import com.huertos.repository.SaberAncestralRepository;
import com.huertos.service.ReferenciaService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReferenciaServiceImpl implements ReferenciaService {

    private static final String FUENTE_CALENDARIO_MSP =
            "Ministerio de Salud Pública del Ecuador. (2017). Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos. Quito: MSP.";
    private static final String FUENTE_CALENDARIO_MEEUS =
            "Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell.";

    private final PlantaRepository plantaRepository;
    private final SaberAncestralRepository saberAncestralRepository;
    private final CalendarioLunarRepository calendarioLunarRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReferenciaBibliograficaResponse> obtenerReferenciasConsolidadas() {
        Set<String> referencias = new HashSet<>();
        Map<String, Integer> plantasPorFuente = new HashMap<>();
        Map<String, Integer> saberesPorFuente = new HashMap<>();

        for (String fuente : plantaRepository.findDistinctFuentesActivas()) {
            String normalizada = normalizar(fuente);
            if (normalizada != null) {
                referencias.add(normalizada);
                plantasPorFuente.put(normalizada,
                        Math.toIntExact(plantaRepository.countByFuenteInformacionAndActivaTrue(normalizada)));
            }
        }

        for (String fuente : saberAncestralRepository.findDistinctFuentes()) {
            String normalizada = normalizar(fuente);
            if (normalizada != null) {
                referencias.add(normalizada);
                saberesPorFuente.put(normalizada,
                        Math.toIntExact(saberAncestralRepository.countByFuenteInformacion(normalizada)));
            }
        }

        boolean usadoEnCalendario = calendarioLunarRepository.count() > 0;
        if (usadoEnCalendario) {
            referencias.add(FUENTE_CALENDARIO_MSP);
            referencias.add(FUENTE_CALENDARIO_MEEUS);
        }

        return referencias.stream()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .map(fuente -> {
                    int totalPlantas = plantasPorFuente.getOrDefault(fuente, 0);
                    int totalSaberes = saberesPorFuente.getOrDefault(fuente, 0);
                    boolean enCalendario = usadoEnCalendario
                            && (FUENTE_CALENDARIO_MSP.equals(fuente) || FUENTE_CALENDARIO_MEEUS.equals(fuente));
                    return new ReferenciaBibliograficaResponse(fuente, totalPlantas, totalSaberes, enCalendario,
                            detalleUso(totalPlantas, totalSaberes, enCalendario));
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> obtenerSugerenciasFuentes() {
        return obtenerReferenciasConsolidadas().stream()
                .map(ReferenciaBibliograficaResponse::referenciaApa)
                .toList();
    }

    private String normalizar(String fuente) {
        return fuente == null || fuente.isBlank() ? null : fuente.strip();
    }

    private String detalleUso(int totalPlantas, int totalSaberes, boolean usadoEnCalendario) {
        List<String> partes = new ArrayList<>();
        if (totalPlantas == 1) {
            partes.add("1 planta");
        } else if (totalPlantas > 0) {
            partes.add(totalPlantas + " plantas");
        }
        if (totalSaberes == 1) {
            partes.add("1 saber ancestral");
        } else if (totalSaberes > 0) {
            partes.add(totalSaberes + " saberes ancestrales");
        }
        if (usadoEnCalendario) {
            partes.add("Calendario lunar");
        }
        return "Se usa en: " + String.join(" · ", partes);
    }
}
