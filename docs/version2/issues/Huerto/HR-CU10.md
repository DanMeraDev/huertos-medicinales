---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "HR-CU10: Consultar siembras del huerto y actualizar estado del cultivo con causa de pérdida"
labels: ["caso-de-uso", "back", "front", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `HR-CU10`
* **Iteración:** `Iteración C2`
* **Actor Principal:** `Responsable de Comunidad`
* **Descripción:** Permite al Responsable de Comunidad consultar todas las siembras registradas en los subhuertos de su comunidad (con filtros por subhuerto y estado del cultivo) y actualizar el estado del ciclo de vida de cada siembra (`SEMBRADO` → `EN_CRECIMIENTO` → `COSECHADO` o `PERDIDO`), registrando obligatoriamente la causa de pérdida (`CausaFracaso`) y una observación opcional cuando un cultivo se pierde.
* **Dependencias:** Extiende `HR-CU01` (`SiembraController.java`, `SiembraServiceImpl.java`, `SiembraMapper.java`, `Siembra.java`) y `HR-CU04` (`SubhuertoController.java`). **No requiere migraciones nuevas**, porque la tabla `siembras` (`V4__crear_huertos_bodega_y_siembras.sql`) ya cuenta con `estado_cultivo`, `causa_perdida` y `observacion_perdida`.

### Nota de diseño verificada sobre subhuertos (HR-CU01 / HR-CU04)
En el esquema real (`V4__crear_huertos_bodega_y_siembras.sql`) y en `SiembraServiceImpl.registrarSiembra`, **`siembras.subhuerto_id` es `NOT NULL`**: toda siembra pertenece obligatoriamente a un `Subhuerto` activo del huerto de la comunidad. Por lo tanto, **un huerto sin subhuertos configurados todavía no puede tener siembras registradas**. Para evitar confusión o pantallas vacías sin salida:
- `GET /api/comunidad/siembras` responde `200 OK` con lista vacía `[]` (nunca error 404/500).
- En la vista `/huerto/siembras`, el frontend consulta en paralelo `GET /api/comunidad/subhuertos` y distingue explícitamente el caso **"sin subhuertos configurados"** (guiando con un botón directo a `/huerto/subhuertos`) del caso **"con subhuertos pero sin siembras"** (guiando a `/huerto/siembras/nueva`).

### Precondiciones
1. El usuario ha iniciado sesión con rol `RESPONSABLE_COMUNIDAD` y tiene una comunidad con su `Huerto` asociado.
2. Para poder actualizar el estado de una siembra, debe existir al menos una siembra registrada (`HR-CU01`) en un subhuerto de su comunidad.

### Postcondiciones
1. El registro en `siembras` actualiza `estado_cultivo` (y `actualizado_en` automáticamente por `@UpdateTimestamp` / `ON UPDATE CURRENT_TIMESTAMP`).
2. Si el nuevo estado es `PERDIDO`, quedan persistidos `causa_perdida` (obligatoria) y `observacion_perdida` (opcional, máx. 300 caracteres).
3. Si el estado pasa a `COSECHADO` o `PERDIDO`, la siembra queda cerrada en estado terminal y no puede volver a modificarse.

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **`"Siembras del Huerto"`** (`/huerto/siembras`) desde su panel de rol en `Layout.tsx`.
2. El **Sistema** consulta en paralelo `GET /api/comunidad/siembras` y `GET /api/comunidad/subhuertos` y despliega:
   - Encabezado con botón **`"Registrar nueva siembra"`** (enlace a `/huerto/siembras/nueva`, habilitado cuando existen subhuertos).
   - Filtros accesibles por **Subhuerto** (`Todos los subhuertos` + lista de subhuertos del huerto) y por **Estado del cultivo** (`Todos`, `Sembrado`, `En crecimiento`, `Cosechado`, `Perdido`).
   - Listado/tabla responsiva (adaptada desde `360px`) mostrando por cada siembra: Subhuerto (`nombreSubhuerto`), Planta (`nombreComunPlanta` + badge de `cualidadTermica`), Cantidad sembrada (`cantidadSembrada`), Fecha de siembra (`fechaSiembra`), Fase lunar (`faseLunarSiembra`), Estado actual (`estadoCultivo` con `Insignia`, y si está `PERDIDO` muestra la etiqueta de `causaPerdida` y su `observacionPerdida`), y el botón **`"Actualizar estado"`** (visible solo en siembras activas `SEMBRADO` o `EN_CRECIMIENTO`).
3. El **Responsable** pulsa **`"Actualizar estado"`** sobre una siembra en estado `SEMBRADO` o `EN_CRECIMIENTO`.
4. El **Sistema** abre `ModalActualizarEstadoSiembra` (`Modal.tsx`) mostrando el resumen de la siembra (planta, subhuerto, fecha y estado actual) y solicitando:
   - `Nuevo estado` (`estadoCultivo`: obligatorio; si está en `SEMBRADO` ofrece `EN_CRECIMIENTO`, `COSECHADO`, `PERDIDO`; si está en `EN_CRECIMIENTO` ofrece `COSECHADO`, `PERDIDO`).
   - Si elige `PERDIDO`, despliega dinámicamente:
     - `Causa de pérdida` (`causaPerdida`: obligatorio, `Selector` con los 6 valores de `CausaFracaso`: `HELADA_CLIMA_EXTREMO` = *"Helada o clima extremo"*, `PLAGA_ENFERMEDAD` = *"Plaga o enfermedad"*, `SEQUIA_FALTA_RIEGO` = *"Sequía o falta de riego"*, `SUELO_INADECUADO` = *"Suelo inadecuado"*, `DANIO_EXTERNO` = *"Daño externo"*, `CADUCIDAD_PUDRICION` = *"Caducidad o pudrición"*).
     - `Observación (opcional)` (`observacionPerdida`: texto opcional, máx. 300 caracteres).
   - Si elige `COSECHADO` o `PERDIDO`, muestra un aviso claro de que es un **estado final** que no podrá revertirse.
5. El **Responsable** pulsa **`"Guardar estado"`**.
6. El **Sistema** envía `PATCH /api/comunidad/siembras/{id}/estado` con `ActualizarEstadoSiembraRequest`.
7. El **Sistema** (backend) obtiene la comunidad del JWT, valida que la siembra pertenezca al huerto de esa comunidad, verifica la máquina de estados y la obligatoriedad de `causaPerdida` si `estadoCultivo == PERDIDO`, persiste el cambio en `siembras` y responde `200 OK` con `SiembraDetalleResponse` actualizado.
8. El **Sistema** cierra el modal, actualiza la fila en pantalla y muestra la notificación *"Estado de la siembra actualizado correctamente"*.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **2a. El huerto aún no tiene subhuertos configurados (`subhuertos.length === 0`):**
  - **Condición:** La comunidad todavía no ha creado ningún subhuerto en `HR-CU04`.
  - **Comportamiento:** El backend devuelve `200 OK` con `[]`. El frontend oculta la tabla y muestra `<KintiGuia variante="vacio" tamano="md" />` con el mensaje exacto: *"Tu huerto aún no tiene subhuertos configurados. Crea al menos un subhuerto para poder registrar y dar seguimiento a tus siembras."* y el botón **`"Configurar subhuertos"`** hacia `/huerto/subhuertos`.
* **2b. El huerto tiene subhuertos, pero aún no tiene siembras (`siembras.length === 0`):**
  - **Comportamiento:** Muestra `<KintiGuia variante="vacio" tamano="md" />` con *"Aún no has registrado siembras en tu huerto."* y el botón **`"Registrar nueva siembra"`** hacia `/huerto/siembras/nueva`.
* **2c. Sin resultados con los filtros activos:**
  - **Comportamiento:** Muestra *"No hay siembras que coincidan con los filtros seleccionados."* y el botón **`"Limpiar filtros"`**.
* **7a. Transición de estado inválida o estado terminal (HTTP 400 Bad Request):**
  - **Condición:**
    - Siembra ya está en `COSECHADO` o `PERDIDO` → `ReglaNegocioException`: *"La siembra ya finalizó su ciclo y no puede cambiar de estado"*.
    - Intento de pasar de `EN_CRECIMIENTO` a `SEMBRADO` → `ReglaNegocioException`: *"No se puede retroceder una siembra al estado sembrado"*.
    - Intento de actualizar al mismo estado actual → `ReglaNegocioException`: *"La siembra ya se encuentra en el estado seleccionado"*.
* **7b. Estado `PERDIDO` sin `causaPerdida` u observación > 300 caracteres (HTTP 400 Bad Request):**
  - **Condición:** `estadoCultivo == PERDIDO` y `causaPerdida == null`, o `observacionPerdida` supera 300 caracteres.
  - **Comportamiento:**
    - Sin causa: `ReglaNegocioException` (HTTP `400`) → *"La causa de pérdida es obligatoria cuando el cultivo se marca como perdido"*.
    - Observación > 300: Bean Validation (`@Size(max = 300)`) → *"La observación de pérdida admite hasta 300 caracteres"*.
    - Si `estadoCultivo != PERDIDO`, el backend conserva `causaPerdida = null` y `observacionPerdida = null`.
* **7c. Siembra inexistente o perteneciente a otra comunidad (HTTP 404 Not Found):**
  - **Condición:** El `{id}` no existe o pertenece al subhuerto de otra comunidad.
  - **Comportamiento:** `RecursoNoEncontradoException` (HTTP `404`) con el mensaje exacto: *"La siembra no existe en el huerto de tu comunidad"*.
* **7d. Usuario sin rol `RESPONSABLE_COMUNIDAD` o sin sesión (HTTP 403 Forbidden):**
  - **Comportamiento:** Rechazado por `SecurityConfig` (`/api/comunidad/**`) y `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Siembras (`frontend/src/features/huerto-siembras/`):**
  - `siembrasApi.ts`:
    - Agregar tipos `EstadoCultivo = 'SEMBRADO' | 'EN_CRECIMIENTO' | 'COSECHADO' | 'PERDIDO'` y `CausaFracaso = 'HELADA_CLIMA_EXTREMO' | 'PLAGA_ENFERMEDAD' | 'SEQUIA_FALTA_RIEGO' | 'SUELO_INADECUADO' | 'DANIO_EXTERNO' | 'CADUCIDAD_PUDRICION'`.
    - Extender `SiembraDetalle` con `estadoCultivo: EstadoCultivo`, `causaPerdida: CausaFracaso | null`, `observacionPerdida: string | null`.
    - Agregar `ActualizarEstadoSiembraPayload` (`estadoCultivo`, `causaPerdida?: CausaFracaso | null`, `observacionPerdida?: string | null`).
    - Agregar `listarSiembrasComunidad(): Promise<SiembraDetalle[]>` (`apiGet('/comunidad/siembras')`) y `actualizarEstadoSiembra(id: number, datos: ActualizarEstadoSiembraPayload): Promise<SiembraDetalle>` (`apiPatch('/comunidad/siembras/' + id + '/estado', datos)`).
  - `ListaSiembrasView.tsx` + `.css`: filtros por subhuerto y estado, los 3 estados vacíos guiados (sin subhuertos / sin siembras / sin coincidencias con filtros), tabla responsiva (`Tabla`, `Insignia`, `Boton`, `Selector`, `KintiGuia`, `Notificacion`) y apertura de modal de actualización.
  - `ModalActualizarEstadoSiembra.tsx`: `Modal` controlado con transiciones permitidas según el estado actual, selector condicional de `CausaFracaso` (etiquetas legibles en español), campo opcional de observación (`maxLength={300}`), aviso de estado terminal y manejo de `ApiError`.
- [x] **Páginas, Ruteo y Menú (`frontend/src/pages/`, `App.tsx`, `Layout.tsx`):**
  - `SiembrasHuertoPage.tsx`: envuelve `<ListaSiembrasView />` con título *"Siembras del Huerto"*.
  - `App.tsx`: agrega `<Route path="/huerto/siembras" element={<SiembrasHuertoPage />} />`.
  - `Layout.tsx`: agrega `{ nombre: 'Siembras del Huerto', ruta: '/huerto/siembras' }` en `OPCIONES_POR_ROL.RESPONSABLE_COMUNIDAD`.
  - `RegistroSiembraPage.tsx`: al registrar con éxito, redirige a `/huerto/siembras` (en lugar de `/huerto/subhuertos`) para ver de inmediato la siembra registrada.
- [x] **Mocks MSW (`frontend/src/test/mocks/handlers.ts`):**
  - Agregar `GET */api/comunidad/siembras` y `PATCH */api/comunidad/siembras/:id/estado` (200, 400 transición inválida / falta causa, 404), y completar `causaPerdida: null`, `observacionPerdida: null` en el handler existente de `POST */api/comunidad/siembras`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.SiembraController.java`):**
  - Mantener `POST /api/comunidad/siembras`.
  - Agregar `GET /api/comunidad/siembras` (`@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`, `@Operation`) → retorna `200 OK` `List<SiembraDetalleResponse>`.
  - Agregar `PATCH /api/comunidad/siembras/{id}/estado` (`@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`, `@Operation`) → recibe `@PathVariable Long id` y `@Valid @RequestBody ActualizarEstadoSiembraRequest request`, retorna `200 OK` `SiembraDetalleResponse`.
