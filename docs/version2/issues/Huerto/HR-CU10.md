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
* **Descripción:** `Permite al Responsable de Comunidad consultar todas las siembras registradas en los subhuertos de su comunidad, con filtros por subhuerto y por estado del cultivo, y actualizar el estado del ciclo de vida de cada siembra (SEMBRADO → EN_CRECIMIENTO → COSECHADO o PERDIDO). Cuando un cultivo se pierde, registra obligatoriamente la causa de pérdida (CausaFracaso) y una observación opcional. Es un registro de seguimiento: cambiar el estado no devuelve material a la bodega ni otorga puntos.`
* **Dependencias:** `Extiende HR-CU01 (SiembraController.java, SiembraServiceImpl.java, SiembraMapper.java, Siembra.java) y HR-CU04 (SubhuertoController.java). No requiere migraciones nuevas, porque la tabla siembras (V4__crear_huertos_bodega_y_siembras.sql) ya tiene estado_cultivo, causa_perdida y observacion_perdida.`

### Nota de diseño verificada sobre subhuertos (HR-CU01 / HR-CU04)
En el esquema real (`V4__crear_huertos_bodega_y_siembras.sql`) y en `SiembraServiceImpl.registrarSiembra`, **`siembras.subhuerto_id` es `NOT NULL`**: toda siembra pertenece a un `Subhuerto` del huerto de la comunidad. Por eso, **un huerto sin subhuertos configurados todavía no puede tener siembras**. Para evitar pantallas vacías sin salida:
- `GET /api/comunidad/siembras` responde `200 OK` con `[]` (nunca 404 ni 500).
- En `/huerto/siembras`, el frontend consulta en paralelo `GET /api/comunidad/subhuertos` y distingue dos casos:
  - **sin subhuertos configurados**: guía con un botón directo a `/huerto/subhuertos`;
  - **con subhuertos pero sin siembras**: guía a `/huerto/siembras/nueva`.
- Las siembras de un subhuerto **desactivado** se siguen listando como historial. En el filtro de subhuerto aparecen los subhuertos activos (de `GET /api/comunidad/subhuertos`) más, al final, los desactivados que tengan siembras, tomados del `nombreSubhuerto` de la propia lista de siembras.

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD y tiene una comunidad con su huerto asociado.`
2. `Para actualizar el estado de una siembra, debe existir al menos una siembra registrada (HR-CU01) en un subhuerto de su comunidad.`

### Postcondiciones
1. `El registro de siembras actualiza estado_cultivo, y actualizado_en se actualiza solo (@UpdateTimestamp / ON UPDATE CURRENT_TIMESTAMP).`
2. `Si el nuevo estado es PERDIDO, quedan guardadas causa_perdida (obligatoria) y observacion_perdida (opcional, máx. 300 caracteres).`
3. `Si el estado pasa a COSECHADO o PERDIDO, la siembra queda cerrada en un estado final y no puede volver a modificarse.`
4. `Cambiar el estado no modifica la bodega (no se devuelve material vegetal) ni los puntos de la comunidad o del huerto.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** entra a **"`Siembras del Huerto`"** (`/huerto/siembras`) desde su menú en `Layout.tsx`.
2. El **Sistema** consulta en paralelo `GET /api/comunidad/siembras` y `GET /api/comunidad/subhuertos`. Mientras tanto muestra *"Cargando siembras…"*. Luego despliega:
   - **Encabezado** con el botón **"`Registrar nueva siembra`"** (enlace a `/huerto/siembras/nueva`), habilitado cuando hay subhuertos.
   - **Filtros accesibles:**
     - **Subhuerto**: "Todos los subhuertos", más los subhuertos activos y los desactivados que tengan siembras (marcados *"(desactivado)"*).
     - **Estado del cultivo**: "Todos", "Sembrado", "En crecimiento", "Cosechado", "Perdido".
   - **Tabla responsiva** (desde 360px, con desplazamiento horizontal dentro de su contenedor) ordenada de la siembra más reciente a la más antigua. Por cada siembra muestra:
     - Subhuerto (`nombreSubhuerto`);
     - Planta (`nombreComunPlanta`, con una etiqueta de `cualidadTermica` en texto: "Caliente" o "Fría");
     - Cantidad sembrada (`cantidadSembrada`) y fecha de siembra (`fechaSiembra`, `dd/mm/aaaa`);
     - Fase lunar (`faseLunarSiembra`);
     - Estado actual (`estadoCultivo`, con `Insignia` y texto). Si está `PERDIDO`, muestra la causa (`causaPerdida`, con su etiqueta legible) y la observación (`observacionPerdida`), si existe;
     - Acción: botón **"`Actualizar estado`"** en las siembras activas (`SEMBRADO` o `EN_CRECIMIENTO`); en las finales (`COSECHADO` o `PERDIDO`), la etiqueta de texto *"Ciclo finalizado"*.
