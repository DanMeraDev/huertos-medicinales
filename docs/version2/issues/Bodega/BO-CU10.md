---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU10: Reducir cantidad de abono orgánico o compost"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible"]
---

<!--
================================================================================
GUÍA RÁPIDA PARA EL EQUIPO (Y REGLAS PARA EL AGENTE DE IA):
1. Esta Issue es el contrato funcional y técnico. La IA NO debe inventar nombres
   de clases, endpoints, tablas ni campos que no estén especificados aquí.
2. El agente debe respetar estrictamente `AGENTS.md`, `CLAUDE.md` y `docs/`.
3. Reemplaza todos los textos entre corchetes `[...]` antes de crear la Issue.
4. El código va como en el diagrama de casos de uso: `<MÓDULO>-CUNN`
   (`HR-CU01` bien, `HR-UC01` mal). Es el mismo en el título y en la rama.
5. Agrega una etiqueta de área (`back`, `front`, `db`) y una de prioridad
   (`imprescindible`, `importante`, `deseable`) según docs/reglas/estandar-issues.md.
================================================================================
-->

## 1. Información General (PUDS)

* **Código:** `BO-CU10`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad`
* **Descripción:** `Permite al Responsable de Comunidad reducir la cantidad de un abono orgánico o compost de la bodega comunitaria cuando se usa en el huerto, se echa a perder o se regala. Usa el mismo formulario del ingreso de abonos (BO-CU07): se elige la categoría, se busca el abono por nombre, se ven su unidad, su descripción y su cantidad actual, y se indica cuánto restar. Es el mismo comportamiento que la reducción de herramientas (BO-CU06), con cantidades decimales en la unidad fija del registro (kg o L). Ningún registro se elimina ni se da de baja: la cantidad baja como mínimo hasta 0 y el registro se conserva para nuevos ingresos.`
* **Dependencias:** `Depende de BO-CU07 (#169: tabla bodega_abonos, unidad fija y buscador por categoría y nombre), de BO-CU08 (#170: pestaña "Abonos y compost", donde va el botón "Reducir cantidad" junto a "Registrar ingreso") y sigue el mismo patrón de BO-CU06 (#168). No crea tablas nuevas.`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD.`
2. `El usuario tiene una comunidad asociada (se obtiene del token, como en BO-CU07).`
3. `Existe al menos un registro en bodega_abonos para la comunidad (BO-CU07).`

### Postcondiciones
1. `La cantidad del registro elegido queda en cantidad actual − cantidad a reducir, en la unidad del registro (nunca menos de 0).`
2. `El registro no se elimina: si llega a 0, conserva su unidad y su descripción, aparece como "Sin stock" en BO-CU08 y se puede volver a usar en un ingreso (BO-CU07).`
3. `La base de datos actualiza sola la fecha de última modificación del registro (actualizado_en con ON UPDATE CURRENT_TIMESTAMP, igual que en BO-CU07).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"**, pestaña **"`Abonos y compost`"** (BO-CU08), y pulsa el botón **"`Reducir cantidad`"**, que está junto a "Registrar ingreso".
2. El **Sistema** despliega el formulario `/bodega/reducir-abono`, con los mismos campos y el mismo orden que el ingreso de abonos (BO-CU07):
   - `Categoría` (`categoria`: obligatorio, `ABONO_ORGANICO` o `COMPOST`). **Habilitado.**
   - `Nombre` (texto, obligatorio). **Habilitado.** Funciona como barra de búsqueda.
   - `Unidad` (solo lectura: "kg" o "L"). **Bloqueado** siempre: se muestra la del registro elegido.
   - `Descripción` (solo lectura). **Bloqueado** siempre: se muestra la del registro elegido, si tiene.
   - `Cantidad actual` (solo lectura, con su unidad). **Bloqueado** hasta elegir un abono.
   - `Cantidad a reducir` (`cantidadReducir`: número decimal, obligatorio, mayor a 0, hasta 2 decimales, como máximo la cantidad actual). **Bloqueado** hasta elegir un abono.
3. El **Responsable de Comunidad** elige la categoría y escribe parte del nombre.
4. Desde la **segunda letra**, el **Sistema** muestra los abonos de su comunidad **en esa categoría** cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes (el mismo buscador de BO-CU07). Ejemplo: "bok" → "Bokashi".
5. El **Responsable de Comunidad** elige un abono de la lista (por ejemplo, "Bokashi").
6. El **Sistema** muestra su unidad (`kg`), su descripción y su `Cantidad actual` (por ejemplo, `35.5 kg`), y habilita `Cantidad a reducir`.
7. El **Responsable de Comunidad** escribe la `Cantidad a reducir` (por ejemplo, `5.25`). El **Sistema** muestra debajo: *"Quedarán 30.25 kg en bodega"*.
8. El **Responsable de Comunidad** pulsa **"`Reducir cantidad`"**.
9. El **Sistema** muestra una ventana de confirmación: *"¿Reducir 5.25 kg de Bokashi? Quedarán 30.25 kg en bodega."* con los botones **"`Confirmar`"** y **"`Cancelar`"**.
10. El **Responsable de Comunidad** pulsa **"`Confirmar`"**.
11. El **Sistema** obtiene la comunidad del usuario desde el token (nunca de un id enviado en el cuerpo), verifica que el abono pertenezca a esa comunidad y que la cantidad a reducir no supere la cantidad actual, **resta** la cantidad y responde `200 OK` con el registro actualizado.
12. El **Sistema** limpia el formulario y muestra la notificación *"Cantidad reducida: Bokashi, 30.25 kg en bodega"* con el enlace **"`Ver inventario`"**, que abre la pestaña de abonos (`/bodega/inventario?pestana=abonos`, BO-CU08).

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **3a. El Responsable cambia la categoría después de elegir el abono:**
  - **Comportamiento:** El Sistema limpia el nombre, la unidad, la descripción y la cantidad actual, y vuelve a bloquear `Cantidad a reducir`.
* **4a. No hay coincidencias:**
  - **Comportamiento:** La lista muestra *"Sin coincidencias en esta categoría"*. A diferencia de BO-CU07, aquí **no se puede crear** un abono nuevo: solo se reduce lo que ya existe.
* **5a. El abono elegido tiene cantidad 0:**
  - **Comportamiento:** El Sistema muestra `Cantidad actual = 0` con su unidad, deja bloqueado `Cantidad a reducir` y el mensaje *"No hay cantidad en bodega para reducir"*.
* **10a. El Responsable pulsa "Cancelar" en la confirmación:**
  - **Comportamiento:** La ventana se cierra y el formulario conserva los datos.
* **11a. La cantidad a reducir supera la cantidad actual (HTTP 400 Bad Request):**
  - **Condición:** Por ejemplo, se piden 40 kg y hay 35.5 kg (también si otra persona redujo la cantidad entre la carga del formulario y la confirmación).
  - **Comportamiento:** El Sistema rechaza la petición con `ReglaNegocioException` (que el `GlobalExceptionHandler` ya convierte a 400, como en BO-CU06) y el mensaje exacto: *"Solo hay {cantidad} {unidad} en bodega. No se puede reducir más de esa cantidad"*. El formulario actualiza la `Cantidad actual` con el valor real.
* **11b. Campos vacíos o fuera de rango (HTTP 400 Bad Request):**
  - **Comportamiento:** Error junto al campo, sin borrar los demás datos. La categoría y el abono elegido se validan en el formulario; la cantidad se valida además en el servidor (`GlobalExceptionHandler`, `ProblemDetail`). Mensajes exactos:
    - `categoria` vacía: *"La categoría es obligatoria"*
    - Abono no elegido: *"Elige un abono o compost de la lista"*
    - `cantidadReducir` vacía: *"La cantidad a reducir es obligatoria"*
    - `cantidadReducir` menor o igual a 0: *"La cantidad a reducir debe ser mayor a 0"*
    - `cantidadReducir` con más de 2 decimales: *"La cantidad admite hasta 2 decimales"*
* **11c. El abono no existe o es de otra comunidad (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje exacto *"El abono o compost no existe en la bodega de tu comunidad"* (no revela si existe en otra comunidad).
* **11d. Usuario sin rol RESPONSABLE_COMUNIDAD (HTTP 403 Forbidden):**
  - **Comportamiento:** El Sistema rechaza la petición; el Técnico MSP solo consulta (BO-CU08).
* **Regla de negocio:** Ningún registro se elimina ni se marca como dado de baja; no se guarda motivo ni historial de reducciones, solo la cantidad resultante y la fecha de última actualización. La reducción siempre se hace en la unidad del registro (no hay conversión entre kg y L).

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `types.ts`: agrega `ReducirCantidadAbonoRequest` (`cantidadReducir: number`).
  - `bodegaApi.ts`: agrega `reducirCantidadAbono(id: number, data: ReducirCantidadAbonoRequest): Promise<AbonoResponse>` → `apiPost` a `POST /bodega/abonos/{id}/reducciones`. Reutiliza `buscarCoincidenciasAbono` (BO-CU07) para el buscador.
  - `FormularioMovimientoAbono.tsx` (de BO-CU07): agrega el modo `'REDUCCION'` al prop `modo`, sin duplicar el componente. En este modo:
    - El buscador (`BuscadorNombreBodega`) solo permite **elegir** un abono de la lista: no muestra "Nuevo abono" ni la confirmación de nombre parecido; si se escribe un nombre sin elegirlo, al enviar muestra *"Elige un abono o compost de la lista"*.
    - Unidad y descripción se muestran siempre **solo para leer** (las del abono elegido).
    - El campo se llama **"Cantidad a reducir"** (`inputMode="decimal"`, se lee con `leerCantidadDecimal` de BO-CU07, acepta coma o punto). Si la cantidad actual es 0, queda deshabilitado con *"No hay cantidad en bodega para reducir"*.
    - La vista previa resta y muestra la unidad con `formatearCantidadAbono`: *"Quedarán 30.25 kg en bodega"*.
    - El botón **"Reducir cantidad"** abre un `Modal` con *"¿Reducir {cantidad} {unidad} de {nombre}? Quedarán {total} {unidad} en bodega."* y los botones **"Confirmar"** / **"Cancelar"**.
    - Si el servidor responde 400 por superar la cantidad actual, muestra el mensaje junto al campo y vuelve a consultar el abono con `buscarCoincidenciasAbono` para actualizar la `Cantidad actual`.
    - Al terminar muestra `Notificacion` con *"Cantidad reducida: {nombre}, {total} {unidad} en bodega"* y el enlace **"Ver inventario"** a `/bodega/inventario?pestana=abonos`, y limpia el formulario.
  - `InventarioAbonos.tsx` (de BO-CU08): agrega, junto a **"Registrar ingreso"** y solo si `esResponsable`, el botón **"Reducir cantidad"** que navega a `/bodega/reducir-abono`.
  - `bodegaMockHandlers.ts`: agrega el handler MSW de `POST /bodega/abonos/:id/reducciones` (200 con la cantidad restada; 400 cuando se pide más de lo que hay; 404 para un id inexistente).
- [x] **Página / Ruteo (`frontend/src/pages/`):**
  - `ReducirAbonoPage.tsx`: título *"Reducir cantidad de abonos y compost"* y `FormularioMovimientoAbono modo="REDUCCION"`.
  - `App.tsx`: ruta `<Route path="/bodega/reducir-abono" element={<ReducirAbonoPage />} />`. Sin entrada nueva en el menú.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.BodegaController.java`):**
  - `POST /api/bodega/abonos/{id}/reducciones` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`, con `@Operation` en español. Recibe `@PathVariable Long id` y `@Valid @RequestBody ReducirCantidadAbonoRequest`; toma el correo de `authentication.getName()`. Retorna `200 OK` con `AbonoResponse` (BO-CU07).
- [x] **DTOs (`com.huertos.dto`):**
  - `ReducirCantidadAbonoRequest.java` (`record`): `@NotNull(message = "La cantidad a reducir es obligatoria") @DecimalMin(value = "0.01", message = "La cantidad a reducir debe ser mayor a 0") @Digits(integer = 8, fraction = 2, message = "La cantidad admite hasta 2 decimales") BigDecimal cantidadReducir`.
  - Reutiliza `AbonoResponse` (BO-CU07).
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`):**
  - `AbonoResponse reducirCantidadAbono(String correo, Long abonoId, ReducirCantidadAbonoRequest request)` con `@Transactional`: obtiene la comunidad con `obtenerComunidadIdPorCorreo`; busca el registro **con bloqueo pesimista** por id **y** comunidad (si no existe o es de otra comunidad, `RecursoNoEncontradoException` con *"El abono o compost no existe en la bodega de tu comunidad"*); si `cantidadReducir` supera la cantidad actual (comparando con `BigDecimal.compareTo`), lanza `ReglaNegocioException` con *"Solo hay {cantidad} {unidad} en bodega. No se puede reducir más de esa cantidad"*, donde la cantidad va sin ceros sobrantes (`stripTrailingZeros().toPlainString()`) y la unidad como "kg" o "L"; si no, resta y guarda. Nunca elimina el registro.
  - **Javadoc obligatorio** en `BodegaService.java`: *"Reduce la cantidad de un abono o compost de la comunidad del usuario, en la unidad fija del registro. La cantidad nunca queda por debajo de 0 y el registro nunca se elimina ni se marca como dado de baja; no se guarda motivo ni historial."*
  - No necesita `Clock`: `actualizado_en` lo llenan `@UpdateTimestamp` y la base.
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`):**
  - Reutiliza `toAbonoResponse` (BO-CU07); sin métodos nuevos.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** no aplica. Usa la tabla `bodega_abonos` de BO-CU07 (#169); su `CHECK (cantidad >= 0)` es la segunda barrera contra cantidades negativas.
- [x] **Entidad JPA:** reutiliza `com.huertos.model.BodegaAbono` (BO-CU07), sin cambios.
- [x] **Repository (`com.huertos.repository.BodegaAbonoRepository.java`, de BO-CU07):** agrega `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<BodegaAbono> findByIdAndComunidadId(Long id, Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Mismo formulario y buscador que BO-CU07 (la persona aprende uno solo); unidad y descripción visibles pero no editables; vista previa "Quedarán X kg en bodega" con su unidad; ventana de confirmación antes de restar; `Cantidad a reducir` bloqueada si la cantidad actual es 0; campo de cantidad que acepta decimales con coma o punto; mensajes exactos de la Sec. 3; lista de sugerencias accesible (`role="combobox"` / `listbox`); cada campo con `<label>`; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`; la comunidad se toma siempre del token y el backend verifica que el abono sea de esa comunidad antes de restar; el 404 no revela abonos de otras comunidades; la descripción se muestra como texto plano (anti-XSS); la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; la resta se hace con bloqueo pesimista sobre el registro (como BO-CU06) para que dos reducciones simultáneas no dejen una cantidad negativa; cantidades con `BigDecimal` para no perder decimales; el backend vuelve a validar la cantidad aunque el frontend ya la limite; `CHECK (cantidad >= 0)` en la tabla como segunda barrera; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Mantenibilidad:**
  - Reutiliza el formulario y el buscador de BO-CU07 en modo reducción, igual que BO-CU06 con BO-CU04 (un solo componente, sin duplicar código); Javadoc en el método de service que resta (regla: nunca por debajo de 0, nunca elimina el registro); enums `CategoriaAbono` y `UnidadAbono` de BO-CU07; mismo `BodegaController` / `BodegaService` y `features/bodega/`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Botón:** en la pestaña "Abonos y compost" el Responsable ve **"Reducir cantidad"** junto a "Registrar ingreso" y lleva a `/bodega/reducir-abono`; el Técnico MSP no lo ve.
- [ ] **CA-02 Mismo formulario:** el formulario tiene el mismo orden y bloqueo de campos que el ingreso de abonos; unidad y descripción aparecen solo para leer; cambiar la categoría limpia todo y vuelve a bloquear.
- [ ] **CA-03 Solo existentes:** el buscador solo sugiere abonos de la propia comunidad y categoría; no aparece "Nuevo abono"; sin elegir de la lista, al enviar muestra *"Elige un abono o compost de la lista"*.
- [ ] **CA-04 Reducir con decimales:** con "Bokashi" en 35.5 kg, reducir `5,25` o `5.25` muestra *"Quedarán 30.25 kg en bodega"* y la confirmación *"¿Reducir 5.25 kg de Bokashi? Quedarán 30.25 kg en bodega."*; al confirmar responde `200`, la tabla muestra 30.25 kg y se ve *"Cantidad reducida: Bokashi, 30.25 kg en bodega"*.
- [ ] **CA-05 Cancelar:** "Cancelar" cierra la confirmación sin cambiar nada y el formulario conserva los datos.
- [ ] **CA-06 Hasta 0 sin eliminar:** reducir todo deja la cantidad en 0; el registro sigue en la tabla con "Sin stock", conserva unidad y descripción y vuelve a aparecer en el buscador del ingreso.
- [ ] **CA-07 Cantidad en 0:** al elegir un abono en 0, "Cantidad a reducir" queda bloqueado con *"No hay cantidad en bodega para reducir"*.
- [ ] **CA-08 Más de lo que hay:** pedir 40 con 35.5 kg responde `400` con *"Solo hay 35.5 kg en bodega. No se puede reducir más de esa cantidad"*, la cantidad no cambia y el formulario muestra la cantidad real.
- [ ] **CA-09 Validación:** cantidad vacía, `0` o con más de 2 decimales (`1.234`) responde `400` con el mensaje exacto de la Sec. 3 (11b).
- [ ] **CA-10 Permisos:** reducir un abono de otra comunidad responde `404` con *"El abono o compost no existe en la bodega de tu comunidad"*; un Técnico MSP recibe `403`; sin token, `403`.
- [ ] **CA-11 Concurrencia:** dos reducciones simultáneas que juntas superan la cantidad: una se aplica y la otra recibe `400`; la cantidad nunca queda negativa.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito): resta con decimales sin perder precisión; deja en 0 sin eliminar; `ReglaNegocioException` con el mensaje exacto (cantidad sin ceros sobrantes y unidad "kg" o "L"); `RecursoNoEncontradoException` con abono inexistente o de otra comunidad (CA-04, CA-06, CA-08, CA-10).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `200` al reducir; `400` con los mensajes exactos de cantidad vacía, `0`, más de 2 decimales y mayor a la actual; `404`; `403` para `TECNICO_MSP`; `403` sin token (CA-08, CA-09, CA-10).
- [ ] **`BodegaAbonoIntegrationTest`** (de BO-CU07, `@SpringBootTest` + Testcontainers): dos reducciones concurrentes no dejan la cantidad negativa gracias al bloqueo pesimista (CA-11).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts`):**
  - `FormularioMovimientoAbono.test.tsx` (de BO-CU07), casos del modo `REDUCCION`: no ofrece crear; exige elegir de la lista; unidad y descripción solo para leer; acepta coma y punto; vista previa con resta y unidad; confirmación con "Confirmar" y "Cancelar"; bloqueo con cantidad 0; error 400 actualiza la cantidad actual; notificación final (CA-02 a CA-08).
  - `InventarioAbonos.test.tsx` (de BO-CU08): el botón "Reducir cantidad" aparece solo con `esResponsable` (CA-01).

