package com.huertos.service;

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
import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio para la administración del material vegetal en las bodegas comunitarias.
 */
public interface BodegaService {

    /**
     * Registra la baja de una cantidad de material vegetal en bodega con su causa de fracaso.
     *
     * @param bodegaMaterialId identificador del lote en bodega
     * @param request datos de la baja a registrar
     * @param correoResponsable correo del responsable de la comunidad dueña del lote
     * @return información de la baja registrada
     */
    BajaMaterialResponse registrarBajaMaterial(Long bodegaMaterialId, RegistrarBajaMaterialRequest request, String correoResponsable);

    /**
     * Registra el ingreso de nuevo material vegetal a la bodega de la comunidad.
     *
     * @param comunidadId identificador de la comunidad
     * @param request datos del material vegetal a registrar
     * @return información del material vegetal registrado
     */
    MaterialVegetalResponse registrarIngresoMaterial(Long comunidadId, RegistrarMaterialVegetalRequest request);

    /**
     * Obtiene el identificador de la comunidad asignada al usuario responsable según su correo.
     *
     * @param correo correo electrónico del usuario responsable
     * @return identificador de la comunidad
     */
    Long obtenerComunidadIdPorCorreo(String correo);

    /**
     * Lista el material vegetal activo disponible en la bodega de una comunidad.
     *
     * @param comunidadId identificador de la comunidad
     * @return lista de material vegetal disponible ordenada alfabéticamente por planta
     */
    List<MaterialVegetalResponse> listarMaterialPorComunidad(Long comunidadId);

    /**
     * Valida que el usuario tenga autorización para consultar la comunidad solicitada.
     *
     * @param comunidadId identificador de la comunidad solicitada
     * @param correo correo del usuario
     * @param esTecnico indica si el usuario posee rol técnico supervisor
     */
    void validarAccesoComunidad(Long comunidadId, String correo, boolean esTecnico);

    /**
     * Descuenta existencias de material vegetal de la bodega tras un registro de siembra.
     *
     * @param bodegaMaterialId identificador del material vegetal en bodega
     * @param cantidadSembrada cantidad de material a descontar del inventario
     */
    void descontarStockPorSiembra(Long bodegaMaterialId, BigDecimal cantidadSembrada);

    /**
     * Busca las herramientas o implementos de la comunidad del usuario cuyo nombre contiene el texto escrito.
     * Cada herramienta o implemento tiene un único registro por comunidad, categoría y nombre (sin distinguir
     * mayúsculas, tildes ni espacios sobrantes): el ingreso suma a ese registro o lo crea; nunca hay dos registros
     * con el mismo nombre ni se eliminan registros.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param categoria categoría en la que se busca
     * @param texto texto escrito en el nombre; con menos de 2 caracteres no se busca
     * @return hasta 10 coincidencias ordenadas por nombre, o una lista vacía
     */
    List<HerramientaResponse> buscarCoincidenciasHerramienta(String correo, CategoriaHerramienta categoria, String texto);

    /**
     * Registra el ingreso de una herramienta o implemento en la bodega de la comunidad del usuario.
     * Cada herramienta o implemento tiene un único registro por comunidad, categoría y nombre (sin distinguir
     * mayúsculas, tildes ni espacios sobrantes): el ingreso suma a ese registro o lo crea; nunca hay dos registros
     * con el mismo nombre ni se eliminan registros.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param request categoría, nombre y cantidad de ingreso
     * @return el registro con su cantidad actual y si se creó en este ingreso
     */
    IngresoHerramientaResponse registrarIngresoHerramienta(String correo, RegistrarIngresoHerramientaRequest request);

    /**
     * Reduce la cantidad de una herramienta o implemento de la comunidad del usuario. La cantidad nunca
     * queda por debajo de 0 y el registro nunca se elimina ni se marca como dado de baja; no se guarda motivo ni historial.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param herramientaId identificador de la herramienta o implemento en bodega
     * @param request cantidad a reducir
     * @return el registro actualizado con la cantidad restante
     */
    HerramientaResponse reducirCantidadHerramienta(
            String correo, Long herramientaId, ReducirCantidadHerramientaRequest request);

    /**
     * Busca los abonos o compost de la comunidad del usuario cuyo nombre contiene el texto escrito.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param categoria categoría en la que se busca
     * @param texto texto escrito en el nombre; con menos de 2 caracteres no se busca
     * @return hasta 10 coincidencias ordenadas por nombre, o una lista vacía
     */
    List<AbonoResponse> buscarCoincidenciasAbono(String correo, CategoriaAbono categoria, String texto);

    /**
     * Cada abono o compost tiene un único registro por comunidad, categoría y nombre (sin distinguir
     * mayúsculas, tildes ni espacios sobrantes), con una unidad fija elegida al crearlo: el ingreso suma
     * en esa unidad o crea el registro; la unidad y la descripción no cambian después y los registros
     * nunca se eliminan.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param request categoría, nombre, unidad, descripción opcional y cantidad de ingreso
     * @return el registro con su cantidad actual y si se creó en este ingreso
     */
    IngresoAbonoResponse registrarIngresoAbono(String correo, RegistrarIngresoAbonoRequest request);

    /**
     * Reduce la cantidad de un abono o compost de la comunidad del usuario, en la unidad fija del
     * registro. La cantidad nunca queda por debajo de 0 y el registro nunca se elimina ni se marca
     * como dado de baja; no se guarda motivo ni historial.
     *
     * @param correo correo del responsable autenticado, del que se obtiene su comunidad
     * @param abonoId identificador del abono o compost en bodega
     * @param request cantidad a reducir
     * @return el registro actualizado con la cantidad restante
     */
    AbonoResponse reducirCantidadAbono(String correo, Long abonoId, ReducirCantidadAbonoRequest request);

    /**
     * Lista el registro general de cada herramienta o implemento de la comunidad, ordenado por nombre e incluyendo
     * los que están en 0 (los registros nunca se eliminan). El control de acceso por comunidad se hace antes con
     * validarAccesoComunidad.
     *
     * @param comunidadId identificador de la comunidad
     * @return herramientas e implementos de la comunidad ordenados por nombre
     */
    List<HerramientaResponse> listarHerramientasPorComunidad(Long comunidadId);

    /**
     * Lista el registro general de cada abono o compost de la comunidad con su unidad, ordenado por nombre e
     * incluyendo los que están en 0 (los registros nunca se eliminan). El control de acceso por comunidad se hace
     * antes con validarAccesoComunidad.
     *
     * @param comunidadId identificador de la comunidad
     * @return abonos y compost de la comunidad ordenados por nombre
     */
    List<AbonoResponse> listarAbonosPorComunidad(Long comunidadId);
}