3. El **Responsable** pulsa **"`Actualizar estado`"** sobre una siembra en `SEMBRADO` o `EN_CRECIMIENTO`.
4. El **Sistema** abre `ModalActualizarEstadoSiembra` (`Modal.tsx`). Muestra el resumen de la siembra (planta, subhuerto, fecha y estado actual) y pide:
   - `Nuevo estado` (`estadoCultivo`, obligatorio):
     - desde `SEMBRADO` ofrece `EN_CRECIMIENTO`, `COSECHADO` y `PERDIDO`;
     - desde `EN_CRECIMIENTO` ofrece `COSECHADO` y `PERDIDO`.
   - Si elige `PERDIDO`, aparecen dos campos más:
     - `Causa de pérdida` (`causaPerdida`, obligatorio): un `Selector` con los 6 valores de `CausaFracaso`:
       - `HELADA_CLIMA_EXTREMO` = *"Helada o clima extremo"*
       - `PLAGA_ENFERMEDAD` = *"Plaga o enfermedad"*
       - `SEQUIA_FALTA_RIEGO` = *"Sequía o falta de riego"*
       - `SUELO_INADECUADO` = *"Suelo inadecuado"*
       - `DANIO_EXTERNO` = *"Daño externo"*
       - `CADUCIDAD_PUDRICION` = *"Caducidad o pudrición"*
     - `Observación (opcional)` (`observacionPerdida`): texto opcional, máx. 300 caracteres.
   - Si elige `COSECHADO` o `PERDIDO`, muestra el aviso exacto *"Este es un estado final: la siembra ya no podrá cambiar de estado."*
5. El **Responsable** pulsa **"`Guardar estado`"**.
6. El **Sistema** envía `PATCH /api/comunidad/siembras/{id}/estado` con `ActualizarEstadoSiembraRequest`.
7. El **Sistema** (backend):
   - obtiene la comunidad desde el token (nunca de un id enviado en el cuerpo);
   - busca la siembra **con bloqueo pesimista** por `id` y por comunidad, para que dos actualizaciones simultáneas no pasen la validación a la vez;
   - verifica la máquina de estados y que `causaPerdida` venga cuando `estadoCultivo == PERDIDO`;
   - guarda el cambio en `siembras` y responde `200 OK` con el `SiembraDetalleResponse` actualizado.
8. El **Sistema** cierra el modal, actualiza la fila en pantalla y muestra *"Estado de la siembra actualizado correctamente"*.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **2a. El huerto todavía no tiene subhuertos configurados:**
  - **Condición:** La comunidad aún no creó ningún subhuerto en `HR-CU04` (`GET /api/comunidad/subhuertos` devuelve `[]`).
  - **Comportamiento:** El backend devuelve `200 OK` con `[]` en las siembras. El frontend oculta la tabla y muestra `<KintiGuia variante="vacio" tamano="md" />` con el mensaje exacto *"Tu huerto aún no tiene subhuertos configurados. Crea al menos un subhuerto para poder registrar y dar seguimiento a tus siembras."* y el botón **"`Configurar subhuertos`"** hacia `/huerto/subhuertos`.
