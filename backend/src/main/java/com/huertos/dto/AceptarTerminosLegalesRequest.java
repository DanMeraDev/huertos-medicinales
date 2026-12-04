package com.huertos.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record AceptarTerminosLegalesRequest(
        @NotNull(message = "Debe aceptar los Términos y Condiciones")
        @AssertTrue(message = "Debe aceptar los Términos y Condiciones")
        Boolean aceptaTerminos,

        @NotNull(message = "Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP")
        @AssertTrue(message = "Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP")
        Boolean consentimientoDatos,

        @NotNull(message = "Debe aceptar las Reglas de participación del Foro")
        @AssertTrue(message = "Debe aceptar las Reglas de participación del Foro")
        Boolean aceptaReglasForo) {
}
