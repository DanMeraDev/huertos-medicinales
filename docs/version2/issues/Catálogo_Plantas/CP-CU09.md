---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "CP-CU09: Gestión y visualización de Fuentes de Información en Plantas, Saberes Ancestrales, Calendario Lunar y vista de Referencias"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `CP-CU09`
* **Iteración:** `Iteración C1` (Ola 1)
* **Actor Principal:** `Técnico MSP (registra y edita la fuente de cada planta)` y `Visitante o cualquier usuario (consulta las fuentes y la vista de Referencias, sin iniciar sesión)`
* **Descripción:** `Devuelve a Hampi Muyu la trazabilidad bibliográfica que se perdió con la V10 (que borró las citas al documento del MSP). Cada planta y cada saber ancestral guarda su fuente de información (columna fuente_informacion, en su propia migración Flyway: V<N>__agregar_fuentes_informacion_plantas_y_saberes.sql, con el siguiente número libre en develop al fusionar), que se muestra al pie de su ficha junto con un aviso de precaución médica; el calendario lunar muestra también sus fuentes. El Técnico MSP registra y edita la fuente de las plantas desde los formularios que ya existen (CP-CU05 y CP-CU06). Además se agrega la vista pública de Referencias, que reúne todas las fuentes usadas en el sistema en formato APA. Objetivo: que las comunidades sepan de dónde viene cada conocimiento y que el contenido de salud tenga respaldo oficial (Safety, ISO 25010).`
* **Dependencias:** `Extiende CP-CU04 (ficha técnica de planta), CP-CU05 (registrar planta) y CP-CU06 (editar ficha) de V1, y la consulta de saberes ancestrales y del calendario lunar (SA, V1). El enlace "Referencias" se suma al pie de página legal de US-CU08 (#162).`

### Precondiciones
1. `Existen las tablas plantas (20 plantas del MSP cargadas por la V8, sin citas desde la V10), saberes_ancestrales (cargados por la V11) y calendario_lunar (cargado por la V9).`
2. `Existen las vistas públicas de ficha de planta (/catalogo-plantas/:id), ruta de saberes (/saberes-ancestrales) y calendario lunar (/calendario-lunar).`
3. `Existen los formularios del Técnico MSP para registrar (/admin/plantas/nueva) y editar (/admin/plantas/:id/editar) plantas, protegidos para el rol TECNICO_MSP.`
4. `La migración de este caso de uso agrega fuente_informacion a plantas y saberes_ancestrales y la llena para todos los registros existentes con su fuente real (nombres finales en la Sec. 4.3).`

