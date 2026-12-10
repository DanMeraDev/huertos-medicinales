---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "GM-CU07: Ranking normalizado por voluntarios activos y filtros por tipo y diseño de huerto"
labels: ["caso-de-uso", "back", "front", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `GM-CU07`
* **Iteración:** `Iteración C2`
* **Actor Principal:** `Visitante / Voluntario (Modo Libre, sin cuenta)`. También lo usan, con la misma vista pública, el `Responsable de Comunidad` y el `Técnico MSP` con sesión iniciada.
* **Descripción:** `Evoluciona la consulta pública del ranking de comunidades (GM-CU04 de V1) para que las comunidades pequeñas y grandes compitan en igualdad: ordena las comunidades activas por puntaje normalizado por voluntario activo (puntosComunidad / max(1, miembrosActivos)) e incorpora filtros por tipo de huerto (TipoHuerto) y diseño principal (DisenoPrincipal), que actualizan a la vez el podio y la tabla de posiciones. El ranking de voluntarios (/ranking/voluntarios, GM-CU05) no cambia.`
* **Dependencias:** `Extiende GM-CU04 (RankingPublicoController, RankingServiceImpl, RankingMapper, RankingComunidadesPage.tsx). Reutiliza las tablas comunidades, huertos y comunidad_miembros (V2, V4) y el método existente ComunidadMiembroRepository.countMiembrosActivos(Long comunidadId). No requiere migraciones nuevas.`

### Precondiciones
1. `Acceso público a /ranking/comunidades sin iniciar sesión (rutas /api/publico/** con permitAll() en SecurityConfig.java).`
2. `Existen comunidades activas (activa = true), normalmente con su huerto asociado, y voluntarios activos registrados en comunidad_miembros.`

### Postcondiciones
1. `Operación de solo lectura (@Transactional(readOnly = true)): no modifica la base de datos.`
2. `El podio (top 3) y la tabla muestran las comunidades filtradas por tipo y diseño de huerto, ordenadas por puntajeNormalizado descendente, con posición correlativa (1, 2, 3…).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Visitante** entra a la ruta pública **"`/ranking/comunidades`"** desde la navegación principal (`Layout.tsx`).
2. El **Sistema** envía `GET /api/publico/ranking/comunidades` (sin filtros) y, mientras carga, muestra *"Cargando ranking…"*. Al recibir la respuesta, despliega:
   - **Cabecera** con el subtítulo y una **nota visible de la fórmula**: *"El puntaje se calcula dividiendo los puntos acumulados de la comunidad entre sus voluntarios activos (mínimo 1) para comparar de forma justa a huertos pequeños y grandes."*
   - **Filtros del ranking (`FiltrosRanking.tsx`)**, en `RankingComunidadesPage.tsx`, **encima del podio y la tabla**, porque afectan a los dos:
     - `Tipo de huerto` (`tipoHuerto`): "Todos" (sin parámetro), "Básico" (`BASICO`), "Integral" (`INTEGRAL`).
     - `Diseño principal` (`disenoPrincipal`): "Todos" (sin parámetro), "En tierra" (`EN_TIERRA`), "Vertical" (`VERTICAL`), "Colgante" (`COLGANTE`), "En piso" (`EN_PISO`).
     - Botón **"`Limpiar filtros`"**, visible cuando hay algún filtro activo. Restablece solo estos dos filtros a "Todos".
     - Texto anunciado con `aria-live="polite"`: *"Mostrando {n} comunidades"*.
   - **Podio de comunidades líderes (`PodioComunidades.tsx`)**: los 3 primeros puestos de la lista normalizada y filtrada. Destaca el `puntajeNormalizado` con 2 decimales y la unidad "pts/vol" (texto accesible: *"puntos por voluntario"*, por ejemplo *"12.50 puntos por voluntario"*), y debajo los puntos totales y los voluntarios activos. Si hay menos de 3 comunidades, muestra solo las que hay.
   - **Tabla de posiciones (`TablaRankingComunidades.tsx`)**:
     - Conserva el buscador por nombre y el filtro por provincia de `GM-CU04`.
     - Columnas: Posición, Nombre de la comunidad, Provincia / Parroquia, Tipo de organización, Voluntarios activos (`miembrosActivos`), Puntos acumulados (`puntosComunidad`) y **Puntaje normalizado** (`puntajeNormalizado`, 2 decimales).
3. El **Visitante** elige uno o ambos filtros (por ejemplo, `Tipo de huerto = Integral` y `Diseño principal = Vertical`).
4. El **Sistema** envía `GET /api/publico/ranking/comunidades?tipoHuerto=INTEGRAL&disenoPrincipal=VERTICAL` y muestra *"Cargando ranking…"* mientras espera.
5. El **Sistema** (backend):
   - Recupera las comunidades activas (`activa = true`) con su huerto y aplica los filtros opcionales `tipoHuerto` y `disenoPrincipal` sobre ese huerto.
   - Para cada comunidad obtiene `miembrosActivos = comunidadMiembroRepository.countMiembrosActivos(comunidad.getId())`, es decir, las filas de `comunidad_miembros` con `activo_en_comunidad = true`.
   - Calcula `puntajeNormalizado = BigDecimal.valueOf(puntosComunidad).divide(BigDecimal.valueOf(Math.max(1, miembrosActivos)), 2, RoundingMode.HALF_UP)`.
   - Ordena con el **valor ya redondeado a 2 decimales**, el mismo que ve el usuario:
     1. `puntajeNormalizado` descendente;
     2. si empatan, `puntosComunidad` descendente;
     3. si siguen empatadas, `creadoEn` ascendente (la más antigua primero, como en `GM-CU04`);
     4. como último criterio, `comunidad.id` ascendente.
   - Asigna la `posicion` correlativa (`1, 2, 3…`) y responde `200 OK` con `List<RankingComunidadResponse>`.
6. El **Sistema** (frontend) actualiza a la vez el podio (top 3 del resultado filtrado) y la tabla, y anuncia *"Mostrando {n} comunidades"*. Si llegan respuestas de peticiones anteriores, se descartan: solo se muestra la de la última selección de filtros.
7. **Filtros locales de la tabla:** el buscador por nombre y el filtro por provincia trabajan sobre la lista ya recibida:
   - **no** hacen peticiones nuevas;
   - **no** cambian el podio;
   - **no** renumeran las posiciones: una comunidad que va 5.ª sigue mostrándose como 5.ª aunque sea la única fila visible.

*(Nota de alcance: el ranking de voluntarios `/ranking/voluntarios` y el endpoint `GET /api/publico/ranking/miembros` de `GM-CU05` no se modifican.)*

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **2a. No hay comunidades activas (lista vacía sin filtros):**
  - **Condición:** `GET /api/publico/ranking/comunidades` sin filtros devuelve `[]`.
  - **Comportamiento:** Se ocultan el podio y la tabla y se muestra el mensaje exacto *"Aún no hay comunidades en el ranking."*. No se muestra "Limpiar filtros".
* **2b. Hay comunidades, pero todas tienen 0 puntos (se conserva de `GM-CU04`):**
  - **Condición:** Todas las comunidades del resultado tienen `puntosComunidad == 0`.
  - **Comportamiento:** Se muestran con `0` puntos y `0.00` de puntaje normalizado, junto al mensaje existente *"¡Sé parte de la primera comunidad en sumar puntos ancestrales!"*.
* **5a. Comunidad con 0 voluntarios activos:**
  - **Condición:** `countMiembrosActivos(comunidadId) == 0`.
  - **Comportamiento:** El denominador usa `Math.max(1, miembrosActivos) = 1` para evitar la división por cero. Se informa `miembrosActivos = 0` y `puntajeNormalizado = puntosComunidad / 1`, con 2 decimales.
* **5b. Empate en puntaje normalizado:**
  - **Condición:** Dos comunidades tienen el mismo `puntajeNormalizado` ya redondeado (por ejemplo, 40 pts / 4 vol = `10.00` y 20 pts / 2 vol = `10.00`).
  - **Comportamiento:** Va primero la que tiene más `puntosComunidad` (40 antes que 20). Si también empatan en puntos, va primero la más antigua (`creadoEn ASC`). Si aún empatan, la de menor `id`.
* **5c. Comunidad activa sin huerto asociado:**
  - **Comportamiento:** Sin filtros, aparece en el ranking con `tipoHuerto = null` y `disenoPrincipal = null`. Con cualquier filtro de tipo o diseño, queda fuera del resultado.
* **4a. Ningún resultado con los filtros elegidos (HTTP 200 OK, lista vacía):**
  - **Condición:** Hay comunidades activas, pero ninguna cumple los filtros de tipo o diseño.
  - **Comportamiento:** Se ocultan el podio y la tabla y se muestra el mensaje exacto *"No hay comunidades con esos filtros."* junto al botón **"`Limpiar filtros`"**, que restablece los dos selectores a "Todos" y vuelve a cargar el ranking completo.
* **4b. Valor de filtro no válido (HTTP 400 Bad Request):**
  - **Condición:** Alguien llama a `?tipoHuerto=INEXISTENTE` o `?disenoPrincipal=OTRO`.
  - **Comportamiento:** Lo cubre el manejador existente de `MethodArgumentTypeMismatchException` en `GlobalExceptionHandler`: `ProblemDetail` con HTTP `400` y el mensaje *"El valor de tipoHuerto no es válido"* o *"El valor de disenoPrincipal no es válido"*.
* **4c. Error al cargar el ranking (error de red o HTTP 5xx):**
  - **Comportamiento:** Se muestra `Notificacion` de error con el mensaje fijo *"No se pudo cargar el ranking. Intenta de nuevo."* (nunca el texto técnico que devuelva el backend) y el botón **"`Reintentar`"**, que repite la petición con los filtros actuales.
* **7a. El buscador o el filtro por provincia de la tabla no tienen coincidencias:**
  - **Comportamiento:** Se conserva el comportamiento actual de `TablaRankingComunidades` (`GM-CU04`) dentro de la tabla. El podio no cambia.
* **Regla de negocio:**
  - Solo participan las comunidades activas.
  - El orden y las posiciones salen del servidor y dependen solo de los filtros de tipo y diseño de huerto.
  - Los filtros locales de la tabla (nombre y provincia) solo ocultan filas.
  - El puntaje se calcula y se ordena con 2 decimales (`HALF_UP`), por lo que lo que ve el usuario coincide siempre con el orden aplicado.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Feature Ranking (`frontend/src/features/ranking/`):**
  - `types.ts`:
    - Agregar tipos `TipoHuerto = 'BASICO' | 'INTEGRAL'` y `DisenoPrincipal = 'EN_TIERRA' | 'VERTICAL' | 'COLGANTE' | 'EN_PISO'`, más mapas de etiquetas:
      - `ETIQUETAS_TIPO_HUERTO`: `{ BASICO: 'Básico', INTEGRAL: 'Integral' }`
      - `ETIQUETAS_DISENO_PRINCIPAL`: `{ EN_TIERRA: 'En tierra', VERTICAL: 'Vertical', COLGANTE: 'Colgante', EN_PISO: 'En piso' }`
    - Extender `RankingComunidad` con `miembrosActivos: number`, `puntajeNormalizado: number`, `tipoHuerto: TipoHuerto | null`, `disenoPrincipal: DisenoPrincipal | null`.
    - Agregar interfaz `FiltrosRankingComunidades`: `{ tipoHuerto?: TipoHuerto; disenoPrincipal?: DisenoPrincipal }`.
  - `rankingApi.ts`: actualizar `obtenerRankingComunidades(filtros?: FiltrosRankingComunidades): Promise<RankingComunidad[]>` construyendo query params solo cuando hay filtro distinto de `"TODOS"`.
  - `FiltrosRanking.tsx` + `.css`: componente con dos `Selector` accesibles con `<label>` (`Tipo de huerto` y `Diseño principal`, con opción `"Todos"`), texto de conteo anunciado con `aria-live="polite"` (*"Mostrando {n} comunidades"*) y botón `"Limpiar filtros"` visible cuando hay filtros activos.
  - `PodioComunidades.tsx`: muestra el top 3 del listado normalizado/filtrado destacando `puntajeNormalizado.toFixed(2)` (`pts/vol` con texto accesible *"puntos por voluntario"*) y debajo `puntosComunidad` pts · `miembrosActivos` voluntarios.
  - `TablaRankingComunidades.tsx`: agrega columnas `Voluntarios activos` y `Puntaje normalizado` (2 decimales), manteniendo buscador por nombre y filtro local por provincia sobre la lista ya recibida **sin hacer peticiones nuevas, sin alterar el podio y sin renumerar las posiciones devueltas por el servidor** (responsive con desplazamiento horizontal controlado desde 360px).
  - `rankingMockHandlers.ts`: actualizar mock con `miembrosActivos`, `puntajeNormalizado`, `tipoHuerto`, `disenoPrincipal` y soporte real a query params `tipoHuerto` y `disenoPrincipal` en `GET */api/publico/ranking/comunidades`.
- [x] **Página (`frontend/src/pages/RankingComunidadesPage.tsx`):**
  - Administra los filtros `tipoHuerto` / `disenoPrincipal` **descartando respuestas de peticiones anteriores** al cambiar rápido de filtro; muestra estado *"Cargando ranking…"* durante cada carga, la nota visible de la fórmula y `<FiltrosRanking />` encima de `<PodioComunidades />` y `<TablaRankingComunidades />`, además de los estados: lista vacía sin filtros (*"Aún no hay comunidades en el ranking."* sin `"Limpiar filtros"`), sin resultados con filtros (*"No hay comunidades con esos filtros."* + `"Limpiar filtros"`), todas en 0 puntos (`0.00` + mensaje existente) y error fijo (*"No se pudo cargar el ranking. Intenta de nuevo."* + `"Reintentar"`).

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.RankingPublicoController.java`):**
  - Actualizar `GET /api/publico/ranking/comunidades`:
    ```java
    @GetMapping("/comunidades")
    @Operation(summary = "Obtiene el ranking normalizado de comunidades filtrable por tipo y diseño de huerto")
    public List<RankingComunidadResponse> obtenerRankingComunidades(
            @RequestParam(required = false) TipoHuerto tipoHuerto,
            @RequestParam(required = false) DisenoPrincipal disenoPrincipal)
    ```
  - Sin tocar `GET /api/publico/ranking/miembros`.
