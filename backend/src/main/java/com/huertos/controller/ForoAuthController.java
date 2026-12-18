package com.huertos.controller;

import com.huertos.dto.RegistrarUsuarioForoRequest;
import com.huertos.dto.UsuarioDetalleResponse;
import com.huertos.service.ForoRegistroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publico/foro")
@RequiredArgsConstructor
@Tag(name = "Foro", description = "Registro público de cuentas del Foro Comunitario")
public class ForoAuthController {

    private final ForoRegistroService foroRegistroService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una cuenta del foro con las tres aceptaciones legales")
    public UsuarioDetalleResponse registrar(@Valid @RequestBody RegistrarUsuarioForoRequest request) {
        return foroRegistroService.registrar(request);
    }
}
