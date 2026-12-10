package com.huertos.controller;

import com.huertos.dto.ReferenciaBibliograficaResponse;
import com.huertos.service.ReferenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Referencias bibliográficas", description = "Consulta pública de fuentes y citas bibliográficas en formato APA")
@RestController
@RequestMapping("/api/publico/referencias")
@RequiredArgsConstructor
public class ReferenciaPublicoController {

    private final ReferenciaService referenciaService;

    @Operation(summary = "Devuelve las fuentes bibliográficas usadas en el sistema con su detalle de uso")
    @GetMapping
    public List<ReferenciaBibliograficaResponse> listarReferencias() {
        return referenciaService.obtenerReferenciasConsolidadas();
    }

    @Operation(summary = "Devuelve las fuentes bibliográficas existentes para sugerirlas en los formularios de plantas")
    @GetMapping("/sugerencias")
    public List<String> listarSugerenciasFuentes() {
        return referenciaService.obtenerSugerenciasFuentes();
    }
}
