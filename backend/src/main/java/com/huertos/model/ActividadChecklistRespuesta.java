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
 * Respuesta de la comunidad a un paso del checklist de un saber ancestral (SA-CU11).
 * Queda registrada al enviar la actividad y no se edita después del envío.
 */
@Entity
@Table(name = "actividad_checklist_respuestas")
@Getter
@Setter
@NoArgsConstructor
public class ActividadChecklistRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ActividadAncestralMsp actividadAncestral;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private SaberPasoChecklist paso;

    private boolean realizado;

    private String observacion;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime creadoEn;
}
