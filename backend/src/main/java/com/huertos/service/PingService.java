package com.huertos.service;

import com.huertos.dto.PingResponse;

/** Verifica la disponibilidad y conectividad básica del servicio backend. */
public interface PingService {

    /** Retorna el estado operativo actual del servicio. */
    PingResponse ping();
}
