ALTER TABLE plantas
    ADD COLUMN fuente_informacion VARCHAR(500) NULL;

ALTER TABLE saberes_ancestrales
    ADD COLUMN fuente_informacion VARCHAR(500) NULL;

UPDATE plantas
SET fuente_informacion = 'Ministerio de Salud Pública del Ecuador. (2017). Plantas Medicinales del Ecuador. Quito: MSP.'
WHERE fuente_informacion IS NULL;

UPDATE saberes_ancestrales
SET fuente_informacion = 'Ministerio de Salud Pública del Ecuador. (2017). Saberes y Prácticas Tradicionales de Salud Ancestral. Quito: MSP.'
WHERE fuente_informacion IS NULL;