- [x] **DTOs (`com.huertos.dto`):**
  - Crear `ActualizarEstadoSiembraRequest.java` (`record`):
    ```java
    public record ActualizarEstadoSiembraRequest(
            @NotNull(message = "El estado del cultivo es obligatorio")
            EstadoCultivo estadoCultivo,
            CausaFracaso causaPerdida,
            @Size(max = 300, message = "La observación de pérdida admite hasta 300 caracteres")
            String observacionPerdida
    ) {}
    ```
  - Extender `SiembraDetalleResponse.java` (`record`) agregando al final `CausaFracaso causaPerdida` y `String observacionPerdida` (actualizar `SiembraMapper.java` — MapStruct los mapeará directamente por nombre desde `Siembra` — y ajustar constructores en tests existentes de `Siembra`).
- [x] **Service (`com.huertos.service.SiembraService.java` y `com.huertos.service.impl.SiembraServiceImpl.java`):**
  - Agregar en `SiembraService` con Javadoc (documentando las reglas de transición):
    - `List<SiembraDetalleResponse> listarPorResponsable(String correoResponsable);`
    - `SiembraDetalleResponse actualizarEstado(String correoResponsable, Long siembraId, ActualizarEstadoSiembraRequest request);`
  - Implementar en `SiembraServiceImpl`:
    - `listarPorResponsable`: `@Transactional(readOnly = true)`, obtiene la comunidad por `findByResponsableCorreo`, retorna `siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(comunidad.getId())` mapeado con `siembraMapper`.
    - `actualizarEstado`: `@Transactional`, busca con `siembraRepository.findByIdAndSubhuertoHuertoComunidadId(siembraId, comunidad.getId())`, aplica validaciones de máquina de estados y `causaPerdida`, guarda y retorna `SiembraDetalleResponse`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** No aplica. Usa la tabla `siembras` existente de `V4__crear_huertos_bodega_y_siembras.sql` (`estado_cultivo`, `causa_perdida`, `observacion_perdida`).
