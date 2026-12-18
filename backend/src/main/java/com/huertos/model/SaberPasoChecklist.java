package com.huertos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Paso recomendado por el MSP para un saber ancestral (SA-CU11).
 * Es contenido educativo: el checklist nunca bloquea el envío de la actividad.
 */
@Entity
@Table(name = "saber_pasos_checklist")
@Getter
@Setter
@NoArgsConstructor
public class SaberPasoChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private SaberAncestral saberAncestral;

    private int orden;

    private String descripcion;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime creadoEn;
}
