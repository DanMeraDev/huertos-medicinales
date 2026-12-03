---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "SA-CU11: Checklist educativo (sin bloqueo) de pasos del saber ancestral previo al envío (SA-CU04) y auditoría MSP (SA-CU06)"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `SA-CU11`
* **Iteración:** `Iteración C1` (Ola 1)
* **Actor Principal:** `Responsable de Comunidad (responde el checklist al registrar la actividad, SA-CU04)` y `Técnico MSP (ve las respuestas al auditar, SA-CU06)`
* **Descripción:** `Agrega un checklist educativo con los pasos que el MSP (2017) recomienda para cada saber ancestral. Antes de enviar una actividad ancestral a revisión (SA-CU04), el Responsable de Comunidad ve los pasos del saber elegido y marca cuáles realizó y cuáles no, con una nota opcional. El checklist sigue el principio de confianza: enseña los pasos y nunca bloquea el envío, aunque falten pasos. Las respuestas llegan completas al Técnico MSP en la auditoría (SA-CU06), que decide como hoy si aprueba, observa o rechaza la actividad. Objetivo: que las comunidades aprendan la técnica correcta del saber y que el MSP audite con más información.`
* **Dependencias:** `Extiende SA-CU04 (registrar actividad ancestral, FormularioActividadAncestral) y SA-CU06 (auditoría MSP, DetalleAuditoriaActividad) de V1. Usa las tablas saber_pasos_checklist y actividad_checklist_respuestas de su propia migración Flyway (V<N>__crear_checklist_saberes_ancestrales.sql, con el siguiente número libre en develop al fusionar).`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD y su comunidad tiene huerto (como hoy en SA-CU04).`
2. `Existen los 11 saberes ancestrales de la V11 en saberes_ancestrales.`
3. `La migración de este caso de uso crea saber_pasos_checklist y la llena con los pasos de cada saber tomados del documento MSP (2017), págs. 31-52, en orden, sin citar tablas ni anexos en el texto visible (mismo criterio que la V10).`
4. `Para la auditoría, el usuario inició sesión con el rol TECNICO_MSP (como hoy en SA-CU06).`

### Postcondiciones
1. `Toda actividad ancestral nueva queda guardada con una respuesta por cada paso del saber elegido en actividad_checklist_respuestas: realizado = true o false y una observación opcional.`
2. `La actividad se guarda con estado_verificacion = 'PENDIENTE' aunque tenga pasos no realizados (el checklist nunca la bloquea ni le cambia el estado).`
3. `El checklist no cambia los puntos: la acreditación sigue dependiendo solo del dictamen del Técnico MSP (GM-CU01).`
4. `En la auditoría (SA-CU06), el Técnico MSP ve el resumen y el detalle de las respuestas de cada actividad.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

**Flujo A: Responder el checklist al registrar la actividad (Responsable de Comunidad, extiende SA-CU04)**
1. El **Responsable de Comunidad** abre `/actividades-ancestrales/nueva` y elige el saber ancestral en el formulario, como hoy.
2. El **Sistema** muestra, debajo del selector de saber, la sección **"`Pasos recomendados por el MSP`"** con los pasos de ese saber en orden. Cada paso tiene:
   - El texto del paso (`descripcion`, máx. 300 caracteres, de la migración).
   - Una casilla `"Lo realizamos"` (`realizado`: booleano; desmarcada por defecto).
   - Si la casilla queda desmarcada, el campo opcional `"¿Por qué no se realizó?"` (`observacion`: texto, opcional, máx. 300 caracteres).
