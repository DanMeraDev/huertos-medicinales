package com.huertos.controller;

import com.huertos.dto.PingResponse;
import com.huertos.service.PingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ping")
@RequiredArgsConstructor
@Tag(name = "Diagnóstico", description = "Verificación de disponibilidad del servicio y conexión a base de datos")
public class PingController {

    private final PingService pingService;

    @GetMapping
    @Operation(summary = "Verifica el estado operativo actual del backend")
    public PingResponse ping() {
        return pingService.ping();
    }
}
