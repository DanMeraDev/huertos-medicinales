package com.huertos.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegistrarUsuarioForoRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo admite hasta 120 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Formato de correo inválido")
        @Size(max = 180, message = "El correo admite hasta 180 caracteres")
        String correo,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{12,}$",
                message = "La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, "
                        + "una minúscula y un número")
        String password,

        @NotBlank(message = "La confirmación de la contraseña es obligatoria")
        String confirmarPassword,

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