3. Si el Responsable cambia de saber, el **Sistema** reemplaza los pasos por los del nuevo saber y descarta las respuestas anteriores.
4. El **Responsable de Comunidad** completa el resto del formulario como hoy (fecha, fase lunar, bitácora, fotografía, video y participantes), marca los pasos que realizó y pulsa **"`Enviar a Revisión MSP`"**.
5. Si hay pasos sin marcar, el **Sistema** muestra antes de enviar una ventana de aviso **educativa, no de error**, con Kinti y el mensaje: *"Marcaste {realizados} de {total} pasos. Puedes enviar igual: el Técnico MSP verá qué pasos no se realizaron. La próxima vez, intenta seguir todos los pasos del saber."* y dos botones: **"`Enviar igual`"** y **"`Revisar pasos`"**. Si todos los pasos están marcados, el envío sigue directo.
6. El **Sistema** (backend) recibe la actividad con la lista `respuestasChecklist` (una entrada por paso: `pasoId`, `realizado` y `observacion`), valida que los pasos correspondan al saber elegido, guarda la actividad y sus respuestas en una sola transacción y responde `201 Created`, como hoy.

**Flujo B: Ver el checklist en la auditoría (Técnico MSP, extiende SA-CU06)**
7. El **Técnico MSP** abre la bandeja de revisión en `/msp/revision-actividades`. Cada actividad pendiente muestra además el resumen `"Pasos MSP: {realizados}/{total}"`.
8. Al abrir el detalle de una actividad, el **Sistema** muestra la nueva sección **"`Checklist de pasos MSP`"**, entre la bitácora y los voluntarios participantes, con cada paso en orden marcado como `Realizado` o `No realizado` (con texto e ícono, no solo color) y la observación del Responsable cuando existe.
9. El **Técnico MSP** decide como hoy: `APROBADA`, `OBSERVADA_CORREGIR` o `RECHAZADA_DEFINITIVA`. El checklist es información de apoyo y no cambia esa decisión automáticamente.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **5a. El Responsable pulsa "Revisar pasos":**
  - **Comportamiento:** La ventana se cierra, el formulario conserva todos los datos y el foco vuelve a la sección de pasos.
* **2a. El saber elegido no tiene pasos registrados:**
  - **Comportamiento:** No se muestra la sección de pasos, el envío funciona como hoy y `respuestasChecklist` va vacía. En la auditoría se muestra *"Este saber no tiene checklist registrado."*
* **6a. Un paso no pertenece al saber elegido (HTTP 400 Bad Request):**
  - **Condición:** Algún `pasoId` no existe o es de otro saber.
  - **Comportamiento:** El Sistema rechaza la petición con `ProblemDetail` y el mensaje exacto *"El checklist no corresponde al saber ancestral seleccionado"*; el formulario conserva los datos.
* **6b. Faltan pasos o hay pasos repetidos (HTTP 400 Bad Request):**
  - **Condición:** `respuestasChecklist` no trae exactamente una respuesta por cada paso del saber.
  - **Comportamiento:** Mismo mensaje exacto del caso 6a. (El frontend siempre envía todos los pasos; un paso sin marcar se envía con `realizado = false`.)
* **6c. Observación demasiado larga (HTTP 400 Bad Request):**
  - **Condición:** `observacion` supera 300 caracteres (`@Size(max = 300)`).
  - **Comportamiento:** Error junto al paso con el mensaje exacto *"La observación del paso admite hasta 300 caracteres"*.
* **Regla de confianza:** Ningún valor del checklist (ni 0 pasos realizados) impide el envío ni cambia `estado_verificacion` o los puntos.
* **Reenvío de una actividad observada (subsanar, V1):** El reenvío solo corrige las evidencias, como hoy; **no vuelve a pedir el checklist** y el Técnico MSP sigue viendo las respuestas del primer envío.
* **Actividades registradas antes de esta migración:** No tienen respuestas; la auditoría muestra *"Actividad registrada antes del checklist."*

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->
### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)

