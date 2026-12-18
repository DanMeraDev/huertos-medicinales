package com.huertos.controller;

import com.huertos.dto.MedioHuertoResponse;
import com.huertos.dto.RegistrarVideoHuertoRequest;
import com.huertos.service.HuertoGaleriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/comunidad/huerto/galeria")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
@Tag(name = "Galería del Huerto", description = "Gestión de fotografías y videos de YouTube de la galería del huerto comunitario")
public class HuertoGaleriaController {

    private final HuertoGaleriaService huertoGaleriaService;

    @GetMapping
    @Operation(summary = "Lista los elementos multimedia del huerto del responsable autenticado")
    public List<MedioHuertoResponse> listarMiGaleria(Authentication authentication) {
        return huertoGaleriaService.listarMiGaleria(authentication.getName());
    }

    @PostMapping(value = "/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Sube una fotografía JPG, PNG o WEBP a la galería del huerto")
    public ResponseEntity<MedioHuertoResponse> subirFoto(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "descripcion", required = false)
            @Size(max = 200, message = "La descripción admite hasta 200 caracteres") String descripcion,
            Authentication authentication) {
        MedioHuertoResponse creado = huertoGaleriaService.subirFoto(authentication.getName(), archivo, descripcion);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/videos")
    @Operation(summary = "Agrega un video de YouTube a la galería del huerto")
    public ResponseEntity<MedioHuertoResponse> registrarVideo(
            @Valid @RequestBody RegistrarVideoHuertoRequest request,
            Authentication authentication) {
        MedioHuertoResponse creado = huertoGaleriaService.registrarVideo(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un elemento multimedia de la galería del huerto")
    public void eliminar(@PathVariable Long id, Authentication authentication) {
        huertoGaleriaService.eliminar(authentication.getName(), id);
    }
}
