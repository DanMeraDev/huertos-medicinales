---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU04: Registrar herramienta o implemento en bodega comunitaria (migración V13, back y front)"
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

* **Código:** `BO-CU04`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad`
* **Descripción:** `Permite al Responsable de Comunidad registrar el ingreso de herramientas (palas, azadones, regaderas…) e implementos (mallas, estacas, mangueras…) en la bodega comunitaria. Cada herramienta o implemento tiene un único registro general por comunidad con su cantidad actual: si ya existe, el ingreso se suma a esa cantidad; si no existe, se crea. Para evitar registros duplicados (por ejemplo "Pala" y "Palas"), el nombre funciona como buscador que muestra las coincidencias ya registradas en la misma categoría. Incluye la creación de la tabla bodega_herramientas en su propia migración Flyway (V<N>__crear_bodega_herramientas.sql, con el siguiente número libre en develop al fusionar; los abonos van en la migración de BO-CU07).`
* **Dependencias:** `Lo consultan BO-CU05 (#167, inventario de herramientas) y BO-CU06 (#168, que resta de la cantidad actual sin eliminar el registro).`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD.`
2. `El usuario tiene una comunidad asociada (se obtiene del token, como en BO-CU01).`
3. `La migración de este caso de uso crea la tabla bodega_herramientas con un registro único por comunidad, categoría y nombre (nombres finales en la Sec. 4.3).`

### Postcondiciones
1. `Si la herramienta ya existía en esa comunidad y categoría, su cantidad queda en cantidad actual + cantidad de ingreso (no se crea otro registro).`
2. `Si no existía, se crea un registro nuevo en bodega_herramientas con cantidad = cantidad de ingreso, vinculado a la comunidad del Responsable.`
3. `La base de datos actualiza sola la fecha de última modificación del registro (actualizado_en con ON UPDATE CURRENT_TIMESTAMP, igual que bodega_material_vegetal en la V4).`
4. `El registro se ve con su nueva cantidad en la pestaña "Herramientas e implementos" de la bodega (BO-CU05).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"** en el menú y, en la pestaña **"`Herramientas e implementos`"** (BO-CU05), pulsa el botón **"`Registrar ingreso`"**.
2. El **Sistema** despliega el formulario `/bodega/ingreso-herramienta` con los campos en este orden:
   - `Categoría` (`categoria`: obligatorio, valores `HERRAMIENTA` o `IMPLEMENTO`; en pantalla "Herramienta" / "Implemento"). **Habilitado.**
   - `Nombre` (`nombre`: texto, obligatorio, máx. 100 caracteres). **Habilitado.** Funciona como barra de búsqueda.
   - `Cantidad actual` (solo lectura, número entero). **Bloqueado** hasta elegir o escribir un nombre.
   - `Cantidad de ingreso` (`cantidadIngreso`: número entero, obligatorio, de 1 a 9999). **Bloqueado** hasta elegir o escribir un nombre.
3. El **Responsable de Comunidad** elige la categoría y empieza a escribir el nombre.
4. Desde la **segunda letra**, el **Sistema** muestra debajo del campo una lista de las herramientas ya registradas por su comunidad **en la misma categoría** cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes. Ejemplos: "pa" → "Pala"; "illo" → "Tornillo". La lista se puede recorrer con las flechas del teclado y elegir con Enter.
5. El **Responsable de Comunidad** elige una coincidencia de la lista (por ejemplo, "Pala").
6. El **Sistema** completa el nombre, habilita los demás campos y muestra en `Cantidad actual` lo que hay hoy en bodega (por ejemplo, `15`).
7. El **Responsable de Comunidad** escribe la `Cantidad de ingreso` (por ejemplo, `1`). El **Sistema** muestra debajo el total que quedará: *"Quedarán 16 en bodega"*.
8. El **Responsable de Comunidad** pulsa **"`Registrar ingreso`"**.
9. El **Sistema** valida los campos, obtiene la comunidad del usuario autenticado desde el token (nunca de un id enviado en el cuerpo), busca el registro con la misma comunidad, categoría y nombre, y le **suma** la cantidad de ingreso.
10. El **Sistema** guarda el cambio y responde `200 OK` con el registro actualizado.
11. El **Sistema** limpia el formulario y muestra la notificación *"Ingreso registrado: Pala, 16 en bodega"* con el enlace **"`Ver inventario`"** (BO-CU05).

**Flujo alterno: herramienta nueva (no existe en la lista)**
- **5'.** Si ninguna coincidencia corresponde, el **Responsable de Comunidad** termina de escribir el nombre completo (por ejemplo, "Rastrillo").
- **6'.** El **Sistema** habilita los demás campos, muestra `Cantidad actual = 0` y la etiqueta *"Nueva herramienta"*.
- **7'–11'.** Igual que los pasos 7 a 11, pero el **Sistema** **crea** el registro nuevo con `cantidad = cantidadIngreso` y responde `201 Created`. Notificación: *"Rastrillo registrado en bodega: 3"*.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **3a. El Responsable cambia la categoría después de escribir el nombre:**
  - **Comportamiento:** El Sistema limpia el nombre, vuelve a bloquear `Cantidad actual` y `Cantidad de ingreso`, y la búsqueda se hace en la nueva categoría.
* **5a. Posible duplicado (se escribe un nombre nuevo parecido a uno existente):**
  - **Condición:** El nombre escrito no coincide exactamente con ninguno, pero la lista de coincidencias no está vacía (por ejemplo, escribe "Palas" y existe "Pala").
  - **Comportamiento:** Antes de guardar, el Sistema muestra una ventana de confirmación: *"Ya tienes registrado algo parecido: Pala. ¿Es una herramienta distinta?"* con los botones **"`Usar Pala`"** (cambia al registro existente y vuelve al paso 6) y **"`Sí, es distinta`"** (sigue con el flujo de herramienta nueva).
* **9a. El nombre coincide exactamente con uno existente aunque no se haya elegido de la lista:**
  - **Condición:** Mismo nombre en la misma comunidad y categoría, sin importar mayúsculas, tildes ni espacios al inicio, al final o repetidos ("pala", " Pala ").
  - **Comportamiento:** El Sistema **suma** al registro existente; nunca crea un segundo registro con el mismo nombre.
* **9b. Campos obligatorios vacíos o fuera de rango (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema rechaza la petición (`GlobalExceptionHandler`, `ProblemDetail` con error por campo) y muestra el error junto al campo, sin borrar los demás datos. Mensajes exactos:
    - `categoria` vacía: *"La categoría es obligatoria"*
    - `nombre` vacío: *"El nombre de la herramienta o implemento es obligatorio"*
    - `nombre` largo: *"El nombre admite hasta 100 caracteres"*
    - `cantidadIngreso` vacía: *"La cantidad de ingreso es obligatoria"*
    - `cantidadIngreso` menor a 1 o mayor a 9999: *"La cantidad de ingreso debe estar entre 1 y 9999"*
* **9c. El usuario no tiene comunidad asociada (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje actual de bodega: *"No existe una comunidad asociada al usuario"*.
* **9d. Usuario sin rol RESPONSABLE_COMUNIDAD (HTTP 403 Forbidden):**
  - **Comportamiento:** El Sistema rechaza la petición; el Técnico MSP solo consulta la bodega (BO-CU05).
* **9e. Dos personas crean la misma herramienta nueva al mismo tiempo (HTTP 409 Conflict):**
  - **Condición:** Ambas envían un nombre nuevo igual en la misma comunidad y categoría; la restricción `UNIQUE` rechaza la segunda inserción.
  - **Comportamiento:** El Sistema lanza `ConflictoException` con el mensaje exacto *"Esta herramienta se acaba de registrar. Vuelve a buscarla para sumar el ingreso"*; el formulario conserva los datos.
* **4a. No hay coincidencias:**
  - **Comportamiento:** La lista muestra *"Sin coincidencias en esta categoría"* y el Responsable sigue con el flujo de herramienta nueva.
* **Regla de negocio:** Los registros nunca se eliminan. Una herramienta cuya cantidad llega a 0 (por BO-CU06) conserva su registro y vuelve a aparecer en la búsqueda para registrar nuevos ingresos.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `types.ts`: agrega `CategoriaHerramienta = 'HERRAMIENTA' | 'IMPLEMENTO'`, `HerramientaResponse` (`id`, `comunidadId`, `categoria`, `nombre`, `cantidad`, `actualizadoEn`), `RegistrarIngresoHerramientaRequest` (`categoria`, `nombre`, `cantidadIngreso`) e `IngresoHerramientaResponse` (`herramienta`, `nueva`).
  - `bodegaApi.ts`: funciones `buscarCoincidenciasHerramienta(categoria, texto)` → `apiGet` a `GET /bodega/herramientas/coincidencias?categoria=…&texto=…` (texto con `encodeURIComponent`) y `registrarIngresoHerramienta(data)` → `apiPost` a `POST /bodega/herramientas/ingresos`, usando `api/client.ts`.
  - `normalizarTexto.ts`: función `normalizarTexto(texto)` (quita tildes con `normalize('NFD')`, pasa a minúsculas y une espacios repetidos). Es local de la feature: `AGENTS.md` no permite importar la de `solicitudes-publico`.
  - `BuscadorNombreBodega.tsx` y `BuscadorNombreBodega.css`: campo de nombre que funciona como buscador, **reutilizable** por BO-CU06, BO-CU07 y BO-CU10. Props: `etiqueta`, `valor`, `onCambiarTexto(texto)`, `buscar(texto) => Promise<Opcion[]>`, `onElegir(opcion)`, `deshabilitado`. Busca desde la 2.ª letra con espera de 300 ms entre teclas; muestra máximo 10 opciones; patrón accesible `role="combobox"` + `role="listbox"` + `aria-activedescendant` (flechas, Enter y Esc); si no hay resultados muestra *"Sin coincidencias en esta categoría"*.
  - `FormularioMovimientoHerramienta.tsx` y `FormularioMovimientoHerramienta.css`: formulario con prop `modo: 'INGRESO'` (BO-CU06 agrega `'REDUCCION'` reutilizando el mismo componente). Usa `Selector` (categoría), `BuscadorNombreBodega` (nombre), `CampoTexto` de solo lectura (cantidad actual) y `CampoTexto` `type="number"` (`min=1`, `max=9999`, cantidad de ingreso). Los campos de cantidad quedan deshabilitados hasta elegir o escribir un nombre; cambiar la categoría limpia el nombre y los vuelve a bloquear. Muestra la etiqueta *"Nueva herramienta"*, la vista previa *"Quedarán {total} en bodega"* y, ante un nombre nuevo con coincidencias parecidas, un `Modal` con *"Ya tienes registrado algo parecido: {nombre}. ¿Es una herramienta distinta?"* y los botones **"Usar {nombre}"** / **"Sí, es distinta"**. Al guardar muestra `Notificacion` con el texto del paso 11 o del flujo alterno según `nueva`, el enlace **"Ver inventario"** a `/bodega/inventario?pestana=herramientas` y limpia el formulario. Los errores 400/404/409 del back se muestran junto al campo o como notificación, sin borrar datos.
  - `bodegaMockHandlers.ts`: agrega `mockHerramientas` y los handlers MSW de coincidencias e ingreso (201 para nombre nuevo, 200 para existente, 400 con `errores` por campo).
- [x] **Página / Ruteo (`frontend/src/pages/`):**
  - `IngresoHerramientaPage.tsx`: página que muestra el título *"Ingreso de herramientas e implementos"* y `FormularioMovimientoHerramienta modo="INGRESO"`.
  - `App.tsx`: ruta `<Route path="/bodega/ingreso-herramienta" element={<IngresoHerramientaPage />} />` junto a las de bodega.
  - No se agrega entrada al menú (`Layout.tsx`): se llega desde el botón "Registrar ingreso" de la pestaña "Herramientas e implementos" (BO-CU05).

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.BodegaController.java`, ya existe con `@RequestMapping("/api/bodega")`):**
  - `GET /api/bodega/herramientas/coincidencias?categoria={HERRAMIENTA|IMPLEMENTO}&texto={texto}` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`. Toma el correo de `authentication.getName()`. Retorna `200 OK` con `List<HerramientaResponse>` (lista vacía si `texto` tiene menos de 2 caracteres).
  - `POST /api/bodega/herramientas/ingresos` → `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`. Recibe `@Valid @RequestBody RegistrarIngresoHerramientaRequest`. Retorna `ResponseEntity<IngresoHerramientaResponse>`: `201 Created` si `nueva = true` y `200 OK` si se sumó a un registro existente.
  - Ambos con `@Operation(summary = …)` en español, como los endpoints actuales de bodega.
- [x] **DTOs (`com.huertos.dto`):**
  - `RegistrarIngresoHerramientaRequest.java` (`record`):
    - `@NotNull(message = "La categoría es obligatoria") CategoriaHerramienta categoria`
    - `@NotBlank(message = "El nombre de la herramienta o implemento es obligatorio") @Size(max = 100, message = "El nombre admite hasta 100 caracteres") String nombre`
    - `@NotNull(message = "La cantidad de ingreso es obligatoria") @Min(value = 1, message = "La cantidad de ingreso debe estar entre 1 y 9999") @Max(value = 9999, message = "La cantidad de ingreso debe estar entre 1 y 9999") Integer cantidadIngreso`
  - `HerramientaResponse.java` (`record`): `Long id`, `Long comunidadId`, `CategoriaHerramienta categoria`, `String nombre`, `Integer cantidad`, `LocalDateTime actualizadoEn`. La reutilizan BO-CU05 y BO-CU06.
  - `IngresoHerramientaResponse.java` (`record`): `HerramientaResponse herramienta`, `boolean nueva`.
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`, ya existen):**
  - `List<HerramientaResponse> buscarCoincidenciasHerramienta(String correo, CategoriaHerramienta categoria, String texto)` (`@Transactional(readOnly = true)`): obtiene la comunidad con `obtenerComunidadIdPorCorreo`, normaliza el texto y, si tiene 2 o más caracteres, devuelve hasta 10 registros de esa comunidad y categoría cuyo nombre lo contiene, ordenados por nombre.
  - `IngresoHerramientaResponse registrarIngresoHerramienta(String correo, RegistrarIngresoHerramientaRequest request)` (`@Transactional`): obtiene la comunidad del correo; normaliza el nombre (quita espacios al inicio y al final y une espacios repetidos); busca el registro con bloqueo pesimista por comunidad, categoría y nombre; si existe, **suma** `cantidadIngreso` y devuelve `nueva = false`; si no existe, **crea** el registro con `cantidad = cantidadIngreso` y devuelve `nueva = true`. Si la inserción choca con la restricción `UNIQUE` (persistiendo con `saveAndFlush` para que la `DataIntegrityViolationException` salte dentro de la transacción y pueda capturarse), lanza `ConflictoException` con el mensaje del caso 9e.
  - **Javadoc obligatorio** en `BodegaService.java` para ambos métodos, documentando la regla: *"Cada herramienta o implemento tiene un único registro por comunidad, categoría y nombre (sin distinguir mayúsculas, tildes ni espacios sobrantes): el ingreso suma a ese registro o lo crea; nunca hay dos registros con el mismo nombre ni se eliminan registros."*
  - No necesita `Clock`: `creado_en` y `actualizado_en` los llenan `@CreationTimestamp` / `@UpdateTimestamp` y la base, como en `BodegaMaterialVegetal`.
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`, MapStruct, ya existe):**
  - `HerramientaResponse toHerramientaResponse(BodegaHerramienta herramienta)` con `@Mapping(source = "comunidad.id", target = "comunidadId")`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V<N>__crear_bodega_herramientas.sql`):** `<N>` es el siguiente número libre en `develop` al fusionar (hacer `git pull origin develop` antes del PR).
    ```sql
    CREATE TABLE bodega_herramientas (
        id              BIGINT AUTO_INCREMENT PRIMARY KEY,
        comunidad_id    BIGINT       NOT NULL,
        categoria       VARCHAR(20)  NOT NULL,
        nombre          VARCHAR(100) NOT NULL,
        cantidad        INT          NOT NULL DEFAULT 0,
        creado_en       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
        actualizado_en  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        CONSTRAINT fk_bodega_herramientas_comunidad FOREIGN KEY (comunidad_id) REFERENCES comunidades (id),
        CONSTRAINT uk_bodega_herramientas_comunidad_categoria_nombre UNIQUE (comunidad_id, categoria, nombre),
        CONSTRAINT ck_bodega_herramientas_cantidad CHECK (cantidad >= 0)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
    ```
  - La collation `utf8mb4_unicode_ci` compara sin distinguir mayúsculas ni tildes e ignora los espacios al final, así que el `UNIQUE` ya trata "Pala", "pala" y "Palá" como el mismo nombre.