- [x] **DTO (`com.huertos.dto.RankingComunidadResponse.java`):**
  - Extender `record`:
    ```java
    public record RankingComunidadResponse(
            Integer posicion,
            Long comunidadId,
            String nombreComunidad,
            TipoOrganizacion tipoOrganizacion,
            String provincia,
            String parroquia,
            Integer puntosComunidad,
            Integer miembrosActivos,
            BigDecimal puntajeNormalizado,
            TipoHuerto tipoHuerto,
            DisenoPrincipal disenoPrincipal) {}
    ```
- [x] **Service (`com.huertos.service.RankingService.java` y `com.huertos.service.impl.RankingServiceImpl.java`):**
  - Actualizar firma con Javadoc en `RankingService`: `List<RankingComunidadResponse> obtenerRankingComunidades(TipoHuerto tipoHuerto, DisenoPrincipal disenoPrincipal);`.
  - Inyectar `HuertoRepository` y `ComunidadMiembroRepository` en `RankingServiceImpl`.
  - Aplicar `@Transactional(readOnly = true)`, obtener el `Huerto` asociado cuando exista (`tipoHuerto = null` y `disenoPrincipal = null` si la comunidad activa no tiene huerto, visible sin filtros y excluida al aplicar cualquier filtro), calcular `puntajeNormalizado` con `BigDecimal` (`scale = 2`, `RoundingMode.HALF_UP`) y `Math.max(1, miembrosActivos)`, ordenar con el valor redondeado y desempate (`puntajeNormalizado DESC`, `puntosComunidad DESC`, `creadoEn ASC`, `id ASC`) y asignar `posicion`.
