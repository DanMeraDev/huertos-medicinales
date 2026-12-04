---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "BO-CU08: Consultar inventario de abonos orgánicos y compost (Responsable y Técnico MSP)"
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

* **Código:** `BO-CU08`
* **Iteración:** `Iteración C1` (Ola 2)
* **Actor Principal:** `Responsable de Comunidad (consulta la bodega de su comunidad)` y `Técnico MSP (consulta la bodega de cualquier comunidad, solo lectura)`
* **Descripción:** `Permite consultar el inventario de abonos orgánicos y compost de la bodega comunitaria en la pestaña "Abonos y compost" de la vista de Bodega (/bodega/inventario). Muestra una tabla con el registro general de cada abono (nombre, descripción, categoría y cantidad actual con su unidad), un filtro por categoría (Todos, Abonos orgánicos o Compost) y una barra de búsqueda por nombre. Funciona igual que la pestaña de herramientas (BO-CU05).`
* **Dependencias:** `Usa la vista de 3 pestañas creada en BO-CU05 (#167), con el mismo filtro y la misma búsqueda. Muestra los registros creados en BO-CU07 (#169). BO-CU07 y BO-CU10 (#171) aportan los botones "Registrar ingreso" y "Reducir cantidad" de esta pestaña.`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD (con comunidad asociada) o TECNICO_MSP.`
2. `Existe la vista /bodega/inventario con las 3 pestañas y, para el Técnico MSP, el selector "Seleccionar Comunidad" (BO-CU05).`
3. `Existe la tabla bodega_abonos creada en BO-CU07 (#169).`

### Postcondiciones
1. `No se modifica ningún dato: es un caso de uso de solo consulta.`
2. `El usuario ve el registro general de cada abono o compost de la comunidad con su cantidad actual y su unidad, incluidos los que están en 0.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Responsable de Comunidad** accede a **"`Bodega`"** en el menú (`/bodega/inventario`) y pulsa la pestaña **"`Abonos y compost`"**.
2. El **Sistema** obtiene la comunidad del usuario autenticado desde el token y muestra:
   - Los botones **"`Registrar ingreso`"** (lleva a BO-CU07, `/bodega/ingreso-abono`) y **"`Reducir cantidad`"** (lleva a BO-CU10).
   - El filtro **"`Categoría`"** con 3 opciones: **"`Todos`"** (seleccionada por defecto), **"`Abonos orgánicos`"** y **"`Compost`"** (`categoria`: `ABONO_ORGANICO` o `COMPOST`).
   - La barra de búsqueda **"`Buscar por nombre`"** (texto, opcional, máx. 100 caracteres), con el ícono de lupa y un botón para limpiarla.
   - El contador *"Mostrando {n} de {total}"* sobre la tabla.
   - La tabla con todos los registros de la comunidad, ordenados alfabéticamente por nombre, con las columnas:
     - `Nombre` (`nombre`), con la `descripcion` debajo en texto más pequeño cuando existe (si es larga, se corta con "…" y se ve completa al pasar el cursor o al tocarla).
     - `Categoría` (`categoria`: "Abono orgánico" o "Compost")
     - `Cantidad actual` (`cantidad` + `unidad`, por ejemplo `35.5 kg` o `20 L`; si es 0, se muestra la etiqueta *"Sin stock"* con texto y no solo con color)
     - `Última actualización` (`actualizadoEn`: fecha en formato `dd/mm/aaaa`)
3. El **Responsable de Comunidad** escribe en la barra de búsqueda, por ejemplo `humus`.
4. El **Sistema** filtra la tabla mientras escribe y deja solo los registros cuyo nombre **contiene** lo escrito, sin distinguir mayúsculas ni tildes. Ejemplo: `humus` → solo "Humus de lombriz".
5. El **Responsable de Comunidad** elige **"`Compost`"** en el filtro. El **Sistema** combina el filtro con el texto de búsqueda si lo hay (por ejemplo, Compost + `hum` no muestra "Humus de lombriz" si está registrado como abono orgánico).
6. El **Responsable de Comunidad** pulsa **"`Limpiar filtros`"** y el **Sistema** vuelve a "Todos", borra el texto de búsqueda y muestra todos los registros.

**Flujo del Técnico MSP (solo lectura)**
- **1'.** El **Técnico MSP** accede a **"`Bodega`"**, elige la comunidad en el selector **"`Seleccionar Comunidad`"** (BO-CU05) y pulsa la pestaña **"`Abonos y compost`"**.
- **2'–6'.** Igual que los pasos 2 a 6, pero **sin** los botones "Registrar ingreso" ni "Reducir cantidad": el Técnico MSP solo consulta. Al cambiar de comunidad, el filtro vuelve a "Todos", la búsqueda se limpia y la tabla se recarga.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **2a. La comunidad no tiene abonos registrados:**
  - **Comportamiento:** En lugar de la tabla se muestra *"Aún no hay abonos ni compost registrados en esta bodega."* El Responsable ve además el botón "Registrar ingreso"; el Técnico MSP solo el mensaje.
* **4a. La búsqueda o el filtro no tienen resultados:**
  - **Comportamiento:** La tabla muestra *"No se encontraron registros con esos filtros."* y el botón **"`Limpiar filtros`"**.
* **2b. El Responsable intenta consultar la bodega de otra comunidad (HTTP 403 Forbidden):**
  - **Condición:** Se pide el inventario de una comunidad distinta a la del token.
  - **Comportamiento:** El Sistema rechaza la petición con el mensaje actual de bodega: *"No tiene permisos para consultar el inventario de otra comunidad"*.
* **2c. El usuario no tiene comunidad asociada o la comunidad no existe (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje actual: *"No existe una comunidad asociada al usuario"*.
* **2d. Falla la carga del inventario (error de red o del servidor):**
  - **Comportamiento:** La pestaña muestra *"No se pudo cargar el inventario de abonos. Intenta de nuevo."* con el botón **"`Reintentar`"**; las otras pestañas siguen funcionando.
* **Regla de negocio:** La búsqueda y el filtro se hacen sobre la lista ya cargada de la comunidad (una bodega comunitaria tiene pocos registros), por eso no hay paginación. Cada cantidad se muestra siempre con su propia unidad (no se suman ni se comparan kg con L). Los registros con cantidad 0 siempre aparecen: BO-CU10 solo reduce la cantidad hasta 0 y ningún registro se elimina.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Bodega (`frontend/src/features/bodega/`):**
  - `bodegaApi.ts`: agrega `obtenerAbonosPorComunidad(comunidadId: number): Promise<AbonoResponse[]>` → `apiGet` a `GET /bodega/comunidades/{comunidadId}/abonos` (usa `AbonoResponse` de `types.ts`, creado en BO-CU07).
  - `TablaAbonos.tsx` y `TablaAbonos.css`: usa el componente común `components/Tabla` con las columnas:
    - **Nombre**, con la descripción debajo en texto más pequeño. Si la descripción es larga, se corta con "…" y un botón con `aria-expanded` la muestra completa al tocarla o hacer clic (funciona en móvil, donde no hay cursor). Se muestra como texto plano.
    - **Categoría** ("Abono orgánico" / "Compost").
    - **Cantidad actual**, con `formatearCantidadAbono` de BO-CU07 ("35.5 kg", "20 L") y la etiqueta *"Sin stock"* cuando es 0.
    - **Última actualización** (`dd/mm/aaaa`, con `Intl.DateTimeFormat('es-EC')`).
    - En pantallas angostas la tabla se desplaza horizontalmente dentro de su contenedor, sin desbordar la página.
  - `InventarioAbonos.tsx`: contenido de la pestaña, con la misma estructura que `InventarioHerramientas` (BO-CU05). Props: `comunidadId`, `esResponsable`. Reutiliza `FiltrosInventario` (opciones "Todos", "Abonos orgánicos" y "Compost"; `etiquetaBusqueda="Buscar abono por nombre"`) y `filtrarInventario` de BO-CU05, sin duplicarlos. Maneja los estados de carga, vacío (*"Aún no hay abonos ni compost registrados en esta bodega."*), sin resultados (*"No se encontraron registros con esos filtros."* + **"Limpiar filtros"**) y error (*"No se pudo cargar el inventario de abonos. Intenta de nuevo."* + **"Reintentar"**). Si `esResponsable`, muestra el botón **"Registrar ingreso"** que navega a `/bodega/ingreso-abono` (BO-CU10 agrega "Reducir cantidad" a su lado). Al cambiar `comunidadId`, vuelve a "Todos", limpia la búsqueda y recarga.
  - `bodegaMockHandlers.ts`: agrega el handler MSW de `GET /bodega/comunidades/:comunidadId/abonos` (con abonos en kg y en L, uno con descripción larga y uno en 0) y una variante con error 500.
- [x] **Página (`frontend/src/pages/InventarioBodegaPage.tsx`):**
  - En la pestaña **"Abonos y compost"** (creada en BO-CU05 con *"Próximamente."*) se reemplaza ese texto por `<InventarioAbonos comunidadId={…} esResponsable={…} />`, con los mismos valores que recibe `InventarioHerramientas`. `?pestana=abonos` abre esta pestaña directamente.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Seguridad (`com.huertos.config.SecurityConfig.java`, ya existe):**
  - Agregar `"/api/bodega/comunidades/*/abonos"` a la regla `.requestMatchers(HttpMethod.GET, "/api/bodega/comunidades/*/material-vegetal", ...).hasAnyRole(RESPONSABLE_COMUNIDAD, TECNICO_MSP)` (antes de la regla general `/api/bodega/**` restringida a `RESPONSABLE_COMUNIDAD`, para que el Técnico MSP no reciba `403`).
- [x] **Controller (`com.huertos.controller.BodegaController.java`):**
  - `GET /api/bodega/comunidades/{comunidadId}/abonos` → `@PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")`, con `@Operation` en español. Igual que el de herramientas: calcula `esTecnico`, llama a `bodegaService.validarAccesoComunidad(comunidadId, authentication.getName(), esTecnico)` y retorna `200 OK` con `List<AbonoResponse>`.
- [x] **DTOs (`com.huertos.dto`):**
  - Reutiliza `AbonoResponse` (BO-CU07); no se crean DTOs nuevos.
- [x] **Service (`com.huertos.service.BodegaService.java` y `com.huertos.service.impl.BodegaServiceImpl.java`):**
  - `List<AbonoResponse> listarAbonosPorComunidad(Long comunidadId)` con `@Transactional(readOnly = true)`: devuelve todos los registros de la comunidad ordenados por nombre, **incluidos los que tienen cantidad 0**.
  - **Javadoc** en `BodegaService.java`: *"Lista el registro general de cada abono o compost de la comunidad con su unidad, ordenado por nombre e incluyendo los que están en 0 (los registros nunca se eliminan). El control de acceso por comunidad se hace antes con validarAccesoComunidad."*
- [x] **Mapper (`com.huertos.mapper.BodegaMapper.java`):**
  - Reutiliza `toAbonoResponse` (BO-CU07); agrega `List<AbonoResponse> toAbonoResponseList(List<BodegaAbono> abonos)`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** no aplica. Este caso de uso solo consulta la tabla `bodega_abonos` creada en BO-CU07 (#169).
- [x] **Entidad JPA:** reutiliza `com.huertos.model.BodegaAbono`, `CategoriaAbono` y `UnidadAbono` (BO-CU07), sin cambios.
- [x] **Repository (`com.huertos.repository.BodegaAbonoRepository.java`, de BO-CU07):** agrega `List<BodegaAbono> findByComunidadIdOrderByNombreAsc(Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Inclusividad / Autodescriptividad):**
  - Mismo diseño que la pestaña de herramientas (BO-CU05): filtro de categoría accesible (`role="radiogroup"`), búsqueda inmediata con `aria-label="Buscar abono por nombre"`, contador anunciado con `aria-live`; cantidad siempre acompañada de su unidad; descripción visible bajo el nombre y completa al tocarla (también en móvil, donde no hay cursor); estado "Sin stock" indicado con texto, no solo con color; mensajes claros para tabla vacía, sin resultados y error de carga; legible desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - `@PreAuthorize("hasAnyRole('RESPONSABLE_COMUNIDAD', 'TECNICO_MSP')")`, igual que las demás consultas de bodega; el Responsable solo ve su propia comunidad (validación de acceso existente en `BodegaService`); el Técnico MSP no ve los botones de registrar ingreso ni de reducir cantidad; la descripción se muestra como texto plano (anti-XSS); la API devuelve `record` Response y nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Consulta `@Transactional(readOnly = true)`; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`); si falla la carga de esta pestaña, las demás siguen funcionando y se ofrece "Reintentar"; cantidades decimales mostradas sin perder precisión (`BigDecimal`).
- [x] **Mantenibilidad:**
  - Reutiliza el filtro, la búsqueda, el contador y los estados vacíos de la pestaña de herramientas (BO-CU05) en lugar de duplicarlos; la tabla de abonos como componente propio en `features/bodega/` usando el componente común `Tabla`; enums `CategoriaAbono` y `UnidadAbono` de BO-CU07; Javadoc en el método de service nuevo; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Pestaña:** en `/bodega/inventario` la pestaña "Abonos y compost" ya no dice "Próximamente" y muestra el inventario; `?pestana=abonos` la abre directamente.
- [ ] **CA-02 Tabla:** muestra los abonos de la comunidad ordenados por nombre, con la descripción bajo el nombre, la categoría, la cantidad **con su unidad** ("35.5 kg", "20 L") y la última actualización (`dd/mm/aaaa`); los registros en 0 aparecen con "Sin stock".
- [ ] **CA-03 Descripción:** una descripción larga aparece cortada con "…" y se ve completa al tocarla, también en el celular; una descripción con `<script>` se muestra como texto.
- [ ] **CA-04 Búsqueda y filtro:** `humus` deja solo "Humus de lombriz", sin distinguir mayúsculas ni tildes; "Compost" + `hum` no muestra los abonos orgánicos; el contador indica "Mostrando n de total"; **"Limpiar filtros"** vuelve a "Todos".
- [ ] **CA-05 Estados:** sin registros muestra el mensaje de tabla vacía; sin resultados, el mensaje con **"Limpiar filtros"**; con la API caída, el error con **"Reintentar"**, y las demás pestañas siguen funcionando.
- [ ] **CA-06 Responsable:** ve el botón **"Registrar ingreso"**, que lleva a `/bodega/ingreso-abono`.
- [ ] **CA-07 Técnico MSP:** elige la comunidad y ve sus abonos **sin** botones; al cambiar de comunidad, el filtro y la búsqueda se reinician.
- [ ] **CA-08 Permisos:** un Responsable que pide `GET /api/bodega/comunidades/{otraComunidad}/abonos` recibe `403` con *"No tiene permisos para consultar el inventario de otra comunidad"*; sin token, `403`.
- [ ] **CA-09 Responsive:** la tabla se ve bien desde 360px hasta escritorio, sin desbordar la página.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`BodegaServiceImplTest`** (JUnit 5 + Mockito): `listarAbonosPorComunidad` devuelve los registros ordenados, con su unidad, e incluye los que están en 0 (CA-02).
- [ ] **`BodegaControllerTest`** (`@WebMvcTest(BodegaController.class)` + `@Import(SecurityConfig.class)`): `200` para el Responsable de su comunidad y para el Técnico MSP; `403` para el Responsable con otra comunidad; `403` sin token (CA-07, CA-08).
- [ ] **Frontend (Vitest + Testing Library + MSW, handlers en `features/bodega/bodegaMockHandlers.ts`):**
  - `TablaAbonos.test.tsx`: cantidad con unidad, "Sin stock", descripción cortada que se expande al tocarla y texto con HTML que no se interpreta (CA-02, CA-03).
  - `InventarioAbonos.test.tsx`: filtro y búsqueda combinados, estados vacío, sin resultados y error con "Reintentar", botón "Registrar ingreso" solo con `esResponsable` y reinicio al cambiar `comunidadId` (CA-04 a CA-07).
  - `InventarioBodegaPage.test.tsx` (de BO-CU05): la pestaña de abonos muestra el inventario y `?pestana=abonos` la abre (CA-01).

