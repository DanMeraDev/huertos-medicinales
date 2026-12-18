package com.huertos.model;

import jakarta.persistence.Column;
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
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "huerto_multimedia")
@Getter
@Setter
@NoArgsConstructor
public class HuertoMultimedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "huerto_id", nullable = false)
    private Huerto huerto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMedioHuerto tipo;

    @Column(name = "ruta_foto", length = 255)
    private String rutaFoto;

    @Column(name = "youtube_video_id", length = 11)
    private String youtubeVideoId;

    @Column(length = 200)
    private String descripcion;

    @Column(nullable = false)
    private Integer orden;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;
}
