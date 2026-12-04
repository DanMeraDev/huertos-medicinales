package com.huertos.service.impl;

import com.huertos.dto.PasoChecklistResponse;
import com.huertos.dto.SaberAncestralDetalleResponse;
import com.huertos.dto.SaberAncestralResumenResponse;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.mapper.ActividadChecklistMapper;
import com.huertos.mapper.SaberAncestralMapper;
import com.huertos.repository.SaberAncestralRepository;
import com.huertos.repository.SaberPasoChecklistRepository;
import com.huertos.service.SaberAncestralService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaberAncestralServiceImpl implements SaberAncestralService {

    private final SaberAncestralRepository saberAncestralRepository;
    private final SaberPasoChecklistRepository saberPasoChecklistRepository;
    private final SaberAncestralMapper saberAncestralMapper;
    private final ActividadChecklistMapper actividadChecklistMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SaberAncestralResumenResponse> listarRutaSaberes() {
        return saberAncestralRepository.findAllByOrderByOrdenPasoAsc().stream()
                .map(saberAncestralMapper::toSaberAncestralResumenResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SaberAncestralDetalleResponse obtenerPorId(Long id) {
        return saberAncestralRepository.findById(id)
                .map(saberAncestralMapper::toSaberAncestralDetalleResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El saber ancestral solicitado no fue encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PasoChecklistResponse> listarPasosChecklist(Long saberId) {
        if (!saberAncestralRepository.existsById(saberId)) {
            throw new RecursoNoEncontradoException("El saber ancestral solicitado no fue encontrado");
        }

        return saberPasoChecklistRepository.findBySaberAncestralIdOrderByOrdenAsc(saberId).stream()
                .map(actividadChecklistMapper::toPasoChecklistResponse)
                .toList();
    }
}
