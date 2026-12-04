package com.huertos.dto;

public record IngresoAbonoResponse(
        AbonoResponse abono,
        boolean nueva
) {}
