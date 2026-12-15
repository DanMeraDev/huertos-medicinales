package com.huertos.controller;

import com.huertos.dto.HiloForoModeracionDetalleResponse;
import com.huertos.dto.MotivoModeracionRequest;
import com.huertos.dto.PaginaResponse;
import com.huertos.dto.PublicacionModeracionResponse;
import com.huertos.model.EstadoPublicacionesModeracion;
import com.huertos.service.ModeracionForoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Moderación del foro", description = "Ocultación de publicaciones del Foro Comunitario por el Técnico MSP")
@RestController
@RequestMapping("/api/msp/foro")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TECNICO_MSP')")
public class ForoModeracionController {

    private final ModeracionForoService moderacionForoService;

    @GetMapping("/publicaciones")
    @Operation(summary = "Lista las publicaciones del foro para moderación, incluidas las ocultas según el filtro")
    public PaginaResponse<PublicacionModeracionResponse> listarPublicaciones(
            @RequestParam(defaultValue = "TODAS") EstadoPublicacionesModeracion estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return moderacionForoService.listarPublicaciones(estado, page, size);
    }

    @GetMapping("/hilos/{id}")
    @Operation(summary = "Obtiene el detalle de un hilo visible con datos de autor para moderación MSP")
    public HiloForoModeracionDetalleResponse obtenerDetalleHilo(@PathVariable Long id) {
        return moderacionForoService.obtenerDetalleHiloParaModeracion(id);
    }

    @PatchMapping("/hilos/{id}/ocultar")
    @Operation(summary = "Oculta un hilo del foro con motivo auditable")
    public ResponseEntity<Void> ocultarHilo(
            @PathVariable Long id,
            @Valid @RequestBody MotivoModeracionRequest request,
            Authentication authentication) {
        moderacionForoService.ocultarHilo(authentication.getName(), id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/mensajes/{id}/ocultar")
    @Operation(summary = "Oculta una respuesta del foro con motivo auditable")
    public ResponseEntity<Void> ocultarMensaje(
            @PathVariable Long id,
            @Valid @RequestBody MotivoModeracionRequest request,
            Authentication authentication) {
        moderacionForoService.ocultarMensaje(authentication.getName(), id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/usuarios/{id}/suspender")
    @Operation(summary = "Suspende una cuenta de usuario del foro con motivo auditable")
    public ResponseEntity<Void> suspenderUsuarioForo(
            @PathVariable Long id,
            @Valid @RequestBody MotivoModeracionRequest request,
            Authentication authentication) {
        moderacionForoService.suspenderUsuarioForo(authentication.getName(), id, request);
        return ResponseEntity.noContent().build();
    }
}