- [x] **Entidad JPA (`com.huertos.model.BodegaHerramienta.java`) y enum (`com.huertos.model.CategoriaHerramienta.java`):**
  - `CategoriaHerramienta`: `HERRAMIENTA`, `IMPLEMENTO`.
  - `@Entity @Table(name = "bodega_herramientas")`, con Lombok `@Getter @Setter @NoArgsConstructor` como `BodegaMaterialVegetal`. Atributos: `Long id`; `@ManyToOne(fetch = FetchType.LAZY, optional = false) Comunidad comunidad`; `@Enumerated(EnumType.STRING) CategoriaHerramienta categoria`; `String nombre`; `Integer cantidad`; `@CreationTimestamp @Column(updatable = false) LocalDateTime creadoEn`; `@UpdateTimestamp LocalDateTime actualizadoEn`.
- [x] **Repository (`com.huertos.repository.BodegaHerramientaRepository.java`):** `JpaRepository<BodegaHerramienta, Long>` con:
  - `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<BodegaHerramienta> findByComunidadIdAndCategoriaAndNombre(Long comunidadId, CategoriaHerramienta categoria, String nombre);`
  - `List<BodegaHerramienta> findTop10ByComunidadIdAndCategoriaAndNombreContainingOrderByNombreAsc(Long comunidadId, CategoriaHerramienta categoria, String texto);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Categoría antes que nombre y campos de cantidad bloqueados hasta tener nombre; búsqueda de coincidencias desde 2 letras que evita duplicados, con confirmación cuando se escribe un nombre parecido a uno existente; vista previa del total ("Quedarán 16 en bodega"); mensajes exactos de la Sec. 3; lista de sugerencias accesible (`role="combobox"` / `listbox`, flechas y Enter); cada campo con `<label>`; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")` en el ingreso y en la búsqueda de coincidencias; la comunidad se toma siempre del token, por lo que la búsqueda solo devuelve herramientas de la propia comunidad y nadie puede sumar en la bodega de otra; la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; la suma se hace con bloqueo pesimista sobre el registro (como `BodegaMaterialVegetalRepository` en V1) para que dos ingresos simultáneos no se pisen; restricción `UNIQUE (comunidad_id, categoria, nombre)` y `CHECK (cantidad >= 0)` en la tabla como segunda barrera contra duplicados y negativos; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Mantenibilidad:**
  - Nombre normalizado en un solo lugar del service (sin espacios sobrantes, comparación sin mayúsculas ni tildes); Javadoc en el método de service que decide entre sumar o crear; enum `CategoriaHerramienta` reutilizable por BO-CU05 y BO-CU06; mismo `BodegaController` / `BodegaService` y `features/bodega/` de V1; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Migración:** al levantar con la nueva migración existe `bodega_herramientas` con `UNIQUE (comunidad_id, categoria, nombre)` y `CHECK (cantidad >= 0)`.
