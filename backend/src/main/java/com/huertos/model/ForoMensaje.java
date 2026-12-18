package com.huertos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "foro_mensajes")
@Getter
@Setter
@NoArgsConstructor
public class ForoMensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hilo_id", nullable = false)
    private ForoHilo hilo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    private String contenido;

    private boolean esNotaOficialMsp;

    private boolean oculto;

    private String motivoOcultacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "moderado_por_id")
    private Usuario moderadoPor;

    private LocalDateTime moderadoEn;

    private LocalDateTime creadoEn;
}
