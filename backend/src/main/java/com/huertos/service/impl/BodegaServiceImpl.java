package com.huertos.service.impl;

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
import com.huertos.exception.ConflictoException;
import com.huertos.exception.RecursoNoEncontradoException;
import com.huertos.exception.ReglaNegocioException;
import com.huertos.mapper.BodegaMapper;
import com.huertos.model.BajaMaterialVegetal;
import com.huertos.model.BodegaAbono;
import com.huertos.model.BodegaHerramienta;
import com.huertos.model.BodegaMaterialVegetal;
import com.huertos.model.CategoriaAbono;
import com.huertos.model.CategoriaHerramienta;
import com.huertos.model.Comunidad;
import com.huertos.model.Planta;
import com.huertos.model.UnidadAbono;
import com.huertos.repository.BajaMaterialVegetalRepository;
import com.huertos.repository.BodegaAbonoRepository;
import com.huertos.repository.BodegaHerramientaRepository;
import com.huertos.repository.BodegaMaterialVegetalRepository;
import com.huertos.repository.ComunidadRepository;
import com.huertos.repository.PlantaRepository;
import com.huertos.service.BodegaService;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BodegaServiceImpl implements BodegaService {

    private static final int LONGITUD_MINIMA_BUSQUEDA = 2;

    private final BodegaMaterialVegetalRepository bodegaRepository;
    private final BodegaHerramientaRepository bodegaHerramientaRepository;
    private final BodegaAbonoRepository bodegaAbonoRepository;
    private final ComunidadRepository comunidadRepository;
    private final PlantaRepository plantaRepository;
    private final BajaMaterialVegetalRepository bajaMaterialVegetalRepository;
    private final BodegaMapper bodegaMapper;

    @Override
    @Transactional
    public BajaMaterialResponse registrarBajaMaterial(Long bodegaMaterialId, RegistrarBajaMaterialRequest request, String correoResponsable) {
        BodegaMaterialVegetal material = bodegaRepository.findById(bodegaMaterialId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El material vegetal indicado no existe en bodega"));

        validarAccesoComunidad(material.getComunidad().getId(), correoResponsable, false);

        if (request.cantidadBaja().compareTo(material.getCantidadDisponible()) > 0) {
            throw new ReglaNegocioException("La cantidad a dar de baja supera el stock disponible en bodega");
        }

        material.setCantidadDisponible(material.getCantidadDisponible().subtract(request.cantidadBaja()));
        bodegaRepository.save(material);

        BajaMaterialVegetal baja = new BajaMaterialVegetal();
        baja.setBodegaMaterial(material);
        baja.setCantidadBaja(request.cantidadBaja());
        baja.setCausa(request.causaFracaso());
        baja.setObservacion(request.observacion());

        BajaMaterialVegetal guardada = bajaMaterialVegetalRepository.save(baja);
        return bodegaMapper.toBajaMaterialResponse(guardada);
    }

    @Override
    @Transactional
    public MaterialVegetalResponse registrarIngresoMaterial(Long comunidadId, RegistrarMaterialVegetalRequest request) {
        Comunidad comunidad = comunidadRepository.findById(comunidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La comunidad indicada no existe"));

        Planta planta = plantaRepository.findByIdAndActivaTrue(request.plantaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La planta seleccionada no existe en el catálogo"));

        BodegaMaterialVegetal material = new BodegaMaterialVegetal();
        material.setComunidad(comunidad);
        material.setPlanta(planta);
        material.setTipoMaterial(request.tipoMaterial());
        material.setCantidadDisponible(request.cantidad());
        material.setUnidadMedida(request.unidadMedida());
        material.setLoteOrigen(request.loteOrigen());
        material.setFechaIngreso(request.fechaIngreso());
        material.setActivo(true);

        BodegaMaterialVegetal guardado = bodegaRepository.save(material);
        return bodegaMapper.toMaterialVegetalResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Long obtenerComunidadIdPorCorreo(String correo) {
        return comunidadRepository.findByResponsableCorreo(correo)
                .map(Comunidad::getId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una comunidad asociada al usuario"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialVegetalResponse> listarMaterialPorComunidad(Long comunidadId) {
        List<BodegaMaterialVegetal> materiales = bodegaRepository
                .findByComunidadIdAndActivoTrueOrderByPlantaNombreComunAsc(comunidadId);
        return bodegaMapper.toListMaterialVegetalResponse(materiales);
    }

    @Override
    @Transactional(readOnly = true)
    public void validarAccesoComunidad(Long comunidadId, String correo, boolean esTecnico) {
        if (esTecnico) {
            return;
        }
        Long comunidadAsignadaId = obtenerComunidadIdPorCorreo(correo);
        if (!comunidadAsignadaId.equals(comunidadId)) {
            throw new AccessDeniedException("No tiene permisos para consultar el inventario de otra comunidad");
        }
    }

    @Override
    @Transactional
    public void descontarStockPorSiembra(Long bodegaMaterialId, BigDecimal cantidadSembrada) {
        BodegaMaterialVegetal material = bodegaRepository.findByIdAndActivoTrue(bodegaMaterialId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El material vegetal especificado no existe en la bodega de la comunidad"));

        if (cantidadSembrada.compareTo(material.getCantidadDisponible()) > 0) {
            throw new ReglaNegocioException("Stock insuficiente en bodega para realizar la siembra. Disponible: "
                    + material.getCantidadDisponible() + ", Solicitado: " + cantidadSembrada);
        }

        material.setCantidadDisponible(material.getCantidadDisponible().subtract(cantidadSembrada));
        bodegaRepository.save(material);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HerramientaResponse> buscarCoincidenciasHerramienta(String correo, CategoriaHerramienta categoria, String texto) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        String textoNormalizado = normalizarNombre(texto);
        if (textoNormalizado.length() < LONGITUD_MINIMA_BUSQUEDA) {
            return List.of();
        }
        return bodegaHerramientaRepository
                .findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(comunidadId, categoria, textoNormalizado)
                .stream()
                .map(bodegaMapper::toHerramientaResponse)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public IngresoHerramientaResponse registrarIngresoHerramienta(String correo, RegistrarIngresoHerramientaRequest request) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        String nombre = normalizarNombre(request.nombre());
        return bodegaHerramientaRepository.findByComunidadIdAndCategoriaAndNombre(comunidadId, request.categoria(), nombre)
                .map(existente -> sumarIngreso(existente, request.cantidadIngreso()))
                .orElseGet(() -> crearHerramienta(comunidadId, request.categoria(), nombre, request.cantidadIngreso()));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public HerramientaResponse reducirCantidadHerramienta(
            String correo, Long herramientaId, ReducirCantidadHerramientaRequest request) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        BodegaHerramienta herramienta = bodegaHerramientaRepository.findByIdAndComunidadId(herramientaId, comunidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La herramienta o implemento no existe en la bodega de tu comunidad"));
        if (request.cantidadReducir() > herramienta.getCantidad()) {
            throw new ReglaNegocioException(
                    "Solo hay " + herramienta.getCantidad() + " en bodega. No se puede reducir más de esa cantidad");
        }
        herramienta.setCantidad(herramienta.getCantidad() - request.cantidadReducir());
        bodegaHerramientaRepository.flush();
        return bodegaMapper.toHerramientaResponse(herramienta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HerramientaResponse> listarHerramientasPorComunidad(Long comunidadId) {
        return bodegaMapper.toHerramientaResponseList(
                bodegaHerramientaRepository.findByComunidadIdOrderByNombreAsc(comunidadId));
    }

    private IngresoHerramientaResponse sumarIngreso(BodegaHerramienta herramienta, Integer cantidadIngreso) {
        herramienta.setCantidad(herramienta.getCantidad() + cantidadIngreso);
        bodegaHerramientaRepository.flush();
        return new IngresoHerramientaResponse(bodegaMapper.toHerramientaResponse(herramienta), false);
    }

    private IngresoHerramientaResponse crearHerramienta(
            Long comunidadId, CategoriaHerramienta categoria, String nombre, Integer cantidadIngreso) {
        BodegaHerramienta herramienta = new BodegaHerramienta();
        herramienta.setComunidad(comunidadRepository.getReferenceById(comunidadId));
        herramienta.setCategoria(categoria);
        herramienta.setNombre(nombre);
        herramienta.setCantidad(cantidadIngreso);
        try {
            BodegaHerramienta guardada = bodegaHerramientaRepository.saveAndFlush(herramienta);
            return new IngresoHerramientaResponse(bodegaMapper.toHerramientaResponse(guardada), true);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictoException("Esta herramienta se acaba de registrar. Vuelve a buscarla para sumar el ingreso");
        }
    }

    private String normalizarNombre(String nombre) {
        return nombre.strip().replaceAll("\\s+", " ");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AbonoResponse> buscarCoincidenciasAbono(String correo, CategoriaAbono categoria, String texto) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        String textoNormalizado = normalizarNombre(texto);
        if (textoNormalizado.length() < LONGITUD_MINIMA_BUSQUEDA) {
            return List.of();
        }
        return bodegaAbonoRepository
                .findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(
                        comunidadId, categoria, textoNormalizado)
                .stream()
                .map(bodegaMapper::toAbonoResponse)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public IngresoAbonoResponse registrarIngresoAbono(String correo, RegistrarIngresoAbonoRequest request) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        String nombre = normalizarNombre(request.nombre());
        String descripcion = normalizarDescripcion(request.descripcion());
        return bodegaAbonoRepository.findByComunidadIdAndCategoriaAndNombre(comunidadId, request.categoria(), nombre)
                .map(existente -> sumarIngresoAbono(existente, request.cantidadIngreso()))
                .orElseGet(() -> crearAbono(comunidadId, request, nombre, descripcion));
    }

    private IngresoAbonoResponse sumarIngresoAbono(BodegaAbono abono, BigDecimal cantidadIngreso) {
        abono.setCantidad(abono.getCantidad().add(cantidadIngreso));
        bodegaAbonoRepository.flush();
        return new IngresoAbonoResponse(bodegaMapper.toAbonoResponse(abono), false);
    }

    private IngresoAbonoResponse crearAbono(
            Long comunidadId, RegistrarIngresoAbonoRequest request, String nombre, String descripcion) {
        BodegaAbono abono = new BodegaAbono();
        abono.setComunidad(comunidadRepository.getReferenceById(comunidadId));
        abono.setCategoria(request.categoria());
        abono.setNombre(nombre);
        abono.setUnidad(request.unidad());
        abono.setDescripcion(descripcion);
        abono.setCantidad(request.cantidadIngreso());
        try {
            BodegaAbono guardado = bodegaAbonoRepository.saveAndFlush(abono);
            return new IngresoAbonoResponse(bodegaMapper.toAbonoResponse(guardado), true);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictoException(
                    "Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso");
        }
    }

    private String normalizarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        return descripcion.strip();
    }
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AbonoResponse reducirCantidadAbono(String correo, Long abonoId, ReducirCantidadAbonoRequest request) {
        Long comunidadId = obtenerComunidadIdPorCorreo(correo);
        BodegaAbono abono = bodegaAbonoRepository.findByIdAndComunidadId(abonoId, comunidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El abono o compost no existe en la bodega de tu comunidad"));
        if (request.cantidadReducir().compareTo(abono.getCantidad()) > 0) {
            String unidad = abono.getUnidad() == UnidadAbono.KILOGRAMOS ? "kg" : "L";
            String cantidad = abono.getCantidad().stripTrailingZeros().toPlainString();
            throw new ReglaNegocioException(
                    "Solo hay " + cantidad + " " + unidad + " en bodega. No se puede reducir más de esa cantidad");
        }
        abono.setCantidad(abono.getCantidad().subtract(request.cantidadReducir()));
        bodegaAbonoRepository.flush();
        return bodegaMapper.toAbonoResponse(abono);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AbonoResponse> listarAbonosPorComunidad(Long comunidadId) {
        return bodegaMapper.toAbonoResponseList(bodegaAbonoRepository.findByComunidadIdOrderByNombreAsc(comunidadId));
    }
}