* **2b. El huerto tiene subhuertos, pero todavía no tiene siembras:**
  - **Comportamiento:** Se muestra `<KintiGuia variante="vacio" tamano="md" />` con *"Aún no has registrado siembras en tu huerto."* y el botón **"`Registrar nueva siembra`"** hacia `/huerto/siembras/nueva`.
* **2c. Los filtros no tienen resultados:**
  - **Comportamiento:** Se muestra *"No hay siembras que coincidan con los filtros seleccionados."* y el botón **"`Limpiar filtros`"**, que vuelve a "Todos los subhuertos" y "Todos".
* **2d. Falla la carga de las siembras o de los subhuertos (error de red o del servidor):**
  - **Comportamiento:** Se muestra `Notificacion` de error con el mensaje exacto *"No se pudieron cargar las siembras del huerto. Intenta de nuevo."* y el botón **"`Reintentar`"**, que repite las dos consultas.
* **2e. El usuario no tiene comunidad o huerto asociado (HTTP 404 Not Found):**
  - **Comportamiento:** El backend lanza `RecursoNoEncontradoException` con el mensaje exacto *"No existe una comunidad asociada al usuario"*, el mismo que bodega.
* **7a. Transición de estado inválida o estado final (HTTP 400 Bad Request):**
  - **Mensajes exactos** (`ReglaNegocioException`):
    - La siembra ya está en `COSECHADO` o `PERDIDO`: *"La siembra ya finalizó su ciclo y no puede cambiar de estado"*.
    - Se intenta pasar de `EN_CRECIMIENTO` a `SEMBRADO`: *"No se puede retroceder una siembra al estado sembrado"*.
    - Se intenta actualizar al mismo estado actual: *"La siembra ya se encuentra en el estado seleccionado"*.
* **7b. `PERDIDO` sin `causaPerdida`, u observación de más de 300 caracteres (HTTP 400 Bad Request):**
  - **Condición:** `estadoCultivo == PERDIDO` y `causaPerdida == null`, o `observacionPerdida` supera 300 caracteres.
  - **Comportamiento:**
    - Sin causa: `ReglaNegocioException` (HTTP `400`) con *"La causa de pérdida es obligatoria cuando el cultivo se marca como perdido"*.
    - Observación de más de 300: Bean Validation (`@Size(max = 300)`) con *"La observación de pérdida admite hasta 300 caracteres"*.
    - Si `estadoCultivo != PERDIDO`, el backend guarda `causaPerdida = null` y `observacionPerdida = null` aunque se hayan enviado.
* **7c. Siembra inexistente o de otra comunidad (HTTP 404 Not Found):**
  - **Condición:** El `{id}` no existe o pertenece al subhuerto de otra comunidad.
  - **Comportamiento:** `RecursoNoEncontradoException` (HTTP `404`) con el mensaje exacto *"La siembra no existe en el huerto de tu comunidad"*. No revela si la siembra existe en otra comunidad.
* **7d. Usuario sin rol RESPONSABLE_COMUNIDAD o sin sesión (HTTP 403 Forbidden):**
  - **Comportamiento:** Lo rechazan `SecurityConfig` (`/api/comunidad/**`) y `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`.
* **7e. Dos actualizaciones simultáneas de la misma siembra:**
  - **Condición:** Dos personas guardan un estado para la misma siembra al mismo tiempo (por ejemplo, una la marca `COSECHADO` y otra `PERDIDO`).
  - **Comportamiento:** Gracias al bloqueo pesimista, se aplica la primera. La segunda recibe `400` con *"La siembra ya finalizó su ciclo y no puede cambiar de estado"*.
* **8a. El backend rechaza el cambio (400 o 404) con el modal abierto:**
  - **Comportamiento:** El modal **no se cierra** y conserva lo elegido. Muestra el mensaje del backend dentro del modal y la fila de la tabla se refresca con el estado real de la siembra. Por ejemplo, si otra persona ya la cosechó, la fila pasa a *"Ciclo finalizado"*.
