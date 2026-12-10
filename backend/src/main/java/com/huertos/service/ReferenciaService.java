package com.huertos.service;

import com.huertos.dto.ReferenciaBibliograficaResponse;
import java.util.List;

public interface ReferenciaService {

    /**
     * Consolida las citas bibliográficas APA únicas en todo el sistema, calculando dinámicamente los
     * contadores de entidades asociadas para respaldo de seguridad médica ISO 25010.
     *
     * @return las referencias bibliográficas ordenadas alfabéticamente con su detalle de uso
     */
    List<ReferenciaBibliograficaResponse> obtenerReferenciasConsolidadas();

    /**
     * Devuelve las referencias bibliográficas existentes en el sistema para sugerirlas al momento de
     * registrar o editar una planta.
     *
     * @return las referencias bibliográficas existentes ordenadas alfabéticamente
     */
    List<String> obtenerSugerenciasFuentes();
}
