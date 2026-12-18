CREATE TABLE huerto_multimedia (
    id               BIGINT       AUTO_INCREMENT PRIMARY KEY,
    huerto_id        BIGINT       NOT NULL,
    tipo             VARCHAR(20)  NOT NULL,
    ruta_foto        VARCHAR(255) NULL,
    youtube_video_id VARCHAR(11)  NULL,
    descripcion      VARCHAR(200) NULL,
    orden            INT          NOT NULL,
    creado_en        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_huerto_multimedia_huerto FOREIGN KEY (huerto_id) REFERENCES huertos (id),
    CONSTRAINT ck_huerto_multimedia_tipo CHECK (tipo IN ('FOTO', 'YOUTUBE')),
    CONSTRAINT ck_huerto_multimedia_contenido CHECK (
        (tipo = 'FOTO' AND ruta_foto IS NOT NULL AND youtube_video_id IS NULL)
        OR (tipo = 'YOUTUBE' AND youtube_video_id IS NOT NULL AND ruta_foto IS NULL)
    ),
    INDEX idx_huerto_multimedia_huerto_orden (huerto_id, orden)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
