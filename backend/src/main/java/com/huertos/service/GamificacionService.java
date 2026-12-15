package com.huertos.service;

import com.huertos.model.NivelMiembro;

public interface GamificacionService {

    /**
     * Acredita los puntos comunitarios e individuales correspondientes a una actividad
     * ancestral aprobada por el Técnico MSP y evalúa ascensos de nivel.
     *
     * @param actividadId identificador de la actividad ancestral verificada
     */
    void procesarPuntosActividadMsp(Long actividadId);

    /**
     * Evalúa y actualiza el nivel del miembro según sus puntos individuales acumulados.
     *
     * @param miembroId identificador del miembro evaluado
     * @return nivel resultante del miembro tras la evaluación
     */
    NivelMiembro evaluarAscensoNivel(Long miembroId);

    /**
     * Otorga la insignia oficial de reconocimiento comunitario asociada a una actividad verificada.
     *
     * @param actividadId identificador de la actividad ancestral
     */
    void otorgarInsigniaOficial(Long actividadId);

    /**
     * Calcula y acredita puntos de una actividad cotidiana comunitaria exclusivamente
     * a la cuenta del miembro voluntario, evaluando su ascenso de nivel y desbloqueando
     * el talento comunitario en caso de alcanzar la meta de repeticiones acumuladas.
     *
     * @param registroActividadId identificador del registro de actividad cotidiana
     */
    void procesarActividadCotidiana(Long registroActividadId);
}