### Postcondiciones
1. `Toda planta y todo saber ancestral tiene fuente_informacion con valor (los existentes desde la migración de este caso de uso; las plantas nuevas desde CP-CU05).`
2. `Las fichas de planta y de saber muestran al pie el bloque de fuente y el aviso de precaución médica; el calendario lunar muestra sus fuentes.`
3. `Al registrar o editar una planta, la fuente queda guardada junto con los demás datos, con actualizado_por_id y actualizado_en como hoy.`
4. `La vista /referencias lista todas las fuentes distintas usadas en plantas, saberes y calendario lunar, sin requerir sesión.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

**Flujo A: Ver la fuente en una ficha (cualquier actor, sin sesión)**
1. El **Visitante** abre la ficha de una planta en `/catalogo-plantas/:id` o el detalle de un saber en `/saberes-ancestrales`.
2. El **Sistema** muestra al final de la ficha, después de "Contraindicaciones y precauciones" en el caso de las plantas, el **bloque de fuente** con:
   - El título `"Fuente de información"` y la referencia guardada en `fuenteInformacion` (texto en formato APA).
   - El **aviso de precaución médica** con el texto exacto: *"Esta información es educativa y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano."*
   - El enlace **"`Ver todas las referencias`"**, que lleva a `/referencias`.
3. En `/calendario-lunar`, el **Sistema** muestra el mismo bloque al final de la vista con las fuentes del calendario: el documento del MSP (2017) para el conteo del tiempo lunar y Meeus (1998), *Astronomical Algorithms*, para el cálculo de las fechas de cada fase (las fuentes que ya declara la V9). Aquí no se muestra el aviso médico.

**Flujo B: Consultar la vista de Referencias (cualquier actor, sin sesión)**
4. El **Visitante** pulsa **"`Ver todas las referencias`"** en cualquier ficha o el enlace **"`Referencias`"** del pie de página.
5. El **Sistema** muestra `/referencias` con el título `"Referencias bibliográficas"` y la lista de todas las fuentes distintas usadas en el sistema, ordenadas alfabéticamente. Cada fuente muestra:
   - La referencia completa en formato APA.
   - Dónde se usa, por ejemplo `"Se usa en: 20 plantas · 11 saberes ancestrales · Calendario lunar"`.

**Flujo C: Registrar o editar la fuente de una planta (Técnico MSP, extiende CP-CU05 y CP-CU06)**
6. El **Técnico MSP** abre `/admin/plantas/nueva` (registrar) o `/admin/plantas/:id/editar` (editar).
7. El **Sistema** muestra en el formulario el nuevo campo:
   - `Fuente de información` (`fuenteInformacion`: texto, **obligatorio**, máx. 500 caracteres). Debajo, la ayuda `"Escribe la referencia en formato APA: Autor (año). Título. Editorial."`. Mientras escribe, el campo sugiere las fuentes que ya existen en el sistema, para reutilizar la misma referencia y no duplicarla con otra redacción.
8. El **Técnico MSP** completa el campo junto con los demás datos de la planta y pulsa **"`Registrar planta`"** o **"`Guardar Cambios`"**, como hoy.
9. El **Sistema** valida la fuente junto con el resto del formulario, la guarda y responde `201 Created` (registro) o `200 OK` (edición), como hoy.
10. La nueva fuente se muestra desde ese momento en la ficha de la planta y en `/referencias`.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **9a. Fuente vacía o demasiado larga (HTTP 400 Bad Request):**
  - **Condición:** `fuenteInformacion` está vacío o supera 500 caracteres (`@NotBlank` + `@Size(max = 500)` en `CrearPlantaRequest` y `ActualizarPlantaRequest`).
  - **Comportamiento:** El `GlobalExceptionHandler` devuelve `ProblemDetail` con el error por campo y el formulario lo muestra junto al campo, sin borrar los demás datos. Mensajes exactos:
    - Vacío: *"La fuente de información es obligatoria"*
    - Muy larga: *"La fuente de información admite hasta 500 caracteres"*
* **9b. Usuario sin rol TECNICO_MSP intenta registrar o editar (HTTP 403 Forbidden):**
  - **Comportamiento:** Igual que hoy en CP-CU05 y CP-CU06: el Sistema rechaza la petición; la fuente no se modifica.
* **5a. No hay fuentes registradas:**
  - **Comportamiento:** `/referencias` muestra el mensaje *"Aún no hay referencias registradas."* (no debería ocurrir después de la migración, pero la vista no debe romperse).
* **5b. Falla la carga de las referencias (error de red o del servidor):**
  - **Comportamiento:** La vista muestra *"No se pudieron cargar las referencias. Intenta de nuevo."* con el botón **"`Reintentar`"**; el resto del sitio sigue funcionando.
* **2a. Planta o saber sin fuente (dato inconsistente):**
  - **Comportamiento:** El bloque muestra *"Fuente en revisión por el MSP"* en lugar de dejar el espacio vacío, y el aviso médico se muestra igual.
* **Regla de negocio (migración):** La migración de este caso de uso llena fuente_informacion de los registros existentes **sin borrar ni reescribir** usos, preparación ni contraindicaciones (mismo criterio que la V10), y nunca se edita una migración anterior.
* **Fuera de alcance:** editar la fuente de los saberes ancestrales y del calendario lunar desde la interfaz (hoy no existe administración de esos catálogos; sus fuentes se cargan solo con la migración).

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->
### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)

- [x] **Componente Compartido (`frontend/src/components/`):**
  - `BloqueFuenteInformacion.tsx` y `BloqueFuenteInformacion.css`: Componente reutilizable ubicado en `components/` (para evitar violaciones de importación entre features según `AGENTS.md`).
    - Props: `fuenteInformacion?: string | null`, `mostrarAvisoMedico?: boolean` (por defecto `true`), `enlaceVerTodas?: boolean` (por defecto `true`).
    - Estructura: Encabezado semántico `<h4>Fuente de información</h4>`, párrafo con la referencia bibliográfica en formato APA en texto plano (protección XSS), aviso de precaución médica oficial `"Esta información es educativa y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano."` (con ícono accesible y contraste Savia Andina) y enlace accesible hacia `/referencias`.
    - Fallback: Si `fuenteInformacion` es nulo o vacío, muestra `"Fuente en revisión por el MSP"`.

- [x] **Feature Catálogo Admin (`frontend/src/features/catalogo-admin/`):**
  - `FormularioCrearPlanta.tsx` y `FormularioEditarPlanta.tsx`: Se incorpora el campo de entrada controlado para `fuenteInformacion` (tipo texto, máx. 500 caracteres) con `<label htmlFor="fuenteInformacion">Fuente de información</label>`, texto de ayuda `"Escribe la referencia en formato APA: Autor (año). Título. Editorial."` y elemento `<datalist>` accesible vinculado para sugerencias predictivas tomadas de las fuentes existentes en el sistema.
  - `types.ts`: Se actualizan los tipos `CrearPlantaRequest` y `ActualizarPlantaRequest` (los usa `plantasAdminApi.ts`) para incluir `fuenteInformacion: string`.

- [x] **Integración en Vistas Existentes (`frontend/src/features/`):**
  - `catalogo-plantas/FichaTecnicaView.tsx`: Inserta `<BloqueFuenteInformacion fuenteInformacion={planta.fuenteInformacion} />` inmediatamente después de la sección de contraindicaciones.
  - `saberes-ancestrales/FichaDetalleSaber.tsx`: Inserta `<BloqueFuenteInformacion fuenteInformacion={saber.fuenteInformacion} />` al pie de la ficha técnica del saber.
  - `calendario-lunar/ConsultarCalendarioLunar.tsx`: Inserta `<BloqueFuenteInformacion fuenteInformacion="Ministerio de Salud Pública del Ecuador. (2017). Saberes y Prácticas Tradicionales de Salud Ancestral. Quito: MSP. / Meeus, J. (1998). Astronomical Algorithms. Willmann-Bell." mostrarAvisoMedico={false} />` al final de la página.

- [x] **Feature Referencias y Ruteo (`frontend/src/features/referencias/` y `frontend/src/pages/`):**
  - `ListaReferenciasView.tsx` y `ListaReferenciasView.css`: Vista pública que lista las referencias en formato APA ordenadas alfabéticamente, con badge indicador de uso (`"Se usa en: X plantas · Y saberes ancestrales · Calendario lunar"`). Gestiona estados de carga (`Skeleton`), vacío (`"Aún no hay referencias registradas."`) y error con botón `"Reintentar"`.
  - `referenciasApi.ts`: Función `listarReferenciasBibliograficas(): Promise<ReferenciaBibliograficaResponse[]>` invocando `GET /api/publico/referencias`.
  - `ReferenciasPage.tsx`: Página pública asociada a la ruta `/referencias`.
  - `App.tsx`: Registro de la ruta `<Route path="/referencias" element={<ReferenciasPage />} />`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)

- [x] **Controller (`com.huertos.controller`):**
  - `PlantaAdminController.java`:
    - `POST /api/msp/plantas` -> Recibe `@Valid @RequestBody CrearPlantaRequest` con `fuenteInformacion`, retorna `201 Created`.
    - `PUT /api/msp/plantas/{id}` -> Recibe `@Valid @RequestBody ActualizarPlantaRequest` con `fuenteInformacion`, retorna `200 OK`.
  - `ReferenciaPublicoController.java`:
    - Control nuevo anotado con `@Tag(name = "Referencias bibliográficas", description = "Consulta pública de fuentes y citas bibliográficas en formato APA")`.
    - `GET /api/publico/referencias` -> Retorna `200 OK` con `List<ReferenciaBibliograficaResponse>`. Acceso público sin autenticación.
    - `GET /api/publico/referencias/sugerencias` -> Retorna `200 OK` con `List<String>` para el autocompletado en los formularios del Técnico MSP.

- [x] **DTOs (`com.huertos.dto`):**
  - `CrearPlantaRequest.java` (`record`): Se añade `@NotBlank(message = "La fuente de información es obligatoria") @Size(max = 500, message = "La fuente de información admite hasta 500 caracteres") String fuenteInformacion`.
  - `ActualizarPlantaRequest.java` (`record`): Se añade `@NotBlank(message = "La fuente de información es obligatoria") @Size(max = 500, message = "La fuente de información admite hasta 500 caracteres") String fuenteInformacion`.
  - `PlantaDetalleResponse.java` (`record`): Se añade `String fuenteInformacion`.
  - `SaberAncestralDetalleResponse.java` (`record`): Se añade `String fuenteInformacion`.
  - `ReferenciaBibliograficaResponse.java` (`record`):
    - `String referenciaApa`
    - `int totalPlantas`
    - `int totalSaberes`
    - `boolean usadoEnCalendarioLunar`
    - `String detalleUso`

- [x] **Service (`com.huertos.service` y `com.huertos.service.impl`):**
  - `PlantaAdminService.java` y `PlantaAdminServiceImpl.java`: Persistencia y actualización de `fuenteInformacion` asegurando trazabilidad con `actualizadoPor` y `actualizadoEn`.
  - `ReferenciaService.java` e implementación `ReferenciaServiceImpl.java`:
    - Inyección de `PlantaRepository`, `SaberAncestralRepository` y `CalendarioLunarRepository`.
    - Método `List<ReferenciaBibliograficaResponse> obtenerReferenciasConsolidadas()`. Agrupa y contabiliza las referencias bibliográficas distintas de plantas, saberes y calendario lunar, ordenándolas alfabéticamente.
    - Método `List<String> obtenerSugerenciasFuentes()`.
    - **Javadoc obligatorio:** En `ReferenciaService.java` documentando el algoritmo de consolidación: *"Consolida las citas bibliográficas APA únicas en todo el sistema, calculando dinámicamente los contadores de entidades asociadas para respaldo de seguridad médica ISO 25010"*.

- [x] **Mapper (`com.huertos.mapper`):**
  - `PlantaMapper.java`: Mapeo bidireccional del atributo `fuenteInformacion` entre `Planta`, `CrearPlantaRequest` y `PlantaDetalleResponse`.
  - `SaberAncestralMapper.java`: Mapeo de `fuenteInformacion` hacia `SaberAncestralDetalleResponse`.

> **Nota QA:** esta issue tiene su propia migración: `V<N>__agregar_fuentes_informacion_plantas_y_saberes.sql`. Antes de abrir el PR, hacer `git pull origin develop` y reemplazar `<N>` por el siguiente número libre (regla del Gestor: una migración por PR, sin reservar números).

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)

- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V<N>__agregar_fuentes_informacion_plantas_y_saberes.sql`):**
  - Alteración de tablas `plantas` y `saberes_ancestrales`:
    ```sql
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
    ```