* **Reglas de negocio:**
  - **Transiciones válidas:** `SEMBRADO → EN_CRECIMIENTO`, `SEMBRADO → COSECHADO`, `SEMBRADO → PERDIDO`, `EN_CRECIMIENTO → COSECHADO` y `EN_CRECIMIENTO → PERDIDO`. `COSECHADO` y `PERDIDO` son estados finales.
  - Cambiar el estado **no** devuelve material vegetal a la bodega (`bodega_material_vegetal`), **no** otorga ni quita puntos (`puntos_comunidad`, `puntos_huerto`) y **no** borra la siembra.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Siembras (`frontend/src/features/huerto-siembras/`):**
  - `siembrasApi.ts`:
    - Agregar tipos `EstadoCultivo = 'SEMBRADO' | 'EN_CRECIMIENTO' | 'COSECHADO' | 'PERDIDO'` y `CausaFracaso = 'HELADA_CLIMA_EXTREMO' | 'PLAGA_ENFERMEDAD' | 'SEQUIA_FALTA_RIEGO' | 'SUELO_INADECUADO' | 'DANIO_EXTERNO' | 'CADUCIDAD_PUDRICION'`.
    - Extender `SiembraDetalle` con `estadoCultivo: EstadoCultivo`, `causaPerdida: CausaFracaso | null`, `observacionPerdida: string | null`.
    - Agregar **`ActualizarEstadoSiembraRequest`** (`estadoCultivo`, `causaPerdida?: CausaFracaso | null`, `observacionPerdida?: string | null`), replicando el nombre exacto del `record` DTO del backend.
    - Agregar `listarSiembrasComunidad(): Promise<SiembraDetalle[]>` (`apiGet('/comunidad/siembras')`) y `actualizarEstadoSiembra(id: number, datos: ActualizarEstadoSiembraRequest): Promise<SiembraDetalle>` (`apiPatch('/comunidad/siembras/' + id + '/estado', datos)`, reutilizando `apiPatch` ya existente en `frontend/src/api/client.ts`).
  - `ListaSiembrasView.tsx` + `.css`: consulta en paralelo siembras y subhuertos mostrando *"Cargando siembras…"* o error (*"No se pudieron cargar las siembras del huerto. Intenta de nuevo."* + `"Reintentar"`); los 3 estados vacíos guiados (sin subhuertos / sin siembras / sin coincidencias con filtros); filtros con `<label>` por estado y subhuerto (incluyendo al final los subhuertos desactivados que tengan siembras, marcados *"(desactivado)"* a partir de `nombreSubhuerto`); tabla responsiva desde 360px (desplazamiento horizontal dentro de su contenedor) con fecha `dd/mm/aaaa`, `cualidadTermica` y `estadoCultivo` indicados con texto (no solo color), botón `"Actualizar estado"` en `SEMBRADO`/`EN_CRECIMIENTO` y etiqueta de texto *"Ciclo finalizado"* en `COSECHADO`/`PERDIDO`.
  - `ModalActualizarEstadoSiembra.tsx`: `Modal` controlado con foco atrapado, cierre con `Esc` y retorno de foco; transiciones permitidas según el estado actual, selector condicional de `CausaFracaso` (etiquetas legibles en español), observación opcional (`maxLength={300}`), aviso exacto de estado final (*"Este es un estado final: la siembra ya no podrá cambiar de estado."*). Ante un error `400` o `404` del backend (`ApiError`), **el modal no se cierra**, conserva lo seleccionado, muestra el mensaje dentro del modal y refresca la fila en la tabla con el estado real.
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
  - Agregar en `SiembraService` con Javadoc (documentando las transiciones válidas, los estados finales y que el cambio no afecta bodega ni puntos):
    - `List<SiembraDetalleResponse> listarPorResponsable(String correoResponsable);`
    - `SiembraDetalleResponse actualizarEstado(String correoResponsable, Long siembraId, ActualizarEstadoSiembraRequest request);`
  - Implementar en `SiembraServiceImpl`:
    - `listarPorResponsable`: `@Transactional(readOnly = true)`, obtiene la comunidad por `findByResponsableCorreo` (`404` con *"No existe una comunidad asociada al usuario"* si no existe), retorna `siembraRepository.findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(comunidad.getId())` mapeado con `siembraMapper`.
    - `actualizarEstado`: `@Transactional`, busca con bloqueo pesimista (`siembraRepository.findByIdAndSubhuertoHuertoComunidadId(siembraId, comunidad.getId())`), aplica validaciones de máquina de estados y `causaPerdida`, limpia `causaPerdida` y `observacionPerdida` si `estadoCultivo != PERDIDO`, guarda y retorna `SiembraDetalleResponse`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** No aplica. Usa la tabla `siembras` existente de `V4__crear_huertos_bodega_y_siembras.sql` (`estado_cultivo`, `causa_perdida`, `observacion_perdida`).
