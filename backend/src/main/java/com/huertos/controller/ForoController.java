package com.huertos.controller;

import com.huertos.dto.CrearHiloForoRequest;
import com.huertos.dto.CrearMensajeForoRequest;
import com.huertos.dto.HiloForoDetalleResponse;
import com.huertos.dto.MensajeForoResponse;
import com.huertos.service.ForoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/foro")
@RequiredArgsConstructor
@Tag(name = "Foro Comunitario", description = "Publicación de consultas y respuestas en el foro por usuarios autenticados")
public class ForoController {

    private final ForoService foroService;

    @PostMapping("/hilos")
    @Operation(summary = "Crea una nueva consulta en el foro comunitario")
    public ResponseEntity<HiloForoDetalleResponse> crearHilo(
            @Valid @RequestBody CrearHiloForoRequest request,
            Authentication authentication) {
        HiloForoDetalleResponse creado = foroService.crearHilo(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/hilos/{id}/mensajes")
    @Operation(summary = "Publica una respuesta en un hilo visible del foro")
    public ResponseEntity<MensajeForoResponse> responderHilo(
            @PathVariable Long id,
            @Valid @RequestBody CrearMensajeForoRequest request,
            Authentication authentication) {
        MensajeForoResponse creado = foroService.responderHilo(authentication.getName(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
