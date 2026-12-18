package com.huertos.controller;

import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.HiloForoResumenResponse;
import com.huertos.dto.PaginaResponse;
import com.huertos.model.CategoriaForo;
import com.huertos.service.ForoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/foro")
@RequiredArgsConstructor
@Tag(name = "Foro Comunitario Público", description = "Consulta pública paginada de hilos y respuestas visibles del foro")
public class ForoPublicoController {

    private final ForoService foroService;

    @GetMapping("/hilos")
    @Operation(summary = "Lista hilos visibles del foro de forma paginada con búsqueda y filtro por categoría")
    public PaginaResponse<HiloForoResumenResponse> listarHilos(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CategoriaForo categoria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return foroService.listarHilosPublicos(q, categoria, page, size);
    }

    @GetMapping("/hilos/{id}")
    @Operation(summary = "Obtiene el detalle de un hilo visible y sus respuestas en orden cronológico")
    public HiloForoDetalleResponse obtenerDetalleHilo(@PathVariable Long id) {
        return foroService.obtenerDetalleHiloPublico(id);
    }
}