- [x] **Feature Actividades Ancestrales (`frontend/src/features/actividades-ancestrales/`):**
  - `SeccionChecklistPasos.tsx` y `SeccionChecklistPasos.css`: Componente interactivo desplegado debajo del selector de saber en `FormularioActividadAncestral.tsx`.
    - Renderiza en orden los pasos obtenidos del backend para el saber seleccionado.
    - Cada paso contiene: texto del paso (`descripcion`), casilla táctil accesible `<label><input type="checkbox" ... /> Lo realizamos</label>` (desmarcada por defecto) y, condicionalmente si no fue marcado, campo de texto "¿Por qué no se realizó?" (`observacion`, máx. 300 caracteres) enlazado con `aria-describedby` para accesibilidad.
    - Si el usuario cambia de saber en el selector, el estado del checklist se reinicializa cargando los pasos del nuevo saber.
  - `ModalAvisoChecklistIncompleto.tsx`: Diálogo modal educativo previo al envío cuando existen pasos desmarcados (`realizados < total`). Presenta a `KintiGuia` (`variante="sabiduria"`, 96px), mensaje formativo `"Marcaste {realizados} de {total} pasos. Puedes enviar igual: el Técnico MSP verá qué pasos no se realizaron. La próxima vez, intenta seguir todos los pasos del saber."`, botón secundario `"Revisar pasos"` (cierra el modal y devuelve el foco a la sección de pasos) y botón primario `"Enviar igual"` (prosigue con el envío al backend). Cierre accesible con tecla `Esc`.
  - `FormularioActividadAncestral.tsx`: Integra `SeccionChecklistPasos`, gestiona la intercepción del submit con `ModalAvisoChecklistIncompleto` y arma el payload con `respuestasChecklist`.
  - `actividadesAncestralesApi.ts`:
    - Función `obtenerPasosChecklistSaber(saberId: number): Promise<PasoChecklistDto[]>`.
    - Se extiende `RegistrarActividadAncestralRequest` incorporando `respuestasChecklist: RespuestaPasoChecklistDto[]`.

- [x] **Feature Revisión MSP (`frontend/src/features/msp-revision/`):**
  - `SeccionChecklistAuditoria.tsx`: Componente de solo lectura incrustado en `DetalleAuditoriaActividad.tsx` entre la bitácora y los voluntarios participantes.
    - Presenta cada paso en orden con indicador dual (ícono + texto): `"✓ Realizado"` (verde) o `"✗ No realizado"` (ámbar/neutro), garantizando accesibilidad para usuarios con daltonismo. Muestra la observación del Responsable cuando exista.
    - Casos borde: Si la actividad fue registrada antes de esta migración muestra `"Actividad registrada antes del checklist."`; si el saber no posee pasos muestra `"Este saber no tiene checklist registrado."`.
  - `BandejaRevisionActividades.tsx`: Se agrega en la tabla de actividades pendientes la columna/insignia `"Pasos MSP: {realizados}/{total}"`.
  - `mspRevisionApi.ts`: Se actualiza la interfaz `ActividadRevision` para incluir `pasosRealizados`, `totalPasos` y el arreglo `respuestasChecklist`.

- [x] **Página / Ruteo (`frontend/src/pages/`):**
  - Integrado de forma transparente en las páginas existentes `NuevaActividadAncestralPage.tsx` y `RevisionActividadesPage.tsx`. No requiere rutas nuevas en `App.tsx`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)

- [x] **Controller (`com.huertos.controller`):**
  - `ActividadAncestralController.java`:
    - `POST /api/actividades-ancestrales` -> Protegido con `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`. Recibe `@Valid @RequestBody RegistrarActividadAncestralRequest request` (con la lista `respuestasChecklist`). Retorna `201 Created` con `ActividadAncestralResponse`.
  - `SaberAncestralPublicoController.java`:
    - `GET /api/publico/saberes-ancestrales/{id}/pasos-checklist` -> Retorna `200 OK` con `List<PasoChecklistResponse>`. Consulta pública de los pasos educativos recomendados por el MSP para ese saber.
  - `MspRevisionController.java`:
    - `GET /api/msp/actividades-ancestrales/pendientes` (ya existe) -> Cada `ActividadRevisionResponse` agrega el resumen `pasosRealizados`/`totalPasos` y la lista `List<RespuestaChecklistDetalleResponse> respuestasChecklist`. No se crea un endpoint de detalle: `DetalleAuditoriaActividad` ya se arma con los datos de esta lista.

