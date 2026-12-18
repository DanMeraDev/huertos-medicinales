CREATE TABLE bodega_abonos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    comunidad_id    BIGINT         NOT NULL,
    categoria       VARCHAR(20)    NOT NULL,
    nombre          VARCHAR(100)   NOT NULL,
    unidad          VARCHAR(20)    NOT NULL,
    descripcion     VARCHAR(300)   NULL,
    cantidad        DECIMAL(10, 2) NOT NULL DEFAULT 0,
    creado_en       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bodega_abonos_comunidad FOREIGN KEY (comunidad_id) REFERENCES comunidades (id),
    CONSTRAINT uk_bodega_abonos_comunidad_categoria_nombre UNIQUE (comunidad_id, categoria, nombre),
    CONSTRAINT ck_bodega_abonos_cantidad CHECK (cantidad >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