- [x] **Mapper (`com.huertos.mapper.RankingMapper.java`):**
  - Actualizar `toResponse(Comunidad comunidad, Huerto huerto, Integer posicion, Integer miembrosActivos, BigDecimal puntajeNormalizado)`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** No aplica. Reutiliza tablas `comunidades` (`V2`), `comunidad_miembros` (`V2`) y `huertos` (`V4`).
- [x] **Entidades y Enums existentes:** `Comunidad.java`, `Huerto.java`, `TipoHuerto.java` (`BASICO`, `INTEGRAL`), `DisenoPrincipal.java` (`EN_TIERRA`, `VERTICAL`, `COLGANTE`, `EN_PISO`).
- [x] **Repositories existentes:** `ComunidadRepository`, `HuertoRepository` (`findByComunidadId` o consulta consolidada de huertos), `ComunidadMiembroRepository.countMiembrosActivos(Long comunidadId)`.

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Inclusividad / Autodescriptividad):**
  - Selectores con `<label>` en `FiltrosRanking` y nota visible de la fórmula de equidad.
  - Resultado de los filtros anunciado con `aria-live` (*"Mostrando {n} comunidades"*) y estado *"Cargando ranking…"* durante cada petición.
  - Botones "Limpiar filtros" y "Reintentar", y mensajes exactos de la Sec. 3 para la lista vacía, los filtros sin resultados y el error.
  - "pts/vol" con texto accesible *"puntos por voluntario"*.
  - Diseño mobile-first desde 360px: la tabla de 7 columnas se desplaza horizontalmente dentro de su contenedor, sin desbordar la página. Contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad):**
  - Endpoint público de solo lectura (`permitAll`), sin exponer `correoContacto`, `telefonoContacto`, cédulas ni datos privados de voluntarios; solo se expone el conteo de voluntarios activos.
  - Parámetros tipados como enums de Java y validados por Spring (`400` vía `GlobalExceptionHandler`).
  - La API devuelve `record` Response, nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional(readOnly = true)` y protección contra la división por cero (`max(1, miembrosActivos)`).
  - Orden determinista con el valor redondeado y desempate completo (`puntosComunidad`, `creadoEn`, `id`).
  - En el frontend se descartan las respuestas de peticiones anteriores al cambiar rápido de filtro.
  - Errores estandarizados en formato RFC 9457 `ProblemDetail` y mensaje fijo de error en pantalla.
- [x] **Mantenibilidad:**
  - Javadoc en `RankingService` con la fórmula normalizada, el redondeo y las reglas de desempate.
  - Podio y tabla consumen la misma lista ordenada, sin lógica de orden duplicada en el frontend.
  - Etiquetas de los enums definidas una sola vez en `features/ranking/types.ts`.
  - Sin código muerto ni comentarios obvios.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Orden normalizado equitativo:** Una comunidad con 40 pts y 2 voluntarios activos (`20.00`) aparece por encima de otra con 100 pts y 10 voluntarios activos (`10.00`), tanto en el podio (top 3) como en la tabla.
- [ ] **CA-02 Comunidad con 0 voluntarios activos:** No produce error 500 ni división por cero; calcula `puntosComunidad / 1.00` y muestra `0` voluntarios activos.
- [ ] **CA-03 Desempate determinista y orden redondeado:** El orden se aplica sobre `puntajeNormalizado` ya redondeado a 2 decimales (`HALF_UP`). Ante empate en `puntajeNormalizado`, ordena primero por mayor `puntosComunidad` total, luego por menor fecha de creación (`creadoEn ASC`) y finalmente por menor `id` (`id ASC`).
- [ ] **CA-04 Filtros por tipo y diseño de huerto:** Filtrar por `tipoHuerto` (`BASICO`, `INTEGRAL`) y/o `disenoPrincipal` (`EN_TIERRA`, `VERTICAL`, `COLGANTE`, `EN_PISO`) actualiza simultáneamente el podio y la tabla, recalculando posiciones desde `#1`.
- [ ] **CA-05 Estado vacío y error:** Con filtros sin coincidencias muestra *"No hay comunidades con esos filtros."* + **"Limpiar filtros"**; con fallo de API muestra el mensaje fijo *"No se pudo cargar el ranking. Intenta de nuevo."* + **"Reintentar"**.
- [ ] **CA-06 Parámetro inválido (HTTP 400):** Enviar `?tipoHuerto=OTRO` o `?disenoPrincipal=ESPIRAL` responde HTTP `400` con `ProblemDetail`.
- [ ] **CA-07 Ranking de voluntarios intacto:** `/ranking/voluntarios` y `GET /api/publico/ranking/miembros` siguen operando sin cambios.
- [ ] **CA-08 Privacidad:** La respuesta JSON de `/api/publico/ranking/comunidades` no contiene `correoContacto` ni `telefonoContacto`.
- [ ] **CA-09 Comunidad activa sin huerto:** Sin filtros aparece en el ranking con `tipoHuerto = null` y `disenoPrincipal = null`; al aplicar cualquier filtro de tipo o diseño queda fuera del resultado.
- [ ] **CA-10 Lista vacía sin filtros:** Si no hay comunidades activas (`[]` sin filtros), se ocultan podio y tabla y se muestra *"Aún no hay comunidades en el ranking."* sin botón **"Limpiar filtros"**.
- [ ] **CA-11 Filtros locales de tabla (dos niveles):** Buscar por nombre o filtrar por provincia en `TablaRankingComunidades` oculta filas localmente sin disparar peticiones al servidor, sin cambiar el podio y **sin renumerar** las posiciones del servidor.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/RankingServiceImplTest.java`):** Fórmula normalizada con orden por `puntajeNormalizado` redondeado a 2 decimales (`HALF_UP`), comunidad con 0 voluntarios activos (`max(1, 0)`), comunidad activa sin huerto (presente sin filtros y excluida con filtros), desempate completo (`puntosComunidad DESC`, `creadoEn ASC`, `id ASC`) y filtros por `tipoHuerto` y `disenoPrincipal` (individuales y combinados).
- [ ] **Prueba de Controlador (`backend/src/test/java/com/huertos/controller/RankingPublicoControllerTest.java`):** `@WebMvcTest` validando `200 OK` público sin filtros y con query params válidos, y `400 Bad Request` ante un valor de enum inexistente.
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `RankingComunidadesPage.test.tsx`: nota de fórmula visible, estado `"Cargando ranking…"`, descarte de respuestas anteriores al cambiar rápido de filtro, `aria-live` con *"Mostrando {n} comunidades"*, filtros `tipoHuerto` / `disenoPrincipal` actualizando podio y tabla, lista vacía sin filtros (*"Aún no hay comunidades en el ranking."* sin `"Limpiar filtros"`), estado vacío con filtros (`"Limpiar filtros"`) y estado de error con `"Reintentar"`.
  - `PodioComunidades.test.tsx` y `TablaRankingComunidades.test.tsx`: actualizadas para mostrar `puntajeNormalizado` (con texto accesible *"puntos por voluntario"*), `miembrosActivos`, y verificar que los filtros locales de nombre y provincia no cambian el podio ni renumeran las posiciones del servidor.