- [ ] **CA-02 Orden y bloqueo de campos:** en `/bodega/ingreso-herramienta` solo están habilitados Categoría y Nombre; Cantidad actual y Cantidad de ingreso se habilitan al elegir o escribir un nombre; cambiar la categoría limpia el nombre y los vuelve a bloquear.
- [ ] **CA-03 Buscador:** con 1 letra no sugiere nada; desde 2 letras sugiere solo herramientas de la **propia comunidad** y **categoría** cuyo nombre contiene lo escrito, sin importar mayúsculas ni tildes ("pa" → "Pala", "illo" → "Tornillo"); se usa con flechas y Enter; sin resultados muestra *"Sin coincidencias en esta categoría"*.
- [ ] **CA-04 Sumar a existente:** con "Pala" en 15, ingresar 1 muestra *"Quedarán 16 en bodega"*, responde `200`, la tabla queda con **un solo** registro "Pala" en 16 y se ve *"Ingreso registrado: Pala, 16 en bodega"*.
- [ ] **CA-05 Crear nueva:** un nombre sin coincidencias muestra *"Nueva herramienta"* y Cantidad actual 0; al guardar responde `201` y se ve *"{Nombre} registrado en bodega: {cantidad}"*.
- [ ] **CA-06 Nombre parecido:** escribir "Palas" con "Pala" existente muestra la confirmación; **"Usar Pala"** vuelve al registro existente y **"Sí, es distinta"** crea el nuevo.
- [ ] **CA-07 Sin duplicados:** enviar "pala", " Pala " o "Palá" con "Pala" existente suma al mismo registro; nunca aparece un segundo.
- [ ] **CA-08 Validación:** cada campo vacío o fuera de rango responde `400` con el mensaje exacto de la Sec. 3 (9b) junto al campo, sin borrar los demás datos.
- [ ] **CA-09 Permisos:** un Técnico MSP recibe `403` en ambos endpoints; sin token responde `403`; un Responsable nunca ve ni suma herramientas de otra comunidad.
- [ ] **CA-10 Concurrencia:** dos ingresos simultáneos a la misma herramienta dejan la suma de ambos; dos creaciones simultáneas del mismo nombre dejan un registro y la segunda recibe `409` con el mensaje del caso 9e.
- [ ] **CA-11 Accesibilidad y responsive:** el formulario y el buscador se usan solo con teclado y se ven bien desde 360px hasta escritorio.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito, `@ExtendWith(MockitoExtension.class)`): suma a un registro existente (`nueva = false`); crea uno nuevo (`nueva = true`); normaliza espacios del nombre antes de buscar; `DataIntegrityViolationException` al hacer `saveAndFlush` se convierte en `ConflictoException` con el mensaje exacto; coincidencias vacías con menos de 2 caracteres y filtradas por comunidad y categoría; `RecursoNoEncontradoException` sin comunidad (CA-04, CA-05, CA-07, CA-10).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `201` al crear y `200` al sumar; `400` con el mensaje exacto por cada campo inválido; `403` para `TECNICO_MSP`; `403` sin token; `200` en coincidencias (CA-04, CA-05, CA-08, CA-09).
- [ ] **`BodegaHerramientaIntegrationTest`** (`@SpringBootTest` + `@Import(TestcontainersConfiguration.class)`, MariaDB real): la migración crea la tabla; "pala", "Pala" y "Palá" terminan en un solo registro; `CHECK` rechaza cantidad negativa; dos ingresos concurrentes suman ambos, como `ResolucionConcurrenteIntegrationTest` (CA-01, CA-07, CA-10).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts` registrados en `src/test/mocks/handlers.ts`):**
  - `BuscadorNombreBodega.test.tsx`: no busca con 1 letra; muestra coincidencias desde 2; navegación con flechas, Enter y Esc; mensaje sin coincidencias (CA-03).
  - `FormularioMovimientoHerramienta.test.tsx`: campos bloqueados hasta tener nombre; cambiar categoría limpia; vista previa del total; confirmación de nombre parecido; notificación al sumar y al crear; errores del back junto al campo (CA-02, CA-04, CA-05, CA-06, CA-08).
  - `normalizarTexto.test.ts`: quita tildes, mayúsculas y espacios repetidos.

