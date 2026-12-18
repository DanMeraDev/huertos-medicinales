---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU07: Registrar ingreso de abono orgánico o compost en bodega comunitaria"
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

* **Código:** `BO-CU07`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad`
* **Descripción:** `Permite al Responsable de Comunidad registrar el ingreso de abonos orgánicos (bocashi, humus, biol…) y compost en la bodega comunitaria. Sigue el mismo modelo que las herramientas (BO-CU04): cada abono tiene un único registro general por comunidad con su cantidad actual; si ya existe, el ingreso se suma; si no existe, se crea. El nombre funciona como buscador dentro de la categoría para evitar duplicados. Cada registro tiene una unidad fija (kilogramos o litros), elegida al crearlo, y una descripción opcional. Incluye la creación de la tabla bodega_abonos en su propia migración Flyway (V<N>__crear_bodega_abonos.sql, con el siguiente número libre en develop al fusionar; las herramientas van en la migración de BO-CU04).`
* **Dependencias:** `Usa el mismo formulario y buscador que BO-CU04 (#166). Lo consultan BO-CU08 (#170, pestaña "Abonos y compost") y BO-CU10 (#171, que reduce la cantidad sin eliminar el registro).`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD.`
2. `El usuario tiene una comunidad asociada (se obtiene del token, como en BO-CU04).`
3. `La migración de este caso de uso crea la tabla bodega_abonos con un registro único por comunidad, categoría y nombre (nombres finales en la Sec. 4.3).`

### Postcondiciones
1. `Si el abono ya existía en esa comunidad y categoría, su cantidad queda en cantidad actual + cantidad de ingreso, en la unidad del registro (no se crea otro registro y no cambian la unidad ni la descripción).`
2. `Si no existía, se crea un registro nuevo en bodega_abonos con categoría, nombre, unidad, descripción (si se escribió) y cantidad = cantidad de ingreso, vinculado a la comunidad del Responsable.`
3. `La base de datos actualiza sola la fecha de última modificación del registro (actualizado_en con ON UPDATE CURRENT_TIMESTAMP, igual que bodega_material_vegetal en la V4).`
4. `El registro se ve con su nueva cantidad en la pestaña "Abonos y compost" de la bodega (BO-CU08).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"**, pestaña **"`Abonos y compost`"** (BO-CU08), y pulsa el botón **"`Registrar ingreso`"**.
2. El **Sistema** despliega el formulario `/bodega/ingreso-abono` con los campos en este orden:
   - `Categoría` (`categoria`: obligatorio, valores `ABONO_ORGANICO` o `COMPOST`; en pantalla "Abono orgánico" / "Compost"). **Habilitado.**
   - `Nombre` (`nombre`: texto, obligatorio, máx. 100 caracteres). **Habilitado.** Funciona como barra de búsqueda.
   - `Unidad` (`unidad`: `KILOGRAMOS` o `LITROS`; en pantalla "kg" / "L"). **Bloqueado** hasta elegir o escribir un nombre.
   - `Descripción` (`descripcion`: texto, opcional, máx. 300 caracteres). **Bloqueado** hasta elegir o escribir un nombre.
   - `Cantidad actual` (solo lectura, con su unidad). **Bloqueado** hasta elegir o escribir un nombre.
   - `Cantidad de ingreso` (`cantidadIngreso`: número decimal, obligatorio, mayor a 0, hasta 2 decimales, máx. 9999.99). **Bloqueado** hasta elegir o escribir un nombre.
3. El **Responsable de Comunidad** elige la categoría y empieza a escribir el nombre.
4. Desde la **segunda letra**, el **Sistema** muestra los abonos ya registrados por su comunidad **en la misma categoría** cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes (el mismo buscador de BO-CU04). Ejemplo: "bok" → "Bokashi"; "mus" → "Humus de lombriz".
5. El **Responsable de Comunidad** elige una coincidencia de la lista (por ejemplo, "Bokashi").
6. El **Sistema** completa el nombre y muestra **solo para lectura** su unidad (`kg`), su descripción y su `Cantidad actual` (por ejemplo, `25 kg`). Habilita únicamente `Cantidad de ingreso`.
7. El **Responsable de Comunidad** escribe la `Cantidad de ingreso` (por ejemplo, `10.5`). El **Sistema** muestra debajo: *"Quedarán 35.5 kg en bodega"*.
8. El **Responsable de Comunidad** pulsa **"`Registrar ingreso`"**.
9. El **Sistema** valida los campos, obtiene la comunidad del usuario desde el token (nunca de un id enviado en el cuerpo), busca el registro con la misma comunidad, categoría y nombre, y le **suma** la cantidad de ingreso.
10. El **Sistema** guarda el cambio y responde `200 OK` con el registro actualizado.
11. El **Sistema** limpia el formulario y muestra la notificación *"Ingreso registrado: Bokashi, 35.5 kg en bodega"* con el enlace **"`Ver inventario`"**, que abre la pestaña de abonos (`/bodega/inventario?pestana=abonos`, BO-CU08).

**Flujo alterno: abono nuevo (no existe en la lista)**
- **5'.** Si ninguna coincidencia corresponde, el **Responsable de Comunidad** termina de escribir el nombre completo (por ejemplo, "Biol de alfalfa").
- **6'.** El **Sistema** habilita `Unidad` (por defecto `KILOGRAMOS`), `Descripción` y `Cantidad de ingreso`, muestra `Cantidad actual = 0` y la etiqueta *"Nuevo abono"*. Debajo de la unidad, la ayuda: *"La unidad no se puede cambiar después: elige kg para abonos sólidos y L para líquidos."*
- **7'–11'.** Igual que los pasos 7 a 11, pero el **Sistema** **crea** el registro nuevo con la unidad, la descripción y `cantidad = cantidadIngreso`, y responde `201 Created`. Notificación: *"Biol de alfalfa registrado en bodega: 20 L"*.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **3a. El Responsable cambia la categoría después de escribir el nombre:**
  - **Comportamiento:** El Sistema limpia el nombre, vuelve a bloquear los demás campos y la búsqueda se hace en la nueva categoría.
* **4a. No hay coincidencias:**
  - **Comportamiento:** La lista muestra *"Sin coincidencias en esta categoría"* y el Responsable sigue con el flujo de abono nuevo.
* **5a. Posible duplicado (se escribe un nombre nuevo parecido a uno existente):**
  - **Condición:** El nombre no coincide exactamente con ninguno, pero la lista de coincidencias no está vacía (por ejemplo, escribe "Bokashis" y existe "Bokashi").
  - **Comportamiento:** Antes de guardar, el Sistema muestra: *"Ya tienes registrado algo parecido: Bokashi. ¿Es un abono distinto?"* con los botones **"`Usar Bokashi`"** (vuelve al paso 6) y **"`Sí, es distinto`"** (sigue con el flujo de abono nuevo).
* **9a. El nombre coincide exactamente con uno existente aunque no se haya elegido de la lista:**
  - **Condición:** Mismo nombre en la misma comunidad y categoría, sin importar mayúsculas, tildes ni espacios sobrantes.
  - **Comportamiento:** El Sistema **suma** al registro existente en **su** unidad e ignora la unidad y la descripción enviadas; nunca crea un segundo registro con el mismo nombre.
* **9b. Campos obligatorios vacíos o fuera de rango (HTTP 400 Bad Request):**
  - **Comportamiento:** Error junto al campo (`GlobalExceptionHandler`, `ProblemDetail`), sin borrar los demás datos. Mensajes exactos:
    - `categoria` vacía: *"La categoría es obligatoria"*
    - `nombre` vacío: *"El nombre del abono o compost es obligatorio"*
    - `nombre` largo: *"El nombre admite hasta 100 caracteres"*
    - `unidad` vacía: *"La unidad es obligatoria"* (el formulario siempre la envía, por defecto `KILOGRAMOS`; si el abono ya existe, el servidor la ignora)
    - `descripcion` larga: *"La descripción admite hasta 300 caracteres"*
    - `cantidadIngreso` vacía: *"La cantidad de ingreso es obligatoria"*
    - `cantidadIngreso` menor o igual a 0 o mayor a 9999.99: *"La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99"*
    - `cantidadIngreso` con más de 2 decimales: *"La cantidad admite hasta 2 decimales"*
* **9e. Dos personas crean el mismo abono nuevo al mismo tiempo (HTTP 409 Conflict):**
  - **Condición:** Ambas envían un nombre nuevo igual en la misma comunidad y categoría; la restricción `UNIQUE` rechaza la segunda inserción.
  - **Comportamiento:** El Sistema lanza `ConflictoException` con el mensaje exacto *"Este abono se acaba de registrar. Vuelve a buscarlo para sumar el ingreso"*; el formulario conserva los datos.
* **9c. El usuario no tiene comunidad asociada (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje actual de bodega: *"No existe una comunidad asociada al usuario"*.
* **9d. Usuario sin rol RESPONSABLE_COMUNIDAD (HTTP 403 Forbidden):**
  - **Comportamiento:** El Sistema rechaza la petición; el Técnico MSP solo consulta la bodega (BO-CU08).
* **Regla de negocio:** Los registros nunca se eliminan. Un abono cuya cantidad llega a 0 (por BO-CU10) conserva su registro, su unidad y su descripción, y vuelve a aparecer en la búsqueda para nuevos ingresos. La unidad y la descripción solo se definen al crear el registro (no hay caso de uso para editarlas en V2).

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `types.ts`: agrega `CategoriaAbono = 'ABONO_ORGANICO' | 'COMPOST'`, `UnidadAbono = 'KILOGRAMOS' | 'LITROS'`, `AbonoResponse` (`id`, `comunidadId`, `categoria`, `nombre`, `unidad`, `descripcion`, `cantidad`, `actualizadoEn`), `RegistrarIngresoAbonoRequest` (`categoria`, `nombre`, `unidad`, `descripcion`, `cantidadIngreso`) e `IngresoAbonoResponse` (`abono`, `nueva`).
  - `bodegaApi.ts`: agrega `buscarCoincidenciasAbono(categoria, texto)` → `apiGet` a `GET /bodega/abonos/coincidencias?categoria=…&texto=…` y `registrarIngresoAbono(data)` → `apiPost` a `POST /bodega/abonos/ingresos`.
  - `formatearCantidadAbono.ts`: funciones `formatearCantidadAbono(cantidad, unidad)` → texto con hasta 2 decimales y su unidad ("35.5 kg", "20 L") y `leerCantidadDecimal(texto)` → número aceptando coma o punto ("10,5" → 10.5). Las reutilizan BO-CU08 y BO-CU10.
  - `FormularioMovimientoAbono.tsx` y `FormularioMovimientoAbono.css`: formulario con prop `modo: 'INGRESO'` (BO-CU10 agrega `'REDUCCION'` en este mismo componente). Usa `Selector` (categoría), `BuscadorNombreBodega` de BO-CU04 (nombre), `Selector` de unidad ("kg" / "L", por defecto kg), `CampoTexto` multilínea de descripción (máx. 300) y `CampoTexto` de cantidad (`inputMode="decimal"`). Comportamiento igual que el de herramientas: campos bloqueados hasta tener nombre; cambiar la categoría limpia y bloquea; con un abono **existente**, unidad, descripción y cantidad actual se muestran **solo para leer** y solo se habilita la cantidad de ingreso; con un abono **nuevo**, se habilitan unidad, descripción y cantidad, con la etiqueta *"Nuevo abono"* y la ayuda sobre la unidad. Muestra la vista previa con unidad, la confirmación de nombre parecido (`Modal`), la `Notificacion` final según `nueva` y el enlace **"Ver inventario"** a `/bodega/inventario?pestana=abonos`. Los errores 400/404/409 se muestran junto al campo o como notificación, sin borrar datos.
  - `bodegaMockHandlers.ts`: agrega `mockAbonos` y los handlers MSW de coincidencias e ingreso de abonos (201 nuevo, 200 existente, 400 con `errores` por campo).
- [x] **Página / Ruteo (`frontend/src/pages/`):**
  - `IngresoAbonoPage.tsx`: título *"Ingreso de abonos y compost"* y `FormularioMovimientoAbono modo="INGRESO"`.
  - `App.tsx`: ruta `<Route path="/bodega/ingreso-abono" element={<IngresoAbonoPage />} />`. Sin entrada nueva en el menú: se llega desde el botón "Registrar ingreso" de la pestaña "Abonos y compost" (BO-CU08).

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.BodegaController.java`, ya existe):**
  - `GET /api/bodega/abonos/coincidencias?categoria={ABONO_ORGANICO|COMPOST}&texto={texto}` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`. Retorna `200 OK` con `List<AbonoResponse>` (vacía si `texto` tiene menos de 2 caracteres).
  - `POST /api/bodega/abonos/ingresos` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`. Recibe `@Valid @RequestBody RegistrarIngresoAbonoRequest`. Retorna `ResponseEntity<IngresoAbonoResponse>`: `201 Created` si `nueva = true` y `200 OK` si se sumó.
  - Ambos con `@Operation` en español y el correo tomado de `authentication.getName()`.
