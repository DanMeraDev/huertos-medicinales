ALTER TABLE solicitudes_comunidad
    ADD COLUMN acepta_terminos BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN acepta_terminos_en DATETIME NULL,
    ADD COLUMN acepta_reglas_foro BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN acepta_reglas_foro_en DATETIME NULL;

ALTER TABLE usuarios
    ADD COLUMN acepta_terminos_en DATETIME NULL,
    ADD COLUMN consentimiento_datos_en DATETIME NULL,
    ADD COLUMN acepta_reglas_foro_en DATETIME NULL;