- [x] **Entidad JPA (`com.huertos.model.Planta.java` y `SaberAncestral.java`):**
  - `Planta.java`: `private String fuenteInformacion;`
  - `SaberAncestral.java`: `private String fuenteInformacion;`

- [x] **Repository (`com.huertos.repository`):**
  - `PlantaRepository.java`: Consulta JPQL `@Query("SELECT DISTINCT p.fuenteInformacion FROM Planta p WHERE p.activa = true AND p.fuenteInformacion IS NOT NULL") List<String> findDistinctFuentesActivas();` y métodos de conteo por fuente.
  - `SaberAncestralRepository.java`: Consulta JPQL `@Query("SELECT DISTINCT s.fuenteInformacion FROM SaberAncestral s WHERE s.fuenteInformacion IS NOT NULL") List<String> findDistinctFuentes();`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad / Autodescriptividad):**
  - Campo `Fuente de información` con `<label>`, ayuda de formato APA y sugerencias de fuentes existentes para evitar duplicados; mensajes exactos en español por campo; bloque de fuente y aviso médico legibles desde 360px hasta escritorio con contraste WCAG AA; `/referencias` con encabezados semánticos y navegable con teclado; estados de carga, vacío y error en la vista.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - Solo `TECNICO_MSP` registra o edita la fuente (se mantiene el `@PreAuthorize` de `/api/msp/plantas`); `/referencias` es pública y de solo lectura, sin datos personales; la fuente se muestra como texto plano (nunca como HTML) para evitar XSS.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`); migración incremental que no edita las anteriores y llena todas las fuentes existentes; la ficha no se rompe si una fuente faltara (caso 2a).
- [x] **Mantenibilidad:**
  - Un solo componente reutilizable para el bloque de fuente y el aviso médico en `components/` (las features no pueden importarse entre sí, según `AGENTS.md`), usado por plantas, saberes y calendario; texto del aviso médico en un único lugar; Javadoc en el método de service que arma las referencias; sin comentarios obvios ni código muerto.
- [x] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - Mostrar fuente bibliográfica (MSP 2017) en cada ficha de planta y de saber, y en el calendario lunar; aviso de precaución médica con el texto exacto del paso 2 en fichas de plantas y saberes; las contraindicaciones se siguen mostrando antes del bloque de fuente.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Migración:** después de levantar con la nueva migración, **todas** las filas de `plantas` y `saberes_ancestrales` tienen `fuente_informacion` con valor, y usos, preparación y contraindicaciones quedan sin cambios (se compara con V12).
- [ ] **CA-02 Ficha de planta:** en `/catalogo-plantas/:id` se ve, **después** de "Contraindicaciones y precauciones", el bloque "Fuente de información" con la referencia APA, el aviso médico con el texto exacto del paso 2 y el enlace **"Ver todas las referencias"**.
- [ ] **CA-03 Ficha de saber:** el detalle de un saber en `/saberes-ancestrales` muestra el mismo bloque con su fuente y el aviso médico.
- [ ] **CA-04 Calendario lunar:** `/calendario-lunar` muestra el bloque con las fuentes MSP (2017) y Meeus (1998) y **sin** aviso médico.
- [ ] **CA-05 Referencias:** `/referencias` abre sin iniciar sesión, lista las fuentes distintas en orden alfabético y cada una muestra dónde se usa (`"Se usa en: N plantas · N saberes ancestrales · Calendario lunar"`); el enlace "Referencias" del pie de página lleva ahí.
- [ ] **CA-06 Estados de la vista:** con la API caída muestra *"No se pudieron cargar las referencias. Intenta de nuevo."* y **"Reintentar"** vuelve a cargar; con lista vacía muestra *"Aún no hay referencias registradas."*
- [ ] **CA-07 Registrar y editar:** el Técnico MSP ve el campo "Fuente de información" (obligatorio, máx. 500) con la ayuda APA y sugerencias de fuentes existentes; al guardar, la fuente aparece en la ficha y en `/referencias`.
- [ ] **CA-08 Validación:** fuente vacía responde `400` con *"La fuente de información es obligatoria"* y con 501 caracteres responde `400` con *"La fuente de información admite hasta 500 caracteres"*; el formulario conserva los demás datos.
- [ ] **CA-09 Permisos:** un Responsable de Comunidad que llama a `POST`/`PUT /api/msp/plantas` recibe `403` y la fuente no cambia.
- [ ] **CA-10 Seguridad:** una fuente con `<script>alert(1)</script>` se muestra como texto y no se ejecuta.
- [ ] **CA-11 Fallback:** si una planta o saber no tiene fuente, el bloque muestra *"Fuente en revisión por el MSP"* y el aviso médico igual.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`ReferenciaServiceImplTest`** (JUnit 5 + Mockito): agrupa fuentes repetidas en una sola, cuenta plantas y saberes por fuente, marca el calendario y ordena alfabéticamente (CA-05).
- [ ] **`PlantaAdminServiceImplTest`:** registrar y editar guardan `fuenteInformacion` (CA-07).
- [ ] **`ReferenciaPublicoControllerTest`** (`@WebMvcTest`): `GET /api/publico/referencias` responde `200` sin autenticación.
- [ ] **`PlantaAdminControllerTest`** (`@WebMvcTest`): `400` con fuente vacía y con más de 500 caracteres con los mensajes exactos (CA-08); `403` para un rol distinto de `TECNICO_MSP` (CA-09).
- [ ] **Integración (Testcontainers, MariaDB real):** después de migrar, ninguna fila de `plantas` ni `saberes_ancestrales` queda con `fuente_informacion` nula (CA-01).
- [ ] **Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `BloqueFuenteInformacion.test.tsx`: muestra la fuente, el aviso médico solo cuando `mostrarAvisoMedico` es `true`, el fallback sin fuente y que el texto con HTML no se interpreta (CA-02, CA-04, CA-10, CA-11).
  - `ListaReferenciasView.test.tsx`: lista ordenada con su detalle de uso, estado vacío y estado de error con **"Reintentar"** (CA-05, CA-06).
  - `FormularioCrearPlanta.test.tsx` y `FormularioEditarPlanta.test.tsx`: el campo es obligatorio y muestra el error del back junto al campo (CA-07, CA-08).
  - `FichaTecnicaView.test.tsx`: el bloque aparece después de las contraindicaciones (CA-02).