- [x] **DTOs (`com.huertos.dto`):**
  - `RegistrarIngresoAbonoRequest.java` (`record`):
    - `@NotNull(message = "La categoría es obligatoria") CategoriaAbono categoria`
    - `@NotBlank(message = "El nombre del abono o compost es obligatorio") @Size(max = 100, message = "El nombre admite hasta 100 caracteres") String nombre`
    - `@NotNull(message = "La unidad es obligatoria") UnidadAbono unidad`
    - `@Size(max = 300, message = "La descripción admite hasta 300 caracteres") String descripcion`
    - `@NotNull(message = "La cantidad de ingreso es obligatoria") @DecimalMin(value = "0.01", message = "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99") @DecimalMax(value = "9999.99", message = "La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99") @Digits(integer = 8, fraction = 2, message = "La cantidad admite hasta 2 decimales") BigDecimal cantidadIngreso` (con `integer = 8`, igual que en `BO-CU10`, para que `10000` falle únicamente por `@DecimalMax` con su mensaje exacto y no colisione con `@Digits`)
  - `AbonoResponse.java` (`record`): `Long id`, `Long comunidadId`, `CategoriaAbono categoria`, `String nombre`, `UnidadAbono unidad`, `String descripcion`, `BigDecimal cantidad`, `LocalDateTime actualizadoEn`. La reutilizan BO-CU08 y BO-CU10.
  - `IngresoAbonoResponse.java` (`record`): `AbonoResponse abono`, `boolean nueva`.
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`, ya existen):**
  - `List<AbonoResponse> buscarCoincidenciasAbono(String correo, CategoriaAbono categoria, String texto)` (`@Transactional(readOnly = true)`): hasta 10 abonos de la comunidad del correo y de esa categoría cuyo nombre contiene el texto (mínimo 2 caracteres), ordenados por nombre.
  - `IngresoAbonoResponse registrarIngresoAbono(String correo, RegistrarIngresoAbonoRequest request)` (`@Transactional`): normaliza el nombre (espacios al inicio, al final y repetidos) y la descripción (vacía → `null`); busca con bloqueo pesimista por comunidad, categoría y nombre; si existe, **suma** `cantidadIngreso` e ignora `unidad` y `descripcion` (`nueva = false`); si no, **crea** el registro con unidad, descripción y cantidad (`nueva = true`). Si la inserción choca con el `UNIQUE` (persistiendo con `saveAndFlush` para que la `DataIntegrityViolationException` salte dentro de la transacción y pueda capturarse), lanza `ConflictoException` con el mensaje del caso 9e.
  - **Javadoc obligatorio** en `BodegaService.java`: *"Cada abono o compost tiene un único registro por comunidad, categoría y nombre (sin distinguir mayúsculas, tildes ni espacios sobrantes), con una unidad fija elegida al crearlo: el ingreso suma en esa unidad o crea el registro; la unidad y la descripción no cambian después y los registros nunca se eliminan."*
  - No necesita `Clock`: las fechas las llenan `@CreationTimestamp` / `@UpdateTimestamp` y la base.
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`, MapStruct):**
  - `AbonoResponse toAbonoResponse(BodegaAbono abono)` con `@Mapping(source = "comunidad.id", target = "comunidadId")`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V<N>__crear_bodega_abonos.sql`):** `<N>` es el siguiente número libre en `develop` al fusionar (hacer `git pull origin develop` antes del PR).
    ```sql
    CREATE TABLE bodega_abonos (
        id              BIGINT AUTO_INCREMENT PRIMARY KEY,
        comunidad_id    BIGINT         NOT NULL,
        categoria       VARCHAR(20)    NOT NULL,
        nombre          VARCHAR(100)   NOT NULL,
        unidad          VARCHAR(20)    NOT NULL,
        descripcion     VARCHAR(300)   NULL,
        cantidad        DECIMAL(10, 2) NOT NULL DEFAULT 0,
        creado_en       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
        actualizado_en  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        CONSTRAINT fk_bodega_abonos_comunidad FOREIGN KEY (comunidad_id) REFERENCES comunidades (id),
        CONSTRAINT uk_bodega_abonos_comunidad_categoria_nombre UNIQUE (comunidad_id, categoria, nombre),
        CONSTRAINT ck_bodega_abonos_cantidad CHECK (cantidad >= 0)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
    ```
  - Igual que en BO-CU04, la collation `utf8mb4_unicode_ci` hace que el `UNIQUE` trate "Bokashi", "bokashi" y "Bokashí" como el mismo nombre.
- [x] **Entidad JPA (`com.huertos.model.BodegaAbono.java`) y enums (`com.huertos.model.CategoriaAbono.java`, `com.huertos.model.UnidadAbono.java`):**
  - `CategoriaAbono`: `ABONO_ORGANICO`, `COMPOST`. `UnidadAbono`: `KILOGRAMOS`, `LITROS`.
  - `@Entity @Table(name = "bodega_abonos")` con Lombok `@Getter @Setter @NoArgsConstructor`. Atributos: `Long id`; `@ManyToOne(fetch = FetchType.LAZY, optional = false) Comunidad comunidad`; `@Enumerated(EnumType.STRING) CategoriaAbono categoria`; `String nombre`; `@Enumerated(EnumType.STRING) UnidadAbono unidad`; `String descripcion`; `BigDecimal cantidad`; `@CreationTimestamp @Column(updatable = false) LocalDateTime creadoEn`; `@UpdateTimestamp LocalDateTime actualizadoEn`.
- [x] **Repository (`com.huertos.repository.BodegaAbonoRepository.java`):** `JpaRepository<BodegaAbono, Long>` con:
  - `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<BodegaAbono> findByComunidadIdAndCategoriaAndNombre(Long comunidadId, CategoriaAbono categoria, String nombre);`
  - `List<BodegaAbono> findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(Long comunidadId, CategoriaAbono categoria, String texto);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Mismo formulario y buscador que BO-CU04 (categoría antes que nombre, campos bloqueados hasta tener nombre, confirmación ante nombres parecidos); unidad fija por registro con ayuda que explica cuándo usar kg o L; vista previa del total con su unidad ("Quedarán 35.5 kg en bodega"); campo de cantidad que acepta decimales con coma o punto; mensajes exactos de la Sec. 3; lista de sugerencias accesible (`role="combobox"` / `listbox`); cada campo con `<label>`; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")` en el ingreso y en la búsqueda de coincidencias; la comunidad se toma siempre del token, por lo que solo se ven y se suman abonos de la propia comunidad; la descripción se muestra como texto plano (anti-XSS); la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; la suma se hace con bloqueo pesimista sobre el registro (como BO-CU04) para que dos ingresos simultáneos no se pisen; cantidades con `BigDecimal` y columna `DECIMAL(10, 2)` (como `bodega_material_vegetal`) para no perder decimales; `UNIQUE (comunidad_id, categoria, nombre)` y `CHECK (cantidad >= 0)` en la tabla como segunda barrera; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Mantenibilidad:**
  - Reutiliza el buscador `BuscadorNombreBodega` y `normalizarTexto` de BO-CU04 y sigue el mismo patrón de formulario (con `modo`), agregando unidad y descripción; nombre normalizado en un solo lugar del service; Javadoc en el método de service que decide entre sumar o crear; enums `CategoriaAbono` y `UnidadAbono` reutilizables por BO-CU08 y BO-CU10; mismo `BodegaController` / `BodegaService` y `features/bodega/`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Migración:** al levantar con la nueva migración existe `bodega_abonos` con `cantidad DECIMAL(10, 2)`, `UNIQUE (comunidad_id, categoria, nombre)` y `CHECK (cantidad >= 0)`.
- [ ] **CA-02 Orden y bloqueo de campos:** en `/bodega/ingreso-abono` solo están habilitados Categoría y Nombre; los demás se habilitan al elegir o escribir un nombre; cambiar la categoría limpia y vuelve a bloquear.
- [ ] **CA-03 Buscador:** desde 2 letras sugiere solo abonos de la propia comunidad y categoría cuyo nombre contiene lo escrito, sin importar mayúsculas ni tildes ("bok" → "Bokashi"); sin resultados muestra *"Sin coincidencias en esta categoría"*.
- [ ] **CA-04 Sumar a existente:** con "Bokashi" en 25 kg, unidad y descripción aparecen solo para leer; ingresar `10,5` o `10.5` muestra *"Quedarán 35.5 kg en bodega"*, responde `200` y queda **un solo** registro en 35.50.
- [ ] **CA-05 Crear nuevo:** un nombre sin coincidencias muestra *"Nuevo abono"*, la ayuda de la unidad y kg por defecto; al guardar con L responde `201` y se ve *"{Nombre} registrado en bodega: {cantidad} L"*.
- [ ] **CA-06 Nombre parecido:** "Bokashis" con "Bokashi" existente muestra la confirmación con **"Usar Bokashi"** y **"Sí, es distinto"**.
- [ ] **CA-07 Sin duplicados ni cambio de unidad:** enviar "bokashi" o "Bokashí" con otra unidad suma al registro existente en **su** unidad; la unidad y la descripción no cambian.
- [ ] **CA-08 Decimales:** `0` y `10000` responden `400` con *"La cantidad de ingreso debe ser mayor a 0 y menor o igual a 9999.99"*; `1.234` responde `400` con *"La cantidad admite hasta 2 decimales"*.
- [ ] **CA-09 Validación:** cada campo vacío o largo responde `400` con el mensaje exacto de la Sec. 3 (9b) junto al campo, sin borrar los demás.
- [ ] **CA-10 Permisos:** un Técnico MSP recibe `403` en ambos endpoints; sin token `403`; un Responsable nunca ve ni suma abonos de otra comunidad.
- [ ] **CA-11 Concurrencia:** dos ingresos simultáneos al mismo abono suman ambos; dos creaciones simultáneas del mismo nombre dejan un registro y la segunda recibe `409` con el mensaje del caso 9e.
- [ ] **CA-12 Seguridad y accesibilidad:** una descripción con `<script>` se muestra como texto; el formulario se usa solo con teclado y se ve bien desde 360px.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito): suma en la unidad del registro e ignora unidad y descripción enviadas (`nueva = false`); crea con unidad y descripción (`nueva = true`); descripción vacía se guarda como `null`; normaliza el nombre; `DataIntegrityViolationException` al hacer `saveAndFlush` → `ConflictoException` con el mensaje exacto; coincidencias vacías con menos de 2 caracteres (CA-04, CA-05, CA-07, CA-11).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `201` al crear y `200` al sumar; `400` con los mensajes exactos de cada campo y de los decimales; `403` para `TECNICO_MSP`; `403` sin token (CA-08, CA-09, CA-10).
- [ ] **`BodegaAbonoIntegrationTest`** (`@SpringBootTest` + `@Import(TestcontainersConfiguration.class)`, MariaDB real): la migración crea la tabla; "bokashi", "Bokashi" y "Bokashí" terminan en un solo registro; los decimales se guardan sin perder precisión; `CHECK` rechaza cantidad negativa; dos ingresos concurrentes suman ambos (CA-01, CA-07, CA-11).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts`):**
  - `formatearCantidadAbono.test.ts`: formatea con unidad y hasta 2 decimales; lee coma y punto (CA-04).
  - `FormularioMovimientoAbono.test.tsx`: bloqueo de campos; existente con unidad y descripción solo para leer; nuevo con kg por defecto y ayuda; vista previa con unidad; confirmación de nombre parecido; notificaciones; errores del back junto al campo (CA-02, CA-04 a CA-09).