- [x] **Entidad JPA y Enums existentes:** `Siembra.java`, `EstadoCultivo.java`, `CausaFracaso.java`.
- [x] **Repository (`com.huertos.repository.SiembraRepository.java`):**
  - Agregar:
    - `List<Siembra> findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(Long comunidadId);`
    - `Optional<Siembra> findByIdAndSubhuertoHuertoComunidadId(Long id, Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Estados vacíos diferenciados (sin subhuertos vs. sin siembras vs. filtros), aviso explícito de estado terminal antes de confirmar `COSECHADO`/`PERDIDO`, etiquetas legibles para `CausaFracaso`, accesible por teclado y responsive desde 360px.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`, comunidad obtenida exclusivamente del token JWT y aislamiento estricto por `comunidadId` (`404` ante recursos ajenos).
- [x] **Fiabilidad (Ausencia de fallos):**
  - `@Transactional` / `@Transactional(readOnly = true)`, máquina de estados validada en servidor y respuestas de error RFC 9457 vía `GlobalExceptionHandler`.
- [x] **Mantenibilidad:**
  - Javadoc en `SiembraService` detallando las transiciones válidas, reutilización de `SiembraDetalleResponse` y `SiembraMapper`, cero código muerto.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Consulta de siembras:** `GET /api/comunidad/siembras` lista únicamente las siembras de la comunidad autenticada ordenadas de más reciente a más antigua y permite filtrarlas por subhuerto y estado en pantalla.