- [x] **Entidad JPA y Enums existentes:** `Siembra.java`, `EstadoCultivo.java`, `CausaFracaso.java`.
- [x] **Repository (`com.huertos.repository.SiembraRepository.java`):**
  - Agregar:
    - `List<Siembra> findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(Long comunidadId);`
    - `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Siembra> findByIdAndSubhuertoHuertoComunidadId(Long id, Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Estados vacíos diferenciados: sin subhuertos, sin siembras y filtros sin resultados. Error de carga con "Reintentar" y estado *"Cargando siembras…"*.
  - Solo se ofrecen las transiciones válidas para el estado actual, y el aviso exacto de estado final se muestra antes de confirmar `COSECHADO` o `PERDIDO`.
  - Etiquetas legibles en español para `EstadoCultivo` y `CausaFracaso`. El estado y la cualidad térmica se indican con texto, no solo con color, y las siembras finales llevan *"Ciclo finalizado"*.
  - Modal con foco atrapado, cierre con `Esc` y devolución del foco al botón que lo abrió. Ante un error del backend el modal no se cierra y conserva los datos.
  - Cada campo con `<label>`; responsive desde 360px con la tabla desplazable dentro de su contenedor; contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")` y comunidad obtenida solo del token JWT, nunca de un id enviado en el cuerpo.
  - Aislamiento por `comunidadId` en la consulta y en la actualización (`404` ante siembras ajenas, sin revelar si existen).
  - La observación se muestra como texto plano (anti-XSS) y la API devuelve `record` Response, nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` / `@Transactional(readOnly = true)`.
  - La actualización busca la siembra con bloqueo pesimista (`PESSIMISTIC_WRITE`, como en bodega), para que dos cambios simultáneos no dejen la siembra en un estado inconsistente.
  - Máquina de estados validada en el servidor aunque el frontend ya limite las opciones.
  - Errores RFC 9457 vía `GlobalExceptionHandler`.
  - Cambiar el estado no toca la bodega ni los puntos (sin efectos colaterales).
- [x] **Mantenibilidad:**
  - Javadoc en `SiembraService` con las transiciones válidas, los estados finales y la regla de que no hay efectos en la bodega ni en los puntos.
  - Reutiliza `SiembraDetalleResponse` y `SiembraMapper`; las etiquetas de los enums se definen una sola vez en `features/huerto-siembras/`.
  - Sin código muerto ni comentarios obvios.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Consulta de siembras:** `GET /api/comunidad/siembras` lista únicamente las siembras de la comunidad autenticada ordenadas de más reciente a más antigua (fecha `dd/mm/aaaa`, `cualidadTermica` y estado con texto además de color) y permite filtrarlas por subhuerto y estado en pantalla.
- [ ] **CA-02 Huerto sin subhuertos configurados:** Si el huerto no tiene subhuertos, `GET /api/comunidad/siembras` devuelve `200 []` y la pantalla muestra a Kinti con el mensaje guiado y el botón **"Configurar subhuertos"** hacia `/huerto/subhuertos`.
- [ ] **CA-03 Transiciones válidas:** `SEMBRADO → EN_CRECIMIENTO`, `SEMBRADO → COSECHADO`, `EN_CRECIMIENTO → COSECHADO` y `SEMBRADO/EN_CRECIMIENTO → PERDIDO` (con `causaPerdida` y observación opcional) responden `200 OK` y actualizan la tabla; las siembras en estado final muestran *"Ciclo finalizado"*.
- [ ] **CA-04 Transiciones inválidas (HTTP 400):** Intentar cambiar una siembra ya `COSECHADO` o `PERDIDO`, retroceder de `EN_CRECIMIENTO` a `SEMBRADO`, o repetir el mismo estado responde `400` con el mensaje exacto.
- [ ] **CA-05 Validación de pérdida (HTTP 400):** Marcar `PERDIDO` sin `causaPerdida` o con `observacionPerdida` > 300 caracteres responde `400` con el mensaje exacto.
- [ ] **CA-06 Aislamiento y permisos (HTTP 404 / 403):** Intentar actualizar una siembra de otra comunidad responde `404` (*"La siembra no existe en el huerto de tu comunidad"*); un `TECNICO_MSP` o petición sin token recibe `403`.
- [ ] **CA-07 Concurrencia (`PESSIMISTIC_WRITE`):** Si dos personas actualizan simultáneamente la misma siembra, se aplica la primera y la segunda recibe `400` con *"La siembra ya finalizó su ciclo y no puede cambiar de estado"*.
- [ ] **CA-08 Sin efectos colaterales:** Pasar una siembra a `PERDIDO` no devuelve material a `bodega_material_vegetal`, y pasarla a `COSECHADO` o `PERDIDO` no suma ni resta puntos en comunidad ni en huerto.
- [ ] **CA-09 Modal abierto ante error (`400` / `404`):** Si el backend rechaza el cambio, el modal permanece abierto conservando lo elegido, muestra el mensaje de error dentro del modal y refresca la fila con el estado real.
- [ ] **CA-10 Error de carga y subhuertos desactivados:** Si falla la carga muestra *"No se pudieron cargar las siembras del huerto. Intenta de nuevo."* con **"Reintentar"**; las siembras de subhuertos desactivados se muestran en la tabla y aparecen al final del filtro marcadas *"(desactivado)"*.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/SiembraServiceImplTest.java`):** Listado por comunidad (incluyendo huerto sin subhuertos/siembras), todas las transiciones válidas, bloqueo en `COSECHADO`/`PERDIDO` (incluyendo escenario de actualización concurrente previa), rechazo de retroceso a `SEMBRADO`, `PERDIDO` sin `causaPerdida` (`400`), verificación de que no altera bodega ni puntos y siembra de otra comunidad (`404`).
- [ ] **Prueba de Controlador (`backend/src/test/java/com/huertos/controller/SiembraControllerTest.java`):** `@WebMvcTest` para `GET /api/comunidad/siembras` y `PATCH /api/comunidad/siembras/{id}/estado` (`200`, `400`, `403`, `404`).
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `ListaSiembrasView.test.tsx`: estado `"Cargando siembras…"`, error de carga con `"Reintentar"`, estado vacío sin subhuertos (botón a `/huerto/subhuertos`), estado vacío sin siembras (botón a `/huerto/siembras/nueva`), filtros por subhuerto (incluyendo `"(desactivado)"` al final) y estado, etiqueta *"Ciclo finalizado"* y actualización de estado vía modal.
  - `ModalActualizarEstadoSiembra.test.tsx`: transiciones ofrecidas según estado, aparición obligatoria de `CausaFracaso` al elegir `PERDIDO`, aviso de estado terminal, cierre con `Esc` con retorno de foco, y manejo de error `400`/`404` manteniendo el modal abierto con la selección y refrescando la fila.
