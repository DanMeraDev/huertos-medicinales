package com.huertos.controller;

import com.huertos.dto.AbonoResponse;
import com.huertos.dto.BajaMaterialResponse;
import com.huertos.dto.HerramientaResponse;
import com.huertos.dto.IngresoAbonoResponse;
import com.huertos.dto.IngresoHerramientaResponse;
import com.huertos.dto.MaterialVegetalResponse;
import com.huertos.dto.ReducirCantidadAbonoRequest;
import com.huertos.dto.ReducirCantidadHerramientaRequest;
import com.huertos.dto.RegistrarBajaMaterialRequest;
import com.huertos.dto.RegistrarIngresoAbonoRequest;
import com.huertos.dto.RegistrarIngresoHerramientaRequest;
import com.huertos.dto.RegistrarMaterialVegetalRequest;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Bodega", description = "Gestión del material vegetal y existencias de bodega comunitaria")
@RestController
@RequestMapping("/api/bodega")
@RequiredArgsConstructor
public class BodegaController {

    private final BodegaService bodegaService;

    @Operation(summary = "Registra la baja de material vegetal con causa de fracaso")
    @PostMapping("/material-vegetal/{id}/bajas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public BajaMaterialResponse registrarBajaMaterial(
            @PathVariable Long id,
            @Valid @RequestBody RegistrarBajaMaterialRequest request,
            Authentication authentication) {
        return bodegaService.registrarBajaMaterial(id, request, authentication.getName());
    }

    @Operation(summary = "Registra el ingreso de nuevo material vegetal a la bodega comunitaria")
    @PostMapping("/material-vegetal")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public MaterialVegetalResponse registrarIngresoMaterial(
            @Valid @RequestBody RegistrarMaterialVegetalRequest request,
            Authentication authentication) {
        return bodegaService.registrarIngresoMaterial(
                bodegaService.obtenerComunidadIdPorCorreo(authentication.getName()), request);
    }

    @Operation(summary = "Consulta el inventario de material vegetal disponible en la bodega de una comunidad")
    @GetMapping("/comunidades/{comunidadId}/material-vegetal")
    @PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")
    public List<MaterialVegetalResponse> listarMaterialPorComunidad(
            @PathVariable Long comunidadId,
            Authentication authentication) {
        boolean esTecnico = authentication.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_TECNICO_MSP"));
        bodegaService.validarAccesoComunidad(comunidadId, authentication.getName(), esTecnico);
        return bodegaService.listarMaterialPorComunidad(comunidadId);
    }

    @Operation(summary = "Consulta el inventario de herramientas e implementos de la bodega de una comunidad")
    @GetMapping("/comunidades/{comunidadId}/herramientas")
    @PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")
    public List<HerramientaResponse> listarHerramientasPorComunidad(
            @PathVariable Long comunidadId,
            Authentication authentication) {
        boolean esTecnico = authentication.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_TECNICO_MSP"));
        bodegaService.validarAccesoComunidad(comunidadId, authentication.getName(), esTecnico);
        return bodegaService.listarHerramientasPorComunidad(comunidadId);
    }

    @Operation(summary = "Consulta el inventario de abonos orgánicos y compost de la bodega de una comunidad")
    @GetMapping("/comunidades/{comunidadId}/abonos")
    @PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")
    public List<AbonoResponse> listarAbonosPorComunidad(
            @PathVariable Long comunidadId,
            Authentication authentication) {
        boolean esTecnico = authentication.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_TECNICO_MSP"));
        bodegaService.validarAccesoComunidad(comunidadId, authentication.getName(), esTecnico);
        return bodegaService.listarAbonosPorComunidad(comunidadId);
    }

    @Operation(summary = "Busca las herramientas o implementos de la comunidad cuyo nombre contiene el texto escrito")
    @GetMapping("/herramientas/coincidencias")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public List<HerramientaResponse> buscarCoincidenciasHerramienta(
            @RequestParam CategoriaHerramienta categoria,
            @RequestParam String texto,
            Authentication authentication) {
        return bodegaService.buscarCoincidenciasHerramienta(authentication.getName(), categoria, texto);
    }

    @Operation(summary = "Registra el ingreso de una herramienta o implemento en la bodega comunitaria")
    @PostMapping("/herramientas/ingresos")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public ResponseEntity<IngresoHerramientaResponse> registrarIngresoHerramienta(
            @Valid @RequestBody RegistrarIngresoHerramientaRequest request,
            Authentication authentication) {
        IngresoHerramientaResponse ingreso = bodegaService.registrarIngresoHerramienta(authentication.getName(), request);
        return ResponseEntity.status(ingreso.nueva() ? HttpStatus.CREATED : HttpStatus.OK).body(ingreso);
    }

    @Operation(summary = "Reduce la cantidad de una herramienta o implemento en la bodega comunitaria")
    @PostMapping("/herramientas/{id}/reducciones")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public HerramientaResponse reducirCantidadHerramienta(
            @PathVariable Long id,
            @Valid @RequestBody ReducirCantidadHerramientaRequest request,
            Authentication authentication) {
        return bodegaService.reducirCantidadHerramienta(authentication.getName(), id, request);
    }

    @Operation(summary = "Busca los abonos o compost de la comunidad cuyo nombre contiene el texto escrito")
    @GetMapping("/abonos/coincidencias")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public List<AbonoResponse> buscarCoincidenciasAbono(
            @RequestParam CategoriaAbono categoria,
            @RequestParam String texto,
            Authentication authentication) {
        return bodegaService.buscarCoincidenciasAbono(authentication.getName(), categoria, texto);
    }

    @Operation(summary = "Registra el ingreso de un abono orgánico o compost en la bodega comunitaria")
    @PostMapping("/abonos/ingresos")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public ResponseEntity<IngresoAbonoResponse> registrarIngresoAbono(
            @Valid @RequestBody RegistrarIngresoAbonoRequest request,
            Authentication authentication) {
        IngresoAbonoResponse ingreso = bodegaService.registrarIngresoAbono(authentication.getName(), request);
        return ResponseEntity.status(ingreso.nueva() ? HttpStatus.CREATED : HttpStatus.OK).body(ingreso);
    }
    @Operation(summary = "Reduce la cantidad de un abono orgánico o compost en la bodega comunitaria")
    @PostMapping("/abonos/{id}/reducciones")
    @PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")
    public AbonoResponse reducirCantidadAbono(
            @PathVariable Long id,
            @Valid @RequestBody ReducirCantidadAbonoRequest request,
            Authentication authentication) {
        return bodegaService.reducirCantidadAbono(authentication.getName(), id, request);
    }
}
