-- Checklist educativo de pasos del saber ancestral (SA-CU11).
--
-- El Responsable de Comunidad marca, al registrar la actividad (SA-CU04), qué pasos del saber
-- realizó y cuáles no, con una observación opcional. El checklist nunca bloquea el envío ni
-- cambia el estado de verificación: es información de apoyo para la auditoría del Técnico MSP
-- (SA-CU06). Las respuestas quedan guardadas en actividad_checklist_respuestas.
--
-- Los pasos siguen las páginas 31-52 de: MSP (2017). Implementación de huertos medicinales en
-- los establecimientos de salud del primer nivel de atención. Lineamientos. Los textos visibles
-- no citan tablas ni anexos del documento (mismo criterio que la V10 y la V11).

CREATE TABLE saber_pasos_checklist (
    id                  BIGINT       AUTO_INCREMENT PRIMARY KEY,
    saber_ancestral_id  BIGINT       NOT NULL,
    orden               INT          NOT NULL,
    descripcion         VARCHAR(300) NOT NULL,
    creado_en           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saber_pasos_saber FOREIGN KEY (saber_ancestral_id) REFERENCES saberes_ancestrales (id),
    CONSTRAINT uk_saber_pasos_saber_orden UNIQUE (saber_ancestral_id, orden)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE actividad_checklist_respuestas (
    id                      BIGINT       AUTO_INCREMENT PRIMARY KEY,
    actividad_ancestral_id  BIGINT       NOT NULL,
    paso_id                 BIGINT       NOT NULL,
    realizado               BOOLEAN      NOT NULL DEFAULT FALSE,
    observacion             VARCHAR(300) NULL,
    creado_en               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_actividad_checklist_actividad FOREIGN KEY (actividad_ancestral_id) REFERENCES actividades_ancestrales_msp (id),
    CONSTRAINT fk_actividad_checklist_paso FOREIGN KEY (paso_id) REFERENCES saber_pasos_checklist (id),
    CONSTRAINT uk_actividad_checklist_actividad_paso UNIQUE (actividad_ancestral_id, paso_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO saber_pasos_checklist (saber_ancestral_id, orden, descripcion)
SELECT saberes_ancestrales.id, pasos.orden, pasos.descripcion
FROM (
    SELECT 'ABONO-NATURAL' AS codigo, 1 AS orden, 'Recolecta restos vegetales, estiércol seco y hojas ricas en nitrógeno como chochos, fréjol, habas o alfalfa.' AS descripcion
    UNION ALL SELECT 'ABONO-NATURAL', 2, 'Mezcla los restos con la tierra y déjalos reposar al menos 15 días para que se transformen en abono.'
    UNION ALL SELECT 'ABONO-NATURAL', 3, 'Prepara abono líquido macerando ortiga, marco e higuerilla en agua sin cloro de 8 a 20 días, removiendo cada día.'
    UNION ALL SELECT 'ABONO-NATURAL', 4, 'Entierra rastrojos o estiércol seco en un hoyo tapado durante 15 días para obtener abono sólido.'
    UNION ALL SELECT 'ABONO-NATURAL', 5, 'Aplica el abono al suelo antes de la siembra; en la Sierra puedes usar también ceniza de fogón o cal.'

    UNION ALL SELECT 'PREP-TIERRA', 1, 'Retira la maleza con machete, azadón o pala y esparce la maleza desmenuzada sobre el terreno; no la quemes.'
    UNION ALL SELECT 'PREP-TIERRA', 2, 'Si el suelo es pobre, añade abono orgánico ya seco al sol.'
    UNION ALL SELECT 'PREP-TIERRA', 3, 'Remueve la tierra a mano con azadón, pala o yunta; si usas tractor, no profundices.'
    UNION ALL SELECT 'PREP-TIERRA', 4, 'Deja reposar la tierra 15 días para que el abono se desintegre y se convierta en tierra fértil.'

    UNION ALL SELECT 'SURCOS-CAMELLONES', 1, 'Después de los 15 días de reposo, da forma al huerto según el terreno.'
    UNION ALL SELECT 'SURCOS-CAMELLONES', 2, 'En terreno plano abre surcos o wachu; en ladera, de forma transversal y nunca vertical, para construir terrazas o andenes.'
    UNION ALL SELECT 'SURCOS-CAMELLONES', 3, 'En suelo pantanoso levanta camellones o inka wachu: marca con postes, acordona y apila la tierra en línea.'
    UNION ALL SELECT 'SURCOS-CAMELLONES', 4, 'Guarda la capa de suelo fértil para esparcirla al final de la construcción.'

    UNION ALL SELECT 'RITUAL-SIEMBRA', 1, 'En luna creciente o llena, formen un círculo alrededor de una manta con las semillas y un plato de barro.'
    UNION ALL SELECT 'RITUAL-SIEMBRA', 2, 'Cada participante toma una porción de tierra con sus manos, dice su plegaria y la deposita en el plato.'
    UNION ALL SELECT 'RITUAL-SIEMBRA', 3, 'Junten el plato hacia la salida del sol y sahumen con palo santo para bendecir las semillas.'
    UNION ALL SELECT 'RITUAL-SIEMBRA', 4, 'Cada pueblo puede usar sus propios símbolos, colores y rezos en la ceremonia.'

    UNION ALL SELECT 'SIEMBRA', 1, 'Siembra en cuarto creciente o luna llena, entre las 08:00 o 09:00 después del ritual.'
    UNION ALL SELECT 'SIEMBRA', 2, 'Usa semillas de la región, estacas, esquejes o plántulas según la planta que vayas a sembrar.'
    UNION ALL SELECT 'SIEMBRA', 3, 'Abre un hoyo de unos 10 cm para estacas y riega de inmediato con abundante agua.'
    UNION ALL SELECT 'SIEMBRA', 4, 'Riega con agua de vertiente, de lluvia o de grifo reposada una noche para que pierda el cloro.'

    UNION ALL SELECT 'SENALETICA', 1, 'Coloca un letrero en cada espacio o clase de planta del huerto.'
    UNION ALL SELECT 'SENALETICA', 2, 'Escribe el nombre en el idioma indígena local, el nombre común, el nombre científico, la familia y el uso general.'
    UNION ALL SELECT 'SENALETICA', 3, 'Pinta el letrero de rojo para plantas calientes y de verde o blanco para plantas frías.'

    UNION ALL SELECT 'CUIDADO-RIEGO', 1, 'Cuida los brotes con deshierbe, replante de las plantas que se perdieron y aporque.'
    UNION ALL SELECT 'CUIDADO-RIEGO', 2, 'Coloca ceniza de fogón o cal alrededor de cada planta para alejar plagas y pulgones.'
    UNION ALL SELECT 'CUIDADO-RIEGO', 3, 'No fumigues las plantas medicinales con ningún producto, ni natural ni industrial.'
    UNION ALL SELECT 'CUIDADO-RIEGO', 4, 'Riega por surcos o con la manguera en el suelo; no uses aspersor porque el chorro violenta las plantas.'
    UNION ALL SELECT 'CUIDADO-RIEGO', 5, 'Mantén el huerto cercado y alejado del ruido.'

    UNION ALL SELECT 'RITUAL-COSECHA', 1, 'Uno o dos días antes de cosechar, riega o baña las plantas con regadera conversando con ellas.'
    UNION ALL SELECT 'RITUAL-COSECHA', 2, 'El día de la cosecha, al amanecer, haz un ritual de gratitud a la madre tierra con el personal de salud y la comunidad.'
    UNION ALL SELECT 'RITUAL-COSECHA', 3, 'Cada participante recoge una ramita, flor, fruto o semilla sin dañar la planta y la deposita en un hoyo pequeño.'
    UNION ALL SELECT 'RITUAL-COSECHA', 4, 'Sahúma el huerto agradeciendo por las plantas y cubre el hoyo con agua después de depositar cada ofrenda.'

    UNION ALL SELECT 'COSECHA', 1, 'Cosecha a mano, tomando solo las partes que se necesitan y pidiendo a la planta que sea efectiva.'
    UNION ALL SELECT 'COSECHA', 2, 'Espera a que el sol caliente las hojas y seque el rocío: las plantas medicinales no se cosechan con humedad.'
    UNION ALL SELECT 'COSECHA', 3, 'Cosecha hojas, flores o frutos en cuarto creciente o luna llena; semillas o raíces en cuarto menguante.'
    UNION ALL SELECT 'COSECHA', 4, 'Arranca la planta entera solo cuando necesites la raíz.'

    UNION ALL SELECT 'LIMPIEZA-SECADO', 1, 'Limpia a mano las plantas cosechadas escogiendo las partes que se usarán; no las laves después de la cosecha.'
    UNION ALL SELECT 'LIMPIEZA-SECADO', 2, 'Seca hojas, raíces y flores a la sombra sobre papel periódico en un estante.'
    UNION ALL SELECT 'LIMPIEZA-SECADO', 3, 'Cuelga las plantas completas con la raíz hacia arriba en alambres inoxidables o piolas de algodón.'
    UNION ALL SELECT 'LIMPIEZA-SECADO', 4, 'Usa un lugar con techo, circulación de aire y lejos de animales y corrales; el secado dura de 10 a 15 días.'

    UNION ALL SELECT 'EMPAQUETADO', 1, 'Empaca las hojas secas en fundas plásticas transparentes cerradas herméticamente de 100 gramos por paquete.'
    UNION ALL SELECT 'EMPAQUETADO', 2, 'Etiqueta cada paquete con el nombre en idioma de la nacionalidad, el nombre popular, el nombre científico y la familia.'
    UNION ALL SELECT 'EMPAQUETADO', 3, 'Agrega el peso, las indicaciones de uso, la dosificación, las contraindicaciones y la fecha de empaquetado.'
    UNION ALL SELECT 'EMPAQUETADO', 4, 'Indica la cualidad caliente o fría y guarda en un lugar fresco y seco, separadas por especie.'
) AS pasos
JOIN saberes_ancestrales ON saberes_ancestrales.codigo_hito = pasos.codigo;
