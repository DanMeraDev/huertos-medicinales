package com.huertos.dto;

public record ReferenciaBibliograficaResponse(
        String referenciaApa,
        int totalPlantas,
        int totalSaberes,
        boolean usadoEnCalendarioLunar,
        String detalleUso) {
}