- [ ] **CA-02 Huerto sin subhuertos configurados:** Si el huerto no tiene subhuertos, `GET /api/comunidad/siembras` devuelve `200 []` y la pantalla muestra a Kinti con el mensaje guiado y el botón **"Configurar subhuertos"** hacia `/huerto/subhuertos`.
- [ ] **CA-03 Transiciones válidas:** `SEMBRADO → EN_CRECIMIENTO`, `SEMBRADO → COSECHADO`, `EN_CRECIMIENTO → COSECHADO` y `SEMBRADO/EN_CRECIMIENTO → PERDIDO` (con `causaPerdida` y observación opcional) responden `200 OK` y actualizan la tabla.
- [ ] **CA-04 Transiciones inválidas (HTTP 400):** Intentar cambiar una siembra ya `COSECHADO` o `PERDIDO`, retroceder de `EN_CRECIMIENTO` a `SEMBRADO`, o repetir el mismo estado responde `400` con el mensaje exacto.
- [ ] **CA-05 Validación de pérdida (HTTP 400):** Marcar `PERDIDO` sin `causaPerdida` o con `observacionPerdida` > 300 caracteres responde `400` con el mensaje exacto.
- [ ] **CA-06 Aislamiento y permisos (HTTP 404 / 403):** Intentar actualizar una siembra de otra comunidad responde `404` (*"La siembra no existe en el huerto de tu comunidad"*); un `TECNICO_MSP` o petición sin token recibe `403`.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/SiembraServiceImplTest.java`):** Listado por comunidad (incluyendo huerto sin subhuertos/siembras), todas las transiciones válidas, bloqueo en `COSECHADO`/`PERDIDO`, rechazo de retroceso a `SEMBRADO`, `PERDIDO` sin `causaPerdida` (`400`) y siembra de otra comunidad (`404`).
- [ ] **Prueba de Controlador (`backend/src/test/java/com/huertos/controller/SiembraControllerTest.java`):** `@WebMvcTest` para `GET /api/comunidad/siembras` y `PATCH /api/comunidad/siembras/{id}/estado` (`200`, `400`, `403`, `404`).
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `ListaSiembrasView.test.tsx`: estado vacío sin subhuertos (botón a `/huerto/subhuertos`), estado vacío sin siembras (botón a `/huerto/siembras/nueva`), filtros por subhuerto y estado, y actualización de estado vía modal.
  - `ModalActualizarEstadoSiembra.test.tsx`: transiciones ofrecidas según estado, aparición obligatoria de `CausaFracaso` al elegir `PERDIDO`, aviso de estado terminal y manejo de error `400`.

