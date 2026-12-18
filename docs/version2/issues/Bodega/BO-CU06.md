---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU06: Reducir cantidad de herramienta o implemento"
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

* **Código:** `BO-CU06`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad`
* **Descripción:** `Permite al Responsable de Comunidad reducir la cantidad de una herramienta o implemento de la bodega comunitaria cuando se daña, se pierde o deja de usarse. Usa el mismo formulario del ingreso (BO-CU04): se elige la categoría, se busca la herramienta por nombre, se ve su cantidad actual y se indica cuánto restar. Ningún registro se elimina ni se da de baja: la cantidad baja como mínimo hasta 0 y el registro se conserva para nuevos ingresos.`
* **Dependencias:** `Depende de BO-CU04 (#166: tabla bodega_herramientas, buscador por categoría y nombre) y de BO-CU05 (#167: vista de herramientas, donde va el botón "Reducir cantidad" junto a "Registrar ingreso"). No crea tablas nuevas.`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD.`
2. `El usuario tiene una comunidad asociada (se obtiene del token, como en BO-CU04).`
3. `Existe al menos un registro en bodega_herramientas para la comunidad (BO-CU04).`

### Postcondiciones
1. `La cantidad del registro elegido queda en cantidad actual − cantidad a reducir (nunca menos de 0).`
2. `El registro no se elimina: si llega a 0, sigue existiendo, aparece como "Sin stock" en BO-CU05 y se puede volver a usar en un ingreso (BO-CU04).`
3. `La base de datos actualiza sola la fecha de última modificación del registro (actualizado_en con ON UPDATE CURRENT_TIMESTAMP, igual que en BO-CU04).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"**, pestaña **"`Herramientas e implementos`"** (BO-CU05), y pulsa el botón **"`Reducir cantidad`"**, que está junto a "Registrar ingreso".
2. El **Sistema** despliega el formulario `/bodega/reducir-herramienta`, con los mismos campos y el mismo orden que el ingreso (BO-CU04):
   - `Categoría` (`categoria`: obligatorio, `HERRAMIENTA` o `IMPLEMENTO`). **Habilitado.**
   - `Nombre` (texto, obligatorio). **Habilitado.** Funciona como barra de búsqueda.
   - `Cantidad actual` (solo lectura). **Bloqueado** hasta elegir una herramienta.
   - `Cantidad a reducir` (`cantidadReducir`: número entero, obligatorio, desde 1 hasta la cantidad actual). **Bloqueado** hasta elegir una herramienta.
3. El **Responsable de Comunidad** elige la categoría y escribe parte del nombre.
4. Desde la **segunda letra**, el **Sistema** muestra las herramientas de su comunidad **en esa categoría** cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes (el mismo buscador de BO-CU04). Ejemplo: "pa" → "Pala".
5. El **Responsable de Comunidad** elige una herramienta de la lista (por ejemplo, "Pala").
6. El **Sistema** habilita los demás campos y muestra la `Cantidad actual` (por ejemplo, `16`).
7. El **Responsable de Comunidad** escribe la `Cantidad a reducir` (por ejemplo, `3`). El **Sistema** muestra debajo: *"Quedarán 13 en bodega"*.
8. El **Responsable de Comunidad** pulsa **"`Reducir cantidad`"**.
9. El **Sistema** muestra una ventana de confirmación: *"¿Reducir 3 de Pala? Quedarán 13 en bodega."* con los botones **"`Confirmar`"** y **"`Cancelar`"**.
10. El **Responsable de Comunidad** pulsa **"`Confirmar`"**.
11. El **Sistema** obtiene la comunidad del usuario desde el token (nunca de un id enviado en el cuerpo), verifica que la herramienta pertenezca a esa comunidad y que la cantidad a reducir no supere la cantidad actual, **resta** la cantidad y responde `200 OK` con el registro actualizado.
12. El **Sistema** limpia el formulario y muestra la notificación *"Cantidad reducida: Pala, 13 en bodega"* con el enlace **"`Ver inventario`"**, que abre la pestaña de herramientas (`/bodega/inventario?pestana=herramientas`, BO-CU05).

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **3a. El Responsable cambia la categoría después de elegir la herramienta:**
  - **Comportamiento:** El Sistema limpia el nombre y vuelve a bloquear `Cantidad actual` y `Cantidad a reducir`.
* **4a. No hay coincidencias:**
  - **Comportamiento:** La lista muestra *"Sin coincidencias en esta categoría"*. A diferencia de BO-CU04, aquí **no se puede crear** una herramienta nueva: solo se reduce lo que ya existe.
* **5a. La herramienta elegida tiene cantidad 0:**
  - **Comportamiento:** El Sistema muestra `Cantidad actual = 0`, deja bloqueado `Cantidad a reducir` y el mensaje *"No hay unidades en bodega para reducir"*.
* **10a. El Responsable pulsa "Cancelar" en la confirmación:**
  - **Comportamiento:** La ventana se cierra y el formulario conserva los datos.
* **11a. La cantidad a reducir supera la cantidad actual (HTTP 400 Bad Request):**
  - **Condición:** Por ejemplo, se piden 20 y hay 16 (también si otra persona redujo la cantidad entre la carga del formulario y la confirmación).
  - **Comportamiento:** El Sistema rechaza la petición con `ReglaNegocioException` (que el `GlobalExceptionHandler` ya convierte a 400, como la baja de material vegetal en V1) y el mensaje exacto: *"Solo hay {cantidad} en bodega. No se puede reducir más de esa cantidad"*. El formulario actualiza la `Cantidad actual` con el valor real.
* **11b. Campos vacíos o fuera de rango (HTTP 400 Bad Request):**
  - **Comportamiento:** Error junto al campo, sin borrar los demás datos. La categoría y la herramienta elegida se validan en el formulario; la cantidad se valida además en el servidor (`GlobalExceptionHandler`, `ProblemDetail`). Mensajes exactos:
    - `categoria` vacía: *"La categoría es obligatoria"*
    - Herramienta no elegida: *"Elige una herramienta o implemento de la lista"*
    - `cantidadReducir` vacía: *"La cantidad a reducir es obligatoria"*
    - `cantidadReducir` menor a 1: *"La cantidad a reducir debe ser al menos 1"*
* **11c. La herramienta no existe o es de otra comunidad (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje exacto *"La herramienta o implemento no existe en la bodega de tu comunidad"* (no revela si existe en otra comunidad).
* **11d. Usuario sin rol RESPONSABLE_COMUNIDAD (HTTP 403 Forbidden):**
  - **Comportamiento:** El Sistema rechaza la petición; el Técnico MSP solo consulta (BO-CU05).
* **Regla de negocio:** Ningún registro se elimina ni se marca como dado de baja; no se guarda motivo ni historial de reducciones, solo la cantidad resultante y la fecha de última actualización.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `types.ts`: agrega `ReducirCantidadHerramientaRequest` (`cantidadReducir: number`).
  - `bodegaApi.ts`: agrega `reducirCantidadHerramienta(id: number, data: ReducirCantidadHerramientaRequest): Promise<HerramientaResponse>` → `apiPost` a `POST /bodega/herramientas/{id}/reducciones`. Reutiliza `buscarCoincidenciasHerramienta` (BO-CU04) para el buscador.
  - `FormularioMovimientoHerramienta.tsx` (de BO-CU04): agrega el modo `'REDUCCION'` al prop `modo`, sin duplicar el componente. En este modo:
    - El buscador (`BuscadorNombreBodega`) solo permite **elegir** una herramienta de la lista: no muestra "Nueva herramienta" ni la confirmación de nombre parecido; si se escribe un nombre sin elegirlo, al enviar muestra *"Elige una herramienta o implemento de la lista"*.
    - El campo se llama **"Cantidad a reducir"** (`CampoTexto` `type="number"`, `min=1`, `max` = cantidad actual). Si la cantidad actual es 0, queda deshabilitado con el mensaje *"No hay unidades en bodega para reducir"*.
    - La vista previa resta: *"Quedarán {actual − reducir} en bodega"*.
    - El botón **"Reducir cantidad"** abre un `Modal` de confirmación con *"¿Reducir {n} de {nombre}? Quedarán {total} en bodega."* y los botones **"Confirmar"** / **"Cancelar"**; "Cancelar" cierra sin perder datos.
    - Si el servidor responde 400 por superar la cantidad actual, muestra el mensaje junto al campo y vuelve a consultar la herramienta con `buscarCoincidenciasHerramienta` para actualizar la `Cantidad actual` con el valor real.
    - Al terminar muestra `Notificacion` con *"Cantidad reducida: {nombre}, {total} en bodega"* y el enlace **"Ver inventario"** a `/bodega/inventario?pestana=herramientas`, y limpia el formulario.
  - `InventarioHerramientas.tsx` (de BO-CU05): agrega, junto a **"Registrar ingreso"** y solo si `esResponsable`, el botón **"Reducir cantidad"** que navega a `/bodega/reducir-herramienta`.
  - `bodegaMockHandlers.ts`: agrega el handler MSW de `POST /bodega/herramientas/:id/reducciones` (200 con la cantidad restada; 400 cuando se pide más de lo que hay; 404 para un id inexistente).
- [x] **Página / Ruteo (`frontend/src/pages/`):**
  - `ReducirHerramientaPage.tsx`: título *"Reducir cantidad de herramientas e implementos"* y `FormularioMovimientoHerramienta modo="REDUCCION"`.
  - `App.tsx`: ruta `<Route path="/bodega/reducir-herramienta" element={<ReducirHerramientaPage />} />`. Sin entrada nueva en el menú.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.BodegaController.java`, ya existe):**
  - `POST /api/bodega/herramientas/{id}/reducciones` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`, con `@Operation` en español. Recibe `@PathVariable Long id` y `@Valid @RequestBody ReducirCantidadHerramientaRequest`; toma el correo de `authentication.getName()`. Retorna `200 OK` con `HerramientaResponse` (BO-CU04).
- [x] **DTOs (`com.huertos.dto`):**
  - `ReducirCantidadHerramientaRequest.java` (`record`): `@NotNull(message = "La cantidad a reducir es obligatoria") @Min(value = 1, message = "La cantidad a reducir debe ser al menos 1") Integer cantidadReducir`.
  - Reutiliza `HerramientaResponse` (BO-CU04).
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`, ya existen):**
  - `HerramientaResponse reducirCantidadHerramienta(String correo, Long herramientaId, ReducirCantidadHerramientaRequest request)` con `@Transactional`: obtiene la comunidad con `obtenerComunidadIdPorCorreo`; busca el registro **con bloqueo pesimista** por id **y** comunidad (si no existe o es de otra comunidad, `RecursoNoEncontradoException` con *"La herramienta o implemento no existe en la bodega de tu comunidad"*); si `cantidadReducir` supera la cantidad actual, lanza `ReglaNegocioException` con *"Solo hay {cantidad} en bodega. No se puede reducir más de esa cantidad"*; si no, resta y guarda. Nunca elimina el registro.
  - **Javadoc obligatorio** en `BodegaService.java`: *"Reduce la cantidad de una herramienta o implemento de la comunidad del usuario. La cantidad nunca queda por debajo de 0 y el registro nunca se elimina ni se marca como dado de baja; no se guarda motivo ni historial."*
  - No necesita `Clock`: `actualizado_en` lo llenan `@UpdateTimestamp` y la base.
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`):**
  - Reutiliza `toHerramientaResponse` (BO-CU04); sin métodos nuevos.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** no aplica. Usa la tabla `bodega_herramientas` de BO-CU04 (#166); su `CHECK (cantidad >= 0)` es la segunda barrera contra cantidades negativas.
- [x] **Entidad JPA:** reutiliza `com.huertos.model.BodegaHerramienta` (BO-CU04), sin cambios.
- [x] **Repository (`com.huertos.repository.BodegaHerramientaRepository.java`, de BO-CU04):** agrega `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<BodegaHerramienta> findByIdAndComunidadId(Long id, Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Mismo formulario y buscador que BO-CU04 (la persona aprende uno solo); vista previa "Quedarán X en bodega"; ventana de confirmación antes de restar porque el cambio no se deshace solo; `Cantidad a reducir` bloqueada si la cantidad actual es 0; mensajes exactos de la Sec. 3; lista de sugerencias accesible (`role="combobox"` / `listbox`, flechas y Enter); cada campo con `<label>`; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`; la comunidad se toma siempre del token y el backend verifica que la herramienta sea de esa comunidad antes de restar; el 404 no revela herramientas de otras comunidades; la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; la resta se hace con bloqueo pesimista sobre el registro (como BO-CU04 y la baja de material vegetal de V1) para que dos reducciones simultáneas no dejen una cantidad negativa; el backend vuelve a validar la cantidad aunque el frontend ya la limite; `CHECK (cantidad >= 0)` en la tabla como segunda barrera; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Mantenibilidad:**
  - Reutiliza el formulario y el buscador de BO-CU04 (un solo componente con modo ingreso o reducción, sin duplicar código); Javadoc en el método de service que resta (regla: nunca por debajo de 0, nunca elimina el registro); mismo `BodegaController` / `BodegaService` y `features/bodega/`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Botón:** en la pestaña "Herramientas e implementos" el Responsable ve **"Reducir cantidad"** junto a "Registrar ingreso" y lleva a `/bodega/reducir-herramienta`; el Técnico MSP no lo ve.
- [ ] **CA-02 Mismo formulario:** el formulario tiene el mismo orden y bloqueo de campos que el ingreso; cambiar la categoría limpia el nombre y vuelve a bloquear.
- [ ] **CA-03 Solo existentes:** el buscador solo sugiere herramientas de la propia comunidad y categoría; no aparece "Nueva herramienta"; sin elegir una herramienta de la lista, al enviar muestra *"Elige una herramienta o implemento de la lista"*.
- [ ] **CA-04 Reducir:** con "Pala" en 16, reducir 3 muestra *"Quedarán 13 en bodega"* y la confirmación *"¿Reducir 3 de Pala? Quedarán 13 en bodega."*; al confirmar responde `200`, la tabla muestra 13 y se ve *"Cantidad reducida: Pala, 13 en bodega"*.
- [ ] **CA-05 Cancelar:** "Cancelar" cierra la confirmación sin cambiar nada y el formulario conserva los datos.
- [ ] **CA-06 Hasta 0 sin eliminar:** reducir todo deja la cantidad en 0; el registro sigue en la tabla con "Sin stock" y vuelve a aparecer en el buscador del ingreso.
- [ ] **CA-07 Cantidad en 0:** al elegir una herramienta en 0, "Cantidad a reducir" queda bloqueado con *"No hay unidades en bodega para reducir"*.
- [ ] **CA-08 Más de lo que hay:** pedir 20 con 16 responde `400` con *"Solo hay 16 en bodega. No se puede reducir más de esa cantidad"*, la cantidad no cambia y el formulario muestra la cantidad real.
- [ ] **CA-09 Validación:** `cantidadReducir` vacía o menor a 1 responde `400` con el mensaje exacto de la Sec. 3 (11b).
- [ ] **CA-10 Permisos:** reducir una herramienta de otra comunidad responde `404` con *"La herramienta o implemento no existe en la bodega de tu comunidad"*; un Técnico MSP recibe `403`; sin token `403`.
- [ ] **CA-11 Concurrencia:** dos reducciones simultáneas que juntas superan la cantidad: una se aplica y la otra recibe `400`; la cantidad nunca queda negativa.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito): resta y guarda; deja en 0 sin eliminar; `ReglaNegocioException` con el mensaje exacto al superar la cantidad; `RecursoNoEncontradoException` con herramienta inexistente o de otra comunidad (CA-04, CA-06, CA-08, CA-10).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `200` al reducir; `400` con los mensajes exactos de cantidad vacía, menor a 1 y mayor a la actual; `404`; `403` para `TECNICO_MSP`; `403` sin token (CA-08, CA-09, CA-10).
- [ ] **`BodegaHerramientaIntegrationTest`** (de BO-CU04, `@SpringBootTest` + Testcontainers): dos reducciones concurrentes no dejan la cantidad negativa gracias al bloqueo pesimista (CA-11).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts`):**
  - `FormularioMovimientoHerramienta.test.tsx` (de BO-CU04), casos del modo `REDUCCION`: no ofrece crear; exige elegir de la lista; vista previa con resta; confirmación con "Confirmar" y "Cancelar"; bloqueo con cantidad 0; error 400 actualiza la cantidad actual; notificación final (CA-02 a CA-08).
  - `InventarioHerramientas.test.tsx` (de BO-CU05): el botón "Reducir cantidad" aparece solo con `esResponsable` (CA-01).

