package com.huertos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreCompleto;

    private String identificacion;

    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    private String correo;

    private String telefono;

    private String passwordHash;

    private boolean requiereCambioClave;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    private boolean activo;

    private LocalDateTime aceptaTerminosEn;

    private LocalDateTime consentimientoDatosEn;

    private LocalDateTime aceptaReglasForoEn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suspendido_por_id")
    private Usuario suspendidoPor;

    private LocalDateTime suspendidoEn;

    private String motivoSuspension;

    private LocalDateTime creadoEn;
}