- [x] **DTOs (`com.huertos.dto`):**
  - `RespuestaChecklistRequest.java` (`record`):
    - `@NotNull(message = "El ID del paso es obligatorio") Long pasoId`
    - `@NotNull(message = "Debe indicar si el paso fue realizado") Boolean realizado`
    - `@Size(max = 300, message = "La observación del paso admite hasta 300 caracteres") String observacion`
  - `RegistrarActividadAncestralRequest.java` (`record`): Se añade el campo `List<@Valid RespuestaChecklistRequest> respuestasChecklist`.
  - `PasoChecklistResponse.java` (`record`):
    - `Long id`, `Long saberAncestralId`, `Integer orden`, `String descripcion`.
  - `RespuestaChecklistDetalleResponse.java` (`record`):
    - `Long pasoId`, `Integer orden`, `String descripcionPaso`, `boolean realizado`, `String observacion`.
  - `ActividadRevisionResponse.java` (`record`): Se añaden `Integer pasosRealizados`, `Integer totalPasos` y `List<RespuestaChecklistDetalleResponse> respuestasChecklist`.

- [x] **Service (`com.huertos.service` y `com.huertos.service.impl`):**
  - `ActividadAncestralService.java` y `ActividadAncestralServiceImpl.java`:
    - Inyección de `SaberPasoChecklistRepository` y `ActividadChecklistRespuestaRepository`.
    - En `registrarActividadGrande(...)`: Valida que cada `pasoId` pertenezca estrictamente al `saberAncestralId` seleccionado y que la lista contenga exactamente una respuesta por paso. Si hay discrepancia, lanza excepción convertida a HTTP 400 Bad Request con el mensaje exacto: `"El checklist no corresponde al saber ancestral seleccionado"`.
    - Guarda en una sola transacción `@Transactional` la cabecera de la actividad, sus evidencias, los participantes y las respuestas en `actividad_checklist_respuestas`.
    - **Javadoc obligatorio:** En `ActividadAncestralService.java` documentando la regla de confianza: *"Principio de confianza educativa: la omisión de pasos recomendados en el checklist nunca bloquea el registro, no altera el estado PENDIENTE ni modifica el cálculo de puntos comunitarios"*.
  - `MspRevisionService.java` y `MspRevisionServiceImpl.java`:
    - Recupera las respuestas del checklist asociadas a la actividad auditada para su presentación en el panel del Técnico MSP.

- [x] **Mapper (`com.huertos.mapper`):**
  - `ActividadChecklistMapper.java`: Mapper MapStruct o manual para convertir entre `ActividadChecklistRespuesta`, `RespuestaChecklistRequest` y `RespuestaChecklistDetalleResponse`.

> **Nota QA:** esta issue tiene su propia migración: `V<N>__crear_checklist_saberes_ancestrales.sql`. Antes de abrir el PR, hacer `git pull origin develop` y reemplazar `<N>` por el siguiente número libre (regla del Gestor: una migración por PR, sin reservar números).

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)

- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V<N>__crear_checklist_saberes_ancestrales.sql`):**
  - Creación de tabla `saber_pasos_checklist`:
    ```sql
    CREATE TABLE saber_pasos_checklist (
        id                  BIGINT       AUTO_INCREMENT PRIMARY KEY,
        saber_ancestral_id  BIGINT       NOT NULL,
        orden               INT          NOT NULL,
        descripcion         VARCHAR(300) NOT NULL,
        creado_en           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_saber_pasos_saber FOREIGN KEY (saber_ancestral_id) REFERENCES saberes_ancestrales (id),
        CONSTRAINT uk_saber_pasos_saber_orden UNIQUE (saber_ancestral_id, orden)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
    ```
  - Creación de tabla `actividad_checklist_respuestas`:
    ```sql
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
    ```
  - Inserción de los pasos estructurados para los 11 saberes ancestrales según el manual MSP (2017), págs. 31-52.

- [x] **Entidad JPA (`com.huertos.model.SaberPasoChecklist.java` y `ActividadChecklistRespuesta.java`):**
  - `SaberPasoChecklist.java`:
    - `@Entity @Table(name = "saber_pasos_checklist")`
    - Atributos: `Long id`, `@ManyToOne(fetch = FetchType.LAZY) SaberAncestral saberAncestral`, `int orden`, `String descripcion`, `LocalDateTime creadoEn`.
  - `ActividadChecklistRespuesta.java`:
    - `@Entity @Table(name = "actividad_checklist_respuestas")`
    - Atributos: `Long id`, `@ManyToOne(fetch = FetchType.LAZY) ActividadAncestralMsp actividadAncestral`, `@ManyToOne(fetch = FetchType.LAZY) SaberPasoChecklist paso`, `boolean realizado`, `String observacion`, `LocalDateTime creadoEn`.

- [x] **Repository (`com.huertos.repository`):**
  - `SaberPasoChecklistRepository.java`: Interfaz `JpaRepository<SaberPasoChecklist, Long>` con método `List<SaberPasoChecklist> findBySaberAncestralIdOrderByOrdenAsc(Long saberAncestralId);`.
  - `ActividadChecklistRespuestaRepository.java`: Interfaz `JpaRepository<ActividadChecklistRespuesta, Long>` con método `List<ActividadChecklistRespuesta> findByActividadAncestralIdOrderByPasoOrdenAsc(Long actividadAncestralId);`.
### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Involucramiento / Inclusividad):**
  - Cada casilla con `<label>` asociado al texto del paso y el campo de observación enlazado con `aria-describedby`; la ventana de aviso es educativa (Kinti, sin tono de error) y nunca bloquea; el estado de cada paso en la auditoría se indica con texto e ícono, no solo con color; mensajes exactos en español; navegable con teclado y responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Responsabilidad):**
  - Se mantienen `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")` en el registro y `hasRole('TECNICO_MSP')` en la auditoría; el Responsable solo registra para su propia comunidad (como hoy); el backend valida que cada paso pertenezca al saber elegido; las respuestas no se editan después del envío (registro de auditoría para el MSP); las observaciones se muestran como texto plano (anti-XSS).
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Actividad y respuestas se guardan en una sola transacción (`@Transactional`): si algo falla, no queda una actividad sin su checklist; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`); la auditoría no se rompe con actividades anteriores a la migración ni con saberes sin pasos.
- [x] **Mantenibilidad:**
  - Javadoc en los métodos de service que validan y guardan el checklist (regla de confianza: no bloquea ni cambia estado o puntos); la sección de pasos como componente propio dentro de `features/actividades-ancestrales/` y la sección de auditoría dentro de `features/msp-revision/` (sin importar una feature desde otra, según `AGENTS.md`); sin comentarios obvios ni código muerto.
- [x] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - Los pasos salen del documento MSP (2017) y la sección muestra la fuente debajo de los pasos (mismo bloque de fuente de CP-CU09, #163); el aviso educativo recuerda seguir todos los pasos del saber.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Migración:** los 11 saberes de la V11 tienen sus pasos en `saber_pasos_checklist`, en orden y sin repetir `orden` dentro del mismo saber.
- [ ] **CA-02 Ver los pasos:** en `/actividades-ancestrales/nueva`, al elegir un saber aparece "Pasos recomendados por el MSP" con sus pasos en orden, cada uno con la casilla "Lo realizamos" desmarcada; al desmarcar se muestra "¿Por qué no se realizó?".
- [ ] **CA-03 Cambio de saber:** al cambiar de saber se muestran los pasos del nuevo y se descartan las respuestas anteriores.
- [ ] **CA-04 Aviso educativo:** con pasos sin marcar, al pulsar **"Enviar a Revisión MSP"** aparece la ventana con Kinti y el texto exacto del paso 5 con los números correctos; **"Revisar pasos"** la cierra sin perder datos y deja el foco en los pasos; **"Enviar igual"** envía.
- [ ] **CA-05 Todo marcado:** con todos los pasos marcados el envío sigue directo, sin ventana.
- [ ] **CA-06 Regla de confianza:** una actividad con **0 pasos realizados** se guarda con `201`, `estado_verificacion = 'PENDIENTE'` y sin cambio de puntos.
- [ ] **CA-07 Guardado:** en `actividad_checklist_respuestas` queda una fila por cada paso del saber con `realizado` y `observacion`.
- [ ] **CA-08 Validación del checklist:** si `respuestasChecklist` trae un `pasoId` de otro saber, uno que no existe, un paso repetido o le falta un paso, responde `400` con *"El checklist no corresponde al saber ancestral seleccionado"* y **no** se guarda la actividad.
- [ ] **CA-09 Observación larga:** una observación de 301 caracteres responde `400` con *"La observación del paso admite hasta 300 caracteres"*.
- [ ] **CA-10 Bandeja MSP:** en `/msp/revision-actividades` cada actividad pendiente muestra `"Pasos MSP: {realizados}/{total}"`.
- [ ] **CA-11 Detalle de auditoría:** el detalle muestra "Checklist de pasos MSP" entre la bitácora y los participantes, con cada paso como "Realizado" o "No realizado" (con ícono y texto) y su observación; las observaciones con HTML se ven como texto.
- [ ] **CA-12 Casos borde:** una actividad registrada antes de la migración muestra *"Actividad registrada antes del checklist."*; un saber sin pasos no muestra la sección al registrar y en la auditoría muestra *"Este saber no tiene checklist registrado."*
- [ ] **CA-13 Reenvío:** al reenviar una actividad observada no se vuelve a pedir el checklist y el MSP sigue viendo las respuestas del primer envío.
- [ ] **CA-14 Decisión del MSP:** aprobar, observar o rechazar funciona igual que antes, sin importar cuántos pasos se marcaron.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`ActividadAncestralServiceImplTest`** (JUnit 5 + Mockito): guarda la actividad con sus respuestas; con 0 pasos realizados queda `PENDIENTE` (CA-06); lanza la excepción con el mensaje exacto para paso de otro saber, paso inexistente, repetido y faltante (CA-08).
- [ ] **`MspRevisionServiceImplTest`:** el resumen `pasosRealizados`/`totalPasos` y el detalle salen en orden (CA-10, CA-11).
- [ ] **`ActividadAncestralControllerTest`** (`@WebMvcTest`): `201` con checklist válido; `400` con los mensajes exactos de CA-08 y CA-09.
- [ ] **`SaberAncestralPublicoControllerTest`:** `GET /api/publico/saberes-ancestrales/{id}/pasos-checklist` responde `200` con los pasos en orden.
- [ ] **Integración (Testcontainers, MariaDB real):** si falla el guardado de una respuesta, no queda la actividad guardada sin su checklist (transacción, CA-07); la migración carga pasos para los 11 saberes (CA-01).
- [ ] **Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `SeccionChecklistPasos.test.tsx`: pasos en orden, campo de observación al desmarcar y reinicio al cambiar de saber (CA-02, CA-03).
  - `FormularioActividadAncestral.test.tsx`: la ventana de aviso aparece solo con pasos sin marcar; "Revisar pasos" conserva los datos; "Enviar igual" envía `respuestasChecklist` con todos los pasos (CA-04, CA-05).
  - `DetalleAuditoriaActividad.test.tsx`: muestra Realizado/No realizado con texto e ícono, observación y los dos mensajes de casos borde (CA-11, CA-12).
  - `BandejaRevisionActividades.test.tsx`: muestra "Pasos MSP: x/y" (CA-10).
