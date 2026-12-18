---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU05: Consultar inventario de herramientas e implementos (Responsable y Técnico MSP; vista Bodega 3 pestañas)"
labels: ["caso-de-uso", "back", "front", "imprescindible"]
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

* **Código:** `BO-CU05`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad (consulta la bodega de su comunidad)` y `Técnico MSP (consulta la bodega de cualquier comunidad, solo lectura)`
* **Descripción:** `Permite consultar el inventario de herramientas e implementos de la bodega comunitaria. Organiza la vista de Bodega (/bodega/inventario) en 3 pestañas: Material vegetal (la tabla que ya existe en V1), Herramientas e implementos (este caso de uso) y Abonos y compost (que se llena en BO-CU08, #170). La pestaña de herramientas muestra una tabla con el registro general de cada herramienta (nombre, categoría y cantidad actual), un filtro por categoría (Todas, Herramientas o Implementos) y una barra de búsqueda por nombre para encontrar una herramienta rápidamente.`
* **Dependencias:** `Muestra los registros creados en BO-CU04 (#166). BO-CU06 (#168) agrega, junto a "Registrar ingreso", el botón "Reducir cantidad" (ningún registro se elimina) y BO-CU08 (#170) llena la pestaña de abonos. Reutiliza la vista /bodega/inventario y el selector de comunidad del Técnico MSP de BO-CU02 (V1).`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD (con comunidad asociada) o TECNICO_MSP.`
2. `Existe la vista /bodega/inventario de V1 con la tabla de material vegetal y, para el Técnico MSP, el selector "Seleccionar Comunidad".`
3. `Existe la tabla bodega_herramientas creada en BO-CU04 (#166).`

### Postcondiciones
1. `No se modifica ningún dato: es un caso de uso de solo consulta.`
2. `El usuario ve el registro general de cada herramienta o implemento de la comunidad con su cantidad actual, incluidos los que están en 0.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"** en el menú (`/bodega/inventario`).
2. El **Sistema** muestra el título `"Inventario de Bodega"`, el nombre de la comunidad y 3 pestañas (la pestaña activa queda en la dirección, por ejemplo `/bodega/inventario?pestana=herramientas`, para poder enlazarla y volver a ella): **"`Material vegetal`"** (seleccionada por defecto, con la tabla actual de V1 sin cambios), **"`Herramientas e implementos`"** y **"`Abonos y compost`"**.
3. El **Responsable de Comunidad** pulsa la pestaña **"`Herramientas e implementos`"**.
4. El **Sistema** obtiene la comunidad del usuario autenticado desde el token y muestra:
   - El botón **"`Registrar ingreso`"**, que lleva al formulario de BO-CU04 (`/bodega/ingreso-herramienta`).
   - El filtro **"`Categoría`"** con 3 opciones: **"`Todas`"** (seleccionada por defecto), **"`Herramientas`"** e **"`Implementos`"** (`categoria`: `HERRAMIENTA` o `IMPLEMENTO`).
   - La barra de búsqueda **"`Buscar por nombre`"** (texto, opcional, máx. 100 caracteres), con el ícono de lupa y un botón para limpiarla.
   - El contador *"Mostrando {n} de {total}"* sobre la tabla.
   - La tabla con todos los registros de la comunidad, ordenados alfabéticamente por nombre, con las columnas:
     - `Nombre` (`nombre`)
     - `Categoría` (`categoria`: "Herramienta" o "Implemento")
     - `Cantidad actual` (`cantidad`: número entero; si es 0, se muestra la etiqueta *"Sin stock"* con texto y no solo con color)
     - `Última actualización` (`actualizadoEn`: fecha en formato `dd/mm/aaaa`; la llena la base de datos con `ON UPDATE CURRENT_TIMESTAMP`)
5. El **Responsable de Comunidad** escribe en la barra de búsqueda, por ejemplo `pala`.
6. El **Sistema** filtra la tabla mientras escribe (sin pulsar ningún botón) y deja solo los registros cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes. Ejemplo: `pala` → solo el registro general "Pala" con su categoría, su cantidad actual y su última actualización.
7. El **Responsable de Comunidad** elige **"`Herramientas`"** en el filtro de categoría. El **Sistema** deja solo las herramientas, **combinando** el filtro con el texto de búsqueda si lo hay (por ejemplo, categoría Herramientas + `pa` → "Pala"; los implementos no aparecen aunque coincidan con el texto).
8. El **Responsable de Comunidad** pulsa **"`Limpiar filtros`"** y el **Sistema** vuelve a "Todas", borra el texto de búsqueda y muestra todos los registros.

**Flujo del Técnico MSP (solo lectura)**
- **1'.** El **Técnico MSP** accede a **"`Bodega`"** y elige la comunidad en el selector **"`Seleccionar Comunidad`"** (el mismo de V1, que aplica a las 3 pestañas).
- **2'–8'.** Igual que los pasos 2 a 8, pero **sin** los botones "Registrar ingreso" ni "Reducir cantidad": el Técnico MSP solo consulta. Al cambiar de comunidad, el filtro vuelve a "Todas", la búsqueda se limpia y la tabla se recarga.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **4a. La comunidad no tiene herramientas registradas:**
  - **Comportamiento:** En lugar de la tabla se muestra *"Aún no hay herramientas ni implementos registrados en esta bodega."* El Responsable ve además el botón "Registrar ingreso"; el Técnico MSP solo el mensaje.
* **6a. La búsqueda o el filtro no tienen resultados:**
  - **Comportamiento:** La tabla muestra *"No se encontraron registros con esos filtros."* y el botón **"`Limpiar filtros`"**. Ejemplo: categoría Implementos + `pala`.
* **4b. El Responsable intenta consultar la bodega de otra comunidad (HTTP 403 Forbidden):**
  - **Condición:** Se pide el inventario de una comunidad distinta a la del token.
  - **Comportamiento:** El Sistema rechaza la petición con el mensaje actual de bodega: *"No tiene permisos para consultar el inventario de otra comunidad"*.
* **4c. El usuario no tiene comunidad asociada o la comunidad no existe (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje actual: *"No existe una comunidad asociada al usuario"*.
* **4d. Falla la carga del inventario (error de red o del servidor):**
  - **Comportamiento:** La pestaña muestra *"No se pudo cargar el inventario de herramientas. Intenta de nuevo."* con el botón **"`Reintentar`"**; las otras pestañas siguen funcionando.
* **Regla de negocio:** La búsqueda y el filtro de categoría se hacen sobre la lista ya cargada de la comunidad (una bodega comunitaria tiene pocos registros), por eso no hay paginación. Los registros con cantidad 0 siempre aparecen: BO-CU06 solo reduce la cantidad hasta 0 y ningún registro se elimina.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `bodegaApi.ts`: agrega `obtenerHerramientasPorComunidad(comunidadId: number): Promise<HerramientaResponse[]>` → `apiGet` a `GET /bodega/comunidades/{comunidadId}/herramientas` (usa `HerramientaResponse` de `types.ts`, creado en BO-CU04).
  - `PestanasBodega.tsx` y `PestanasBodega.css`: pestañas accesibles (`role="tablist"` / `tab` / `tabpanel`, `aria-selected`, `aria-controls`, flechas izquierda/derecha, Inicio y Fin). Props: `pestanas: { id: 'material' | 'herramientas' | 'abonos'; etiqueta: string; contenido: ReactNode }[]`, `activa`, `onCambiar(id)`.
  - `filtrarInventario.ts`: función pura `filtrarInventario<T extends { nombre: string; categoria: string }>(items, categoria, texto)` que filtra por categoría (`'TODAS'` = sin filtro) y por nombre que **contiene** el texto, usando `normalizarTexto` (BO-CU04). La reutiliza BO-CU08.
  - `FiltrosInventario.tsx` y `FiltrosInventario.css`: componente **reutilizable** por BO-CU08 con el filtro de categoría (`role="radiogroup"`, opción activa con texto y no solo color), la barra **"Buscar por nombre"** (`aria-label` recibido por prop, máx. 100 caracteres, botón para limpiar), el contador *"Mostrando {n} de {total}"* con `aria-live="polite"` y el botón **"Limpiar filtros"**. Props: `opcionesCategoria`, `categoria`, `onCambiarCategoria`, `texto`, `onCambiarTexto`, `mostrando`, `total`, `onLimpiar`, `etiquetaBusqueda`.
  - `TablaHerramientas.tsx` y `TablaHerramientas.css`: usa el componente común `components/Tabla` con las columnas Nombre, Categoría ("Herramienta" / "Implemento"), Cantidad actual (con etiqueta *"Sin stock"* cuando es 0) y Última actualización (`dd/mm/aaaa`, con `Intl.DateTimeFormat('es-EC')`). En pantallas angostas la tabla se desplaza horizontalmente dentro de su contenedor, sin desbordar la página.
  - `InventarioHerramientas.tsx`: contenido de la pestaña. Props: `comunidadId`, `esResponsable`. Carga con `obtenerHerramientasPorComunidad`; maneja los estados de carga, vacío (*"Aún no hay herramientas ni implementos registrados en esta bodega."*), sin resultados (*"No se encontraron registros con esos filtros."* + **"Limpiar filtros"**) y error (*"No se pudo cargar el inventario de herramientas. Intenta de nuevo."* + **"Reintentar"**). Si `esResponsable`, muestra el botón **"Registrar ingreso"** que navega a `/bodega/ingreso-herramienta`. Cuando cambia `comunidadId`, vuelve el filtro a "Todas", limpia la búsqueda y recarga.
  - `bodegaMockHandlers.ts`: agrega el handler MSW de `GET /bodega/comunidades/:comunidadId/herramientas` (con registros de ambas categorías, uno en 0) y una variante con error 500 para las pruebas.
- [x] **Página (`frontend/src/pages/InventarioBodegaPage.tsx`, ya existe):**
  - Mantiene la detección de rol, el selector **"Seleccionar Comunidad"** del Técnico MSP, el título y la notificación de baja de material.
  - Envuelve el contenido en `PestanasBodega` con 3 pestañas: **"Material vegetal"** (la `TablaInventarioBodega` y el `ModalBajaMaterial` actuales, **sin cambios**), **"Herramientas e implementos"** (`InventarioHerramientas`) y **"Abonos y compost"** (su contenido lo pone BO-CU08; hasta entonces muestra *"Próximamente."*).
  - Lee y escribe la pestaña activa en el parámetro `?pestana=` con `useSearchParams` de `react-router` (`material` por defecto), para que el enlace **"Ver inventario"** de BO-CU04 lleve directo a `/bodega/inventario?pestana=herramientas`.
  - No se agregan rutas nuevas ni entradas al menú: "Bodega" sigue llevando a `/bodega/inventario`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Seguridad (`com.huertos.config.SecurityConfig.java`, ya existe):**
  - Agregar `"/api/bodega/comunidades/*/herramientas"` a la regla `.requestMatchers(HttpMethod.GET, "/api/bodega/comunidades/*/material-vegetal", ...).hasAnyRole(RESPONSABLE_COMUNIDAD, TECNICO_MSP)` (antes de la regla general `/api/bodega/**` restringida a `RESPONSABLE_COMUNIDAD`, para que el Técnico MSP no reciba `403`).
- [x] **Controller (`com.huertos.controller.BodegaController.java`, ya existe):**
  - `GET /api/bodega/comunidades/{comunidadId}/herramientas` → `@PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")`, con `@Operation` en español. Igual que `listarMaterialPorComunidad`: calcula `esTecnico` desde las autoridades, llama a `bodegaService.validarAccesoComunidad(comunidadId, authentication.getName(), esTecnico)` y retorna `200 OK` con `List<HerramientaResponse>`.
- [x] **DTOs (`com.huertos.dto`):**
  - Reutiliza `HerramientaResponse` (BO-CU04); no se crean DTOs nuevos.
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`, ya existen):**
  - `List<HerramientaResponse> listarHerramientasPorComunidad(Long comunidadId)` con `@Transactional(readOnly = true)`: devuelve todos los registros de la comunidad ordenados por nombre, **incluidos los que tienen cantidad 0**.
  - **Javadoc** en `BodegaService.java`: *"Lista el registro general de cada herramienta o implemento de la comunidad, ordenado por nombre e incluyendo los que están en 0 (los registros nunca se eliminan). El control de acceso por comunidad se hace antes con validarAccesoComunidad."*
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`):**
  - Reutiliza `toHerramientaResponse` (BO-CU04); agrega `List<HerramientaResponse> toHerramientaResponseList(List<BodegaHerramienta> herramientas)`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** no aplica. Este caso de uso solo consulta la tabla `bodega_herramientas` creada en BO-CU04 (#166).
- [x] **Entidad JPA:** reutiliza `com.huertos.model.BodegaHerramienta` y `CategoriaHerramienta` (BO-CU04), sin cambios.
- [x] **Repository (`com.huertos.repository.BodegaHerramientaRepository.java`, de BO-CU04):** agrega `List<BodegaHerramienta> findByComunidadIdOrderByNombreAsc(Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Inclusividad / Autodescriptividad):**
  - Pestañas accesibles (`role="tablist"` / `tab` / `tabpanel`, navegables con flechas del teclado); filtro de categoría como grupo de opciones accesible (`role="radiogroup"`) con la opción activa indicada con texto y no solo con color; contador "Mostrando n de total" anunciado con `aria-live`; barra de búsqueda con `<label>` visible u oculto (`aria-label="Buscar herramienta por nombre"`) y filtrado inmediato; estado "Sin stock" indicado con texto, no solo con color; mensajes claros para tabla vacía, búsqueda sin resultados y error de carga; tabla legible desde 360px (en móvil, tarjetas o desplazamiento horizontal controlado) hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")`, igual que la consulta de material vegetal; el Responsable solo ve su propia comunidad (validación de acceso existente en `BodegaService`); el Técnico MSP no ve los botones de registrar ingreso ni de reducir cantidad; la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Consulta `@Transactional(readOnly = true)`; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`); si falla la carga de una pestaña, las demás siguen funcionando y se ofrece "Reintentar".
- [x] **Mantenibilidad:**
  - La pestaña de material vegetal reutiliza `TablaInventarioBodega` sin cambios; la tabla de herramientas como componente propio en `features/bodega/` usando el componente común `Tabla`; la misma lógica de búsqueda (contiene, sin mayúsculas ni tildes) que el buscador de BO-CU04, escrita una sola vez; el filtro por categoría reutiliza el enum `CategoriaHerramienta` de BO-CU04; Javadoc en el método de service nuevo; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Pestañas:** "Bodega" abre `/bodega/inventario` con 3 pestañas y "Material vegetal" seleccionada; la tabla de material vegetal y su baja funcionan igual que en V1.
- [ ] **CA-02 Pestaña en la dirección:** `/bodega/inventario?pestana=herramientas` abre directo la pestaña de herramientas; al cambiar de pestaña, la dirección se actualiza.
- [ ] **CA-03 Tabla:** la pestaña muestra los registros de la comunidad ordenados por nombre, con Nombre, Categoría, Cantidad actual y Última actualización (`dd/mm/aaaa`); los registros en 0 aparecen con la etiqueta "Sin stock".
- [ ] **CA-04 Búsqueda:** escribir `pala` deja solo "Pala", sin distinguir mayúsculas ni tildes, mientras se escribe.
- [ ] **CA-05 Filtro combinado:** "Herramientas" + `pa` muestra "Pala" y no muestra implementos; el contador indica "Mostrando n de total"; **"Limpiar filtros"** vuelve a "Todas" y muestra todo.
- [ ] **CA-06 Estados:** sin registros muestra el mensaje de tabla vacía; sin resultados muestra el mensaje con **"Limpiar filtros"**; con la API caída muestra el error con **"Reintentar"** y las otras pestañas siguen funcionando.
- [ ] **CA-07 Responsable:** ve el botón **"Registrar ingreso"**, que lleva a `/bodega/ingreso-herramienta`.
- [ ] **CA-08 Técnico MSP:** elige la comunidad en el selector, ve sus herramientas **sin** botones; al cambiar de comunidad, el filtro y la búsqueda se reinician.
- [ ] **CA-09 Permisos:** un Responsable que pide `GET /api/bodega/comunidades/{otraComunidad}/herramientas` recibe `403` con *"No tiene permisos para consultar el inventario de otra comunidad"*; sin token responde `403`.
- [ ] **CA-10 Accesibilidad y responsive:** las pestañas se usan con flechas del teclado; filtro, búsqueda y tabla se ven bien desde 360px hasta escritorio.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito): `listarHerramientasPorComunidad` devuelve los registros ordenados e incluye los que están en 0 (CA-03).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `200` para el Responsable de su comunidad y para el Técnico MSP; `403` para el Responsable con otra comunidad; `403` sin token (CA-08, CA-09).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts`):**
  - `filtrarInventario.test.ts`: filtra por categoría, por texto sin mayúsculas ni tildes y por ambos a la vez (CA-04, CA-05).
  - `PestanasBodega.test.tsx`: cambia de pestaña con clic y con flechas; marca `aria-selected` (CA-01, CA-10).
  - `FiltrosInventario.test.tsx`: opciones de categoría, contador y "Limpiar filtros" (CA-05).
  - `InventarioHerramientas.test.tsx`: tabla con "Sin stock", estados vacío, sin resultados y error con "Reintentar"; botón "Registrar ingreso" solo con `esResponsable`; reinicio al cambiar `comunidadId` (CA-03, CA-06, CA-07, CA-08).
  - `InventarioBodegaPage.test.tsx` (nuevo): muestra las 3 pestañas, la de material vegetal sigue funcionando y abre la pestaña indicada por `?pestana=` (CA-01, CA-02).

