ALTER TABLE usuarios
    MODIFY COLUMN identificacion VARCHAR(13) NULL,
    MODIFY COLUMN genero VARCHAR(20) NULL;

ALTER TABLE usuarios
    ADD COLUMN suspendido_por_id BIGINT NULL,
    ADD COLUMN suspendido_en DATETIME NULL,
    ADD COLUMN motivo_suspension VARCHAR(300) NULL,
    ADD CONSTRAINT fk_usuarios_suspendido_por FOREIGN KEY (suspendido_por_id) REFERENCES usuarios (id);

CREATE TABLE foro_hilos (
    id                  BIGINT        AUTO_INCREMENT PRIMARY KEY,
    autor_id            BIGINT        NOT NULL,
    titulo              VARCHAR(150)  NOT NULL,
    contenido           TEXT          NOT NULL,
    categoria           VARCHAR(50)   NOT NULL,
    oculto              BOOLEAN       NOT NULL DEFAULT FALSE,
    motivo_ocultacion   VARCHAR(300)  NULL,
    moderado_por_id     BIGINT        NULL,
    moderado_en         DATETIME      NULL,
    creado_en           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_foro_hilos_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id),
    CONSTRAINT fk_foro_hilos_moderado_por FOREIGN KEY (moderado_por_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE foro_mensajes (
    id                   BIGINT        AUTO_INCREMENT PRIMARY KEY,
    hilo_id              BIGINT        NOT NULL,
    autor_id             BIGINT        NOT NULL,
    contenido            TEXT          NOT NULL,
    es_nota_oficial_msp  BOOLEAN       NOT NULL DEFAULT FALSE,
    oculto               BOOLEAN       NOT NULL DEFAULT FALSE,
    motivo_ocultacion    VARCHAR(300)  NULL,
    moderado_por_id      BIGINT        NULL,
    moderado_en          DATETIME      NULL,
    creado_en            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_foro_mensajes_hilo FOREIGN KEY (hilo_id) REFERENCES foro_hilos (id),
    CONSTRAINT fk_foro_mensajes_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id),
    CONSTRAINT fk_foro_mensajes_moderado_por FOREIGN KEY (moderado_por_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
