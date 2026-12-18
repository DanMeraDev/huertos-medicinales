package com.huertos.controller;

import com.huertos.dto.RankingComunidadResponse;
import com.huertos.dto.RankingMiembroResponse;
import com.huertos.model.DisenoPrincipal;
import com.huertos.model.TipoHuerto;
import com.huertos.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/ranking")
@RequiredArgsConstructor
@Tag(name = "Ranking público")
public class RankingPublicoController {

    private final RankingService rankingService;

    @GetMapping("/comunidades")
    @Operation(summary = "Obtiene el ranking normalizado de comunidades filtrable por tipo y diseño de huerto")
    public List<RankingComunidadResponse> obtenerRankingComunidades(
            @RequestParam(required = false) TipoHuerto tipoHuerto,
            @RequestParam(required = false) DisenoPrincipal disenoPrincipal) {
        return rankingService.obtenerRankingComunidades(tipoHuerto, disenoPrincipal);
    }

    @GetMapping("/miembros")
    @Operation(summary = "Obtiene la tabla de honor y ranking general de voluntarios y miembros")
    public List<RankingMiembroResponse> obtenerRankingMiembros() {
        return rankingService.obtenerRankingMiembros();
    }
}
