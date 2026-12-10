---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "GM-CU07: Ranking normalizado por voluntarios activos y filtros por tipo y diseño de huerto"
labels: ["caso-de-uso", "back", "front", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `GM-CU07`
* **Iteración:** `Iteración C2`
* **Actor Principal:** `Visitante / Voluntario (Modo Libre - Sin Cuenta)`
* **Descripción:** Evoluciona la consulta pública del ranking de comunidades (`GM-CU04` de V1) para garantizar equidad entre comunidades pequeñas y grandes: ordena las comunidades activas por **puntaje normalizado por voluntario activo** (`puntosComunidad / max(1, miembrosActivos)`), e incorpora filtros por **tipo de huerto** (`TipoHuerto`) y **diseño principal** (`DisenoPrincipal`) que actualizan simultáneamente el podio y la tabla de posiciones. El ranking de voluntarios (`/ranking/voluntarios`, `GM-CU05`) no sufre cambios.
* **Dependencias:** Extiende `GM-CU04` (`RankingPublicoController`, `RankingServiceImpl`, `RankingMapper`, `RankingComunidadesPage.tsx`). Reutiliza las tablas `comunidades`, `huertos` y `comunidad_miembros` (`V2`, `V4`) y el método existente `ComunidadMiembroRepository.countMiembrosActivos(Long comunidadId)`. No requiere migraciones nuevas.

### Precondiciones
1. Acceso público al portal `/ranking/comunidades` sin iniciar sesión (`permitAll()` en `SecurityConfig.java`).
2. Existen comunidades activas (`activa = true`) con su registro de `Huerto` asociado y conteo de voluntarios activos en `comunidad_miembros`.

### Postcondiciones
1. Operación de solo lectura (`@Transactional(readOnly = true)`); no modifica la base de datos.
2. El podio (top 3) y la tabla muestran las comunidades filtradas ordenadas por `puntajeNormalizado` descendente con posición correlativa (`1, 2, 3...`).

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Visitante** accede a la ruta pública **`"/ranking/comunidades"`** desde la navegación principal (`Layout.tsx`).
2. El **Sistema** envía `GET /api/publico/ranking/comunidades` (sin filtros iniciales) y despliega:
   - La cabecera con el subtítulo y una **nota explicativa visible de la fórmula**: *"El puntaje se calcula dividiendo los puntos acumulados de la comunidad entre sus voluntarios activos (mínimo 1) para comparar de forma justa a huertos pequeños y grandes."*
   - El bloque de **filtros del ranking (`FiltrosRanking.tsx`)** ubicado en `RankingComunidadesPage.tsx` **encima del podio y la tabla** (porque afecta a ambos a la vez):
     - `Tipo de huerto` (`tipoHuerto`): `"Todos"` (sin parámetro), `"Básico"` (`BASICO`), `"Integral"` (`INTEGRAL`).
     - `Diseño principal` (`disenoPrincipal`): `"Todos"` (sin parámetro), `"En tierra"` (`EN_TIERRA`), `"Vertical"` (`VERTICAL`), `"Colgante"` (`COLGANTE`), `"En piso"` (`EN_PISO`).
   - El **Podio de Comunidades Líderes (`PodioComunidades.tsx`)** con los 3 primeros lugares de la lista normalizada y filtrada, destacando el `puntajeNormalizado` (ej. `12.50 pts/vol`) junto a sus puntos totales y voluntarios activos.
   - La **Tabla de Posiciones (`TablaRankingComunidades.tsx`)** conservando el buscador por nombre y filtro local por provincia de `GM-CU04`, con columnas: Posición, Nombre de la Comunidad, Provincia / Parroquia, Tipo de Organización, Voluntarios Activos (`miembrosActivos`), Puntos Acumulados (`puntosComunidad`) y **Puntaje Normalizado (`puntajeNormalizado`)**.
3. El **Visitante** selecciona uno o ambos filtros (por ejemplo `Tipo de huerto = Integral` y `Diseño principal = Vertical`).
4. El **Sistema** envía `GET /api/publico/ranking/comunidades?tipoHuerto=INTEGRAL&disenoPrincipal=VERTICAL`.
5. El **Sistema** (backend):
   - Recupera las comunidades activas (`activa = true`) con su `Huerto` asociado aplicando los filtros opcionales `tipoHuerto` y `disenoPrincipal`.
   - Para cada comunidad obtiene `miembrosActivos = comunidadMiembroRepository.countMiembrosActivos(comunidad.getId())` (conteo de filas con `activo_en_comunidad = true` en `comunidad_miembros`).
   - Calcula `puntajeNormalizado = BigDecimal.valueOf(puntosComunidad).divide(BigDecimal.valueOf(Math.max(1, miembrosActivos)), 2, RoundingMode.HALF_UP)`.
   - Ordena las comunidades por:
     1. `puntajeNormalizado` descendente;
     2. ante empate, `puntosComunidad` descendente;
     3. ante empate, `creadoEn` ascendente (antigüedad, igual que V1 `GM-CU04`);
     4. ante empate final, `comunidad.id` ascendente.
   - Asigna `posicion` correlativa (`1, 2, 3...`) y responde `200 OK` con `List<RankingComunidadResponse>`.
6. El **Sistema** (frontend) actualiza simultáneamente el podio (top 3 del resultado filtrado) y la tabla.

*(Nota explícita de alcance: el ranking de voluntarios `/ranking/voluntarios` y el endpoint `GET /api/publico/ranking/miembros` de `GM-CU05` no se modifican).*

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **3a. Comunidad con 0 voluntarios activos:**
  - **Condición:** `countMiembrosActivos(comunidadId) == 0`.
  - **Comportamiento:** El denominador usa `Math.max(1, miembrosActivos) = 1` para evitar división por cero; `miembrosActivos` se informa como `0` y `puntajeNormalizado = puntosComunidad / 1.00`.
* **3b. Empate en puntaje normalizado:**
  - **Condición:** Dos comunidades tienen el mismo `puntajeNormalizado` (ej. 40 pts / 4 vol = `10.00` vs. 20 pts / 2 vol = `10.00`).
  - **Comportamiento:** Queda primera la que tenga mayor `puntosComunidad` total (40 antes que 20); si también empatan en puntos totales, queda primera la más antigua (`creadoEn ASC`).
* **4a. Ninguna comunidad coincide con los filtros (HTTP 200 OK - Lista vacía):**
  - **Condición:** Los filtros seleccionados no devuelven comunidades.
  - **Comportamiento:** Se oculta el podio y se muestra el mensaje exacto: *"No hay comunidades con esos filtros."* junto al botón **`"Limpiar filtros"`** que restablece ambos selectores a `"Todos"` y recarga el ranking completo.
* **4b. Parámetro de filtro con valor no válido (HTTP 400 Bad Request):**
  - **Condición:** Alguien invoca `?tipoHuerto=INEXISTENTE` o `?disenoPrincipal=OTRO`.
  - **Comportamiento:** Lo cubre automáticamente el manejador existente `MethodArgumentTypeMismatchException` en `GlobalExceptionHandler` (RFC 9457 `ProblemDetail` con HTTP `400`: *"El valor de tipoHuerto no es válido"* / *"El valor de disenoPrincipal no es válido"*).
* **4c. Error al cargar el ranking desde el backend:**
  - **Condición:** Error de red o HTTP 5xx.
  - **Comportamiento:** Muestra `Notificacion` de error con el mensaje exacto: *"No se pudo cargar el ranking. Intenta de nuevo."* y botón **`"Reintentar"`** que vuelve a ejecutar la petición.
* **5a. Sin comunidades con puntaje (conservado de `GM-CU04`):**
  - **Condición:** Existen comunidades pero todas tienen `puntosComunidad == 0`.
  - **Comportamiento:** Se muestran con `0` y `0.00` junto al mensaje motivacional existente: *"¡Sé parte de la primera comunidad en sumar puntos ancestrales!"*.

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
  - `FiltrosRanking.tsx` + `.css`: componente con dos `Selector` accesibles (`Tipo de huerto` y `Diseño principal`, con opción `"Todos"`) y botón `"Limpiar filtros"` cuando hay filtros activos.
  - `PodioComunidades.tsx`: muestra el top 3 del listado normalizado/filtrado destacando `puntajeNormalizado.toFixed(2)` (`pts/vol`) y como subdato `puntosComunidad` pts · `miembrosActivos` voluntarios.
  - `TablaRankingComunidades.tsx`: agrega columnas `Voluntarios Activos` y `Puntaje Normalizado` (2 decimales), manteniendo búsqueda por nombre y filtro local por provincia.
  - `rankingMockHandlers.ts`: actualizar mock con `miembrosActivos`, `puntajeNormalizado`, `tipoHuerto`, `disenoPrincipal` y soporte real a query params `tipoHuerto` y `disenoPrincipal` en `GET */api/publico/ranking/comunidades`.
- [x] **Página (`frontend/src/pages/RankingComunidadesPage.tsx`):**
  - Administra el estado de filtros `tipoHuerto` / `disenoPrincipal`, renderiza la nota explicativa de la fórmula y `<FiltrosRanking />` encima de `<PodioComunidades />` y `<TablaRankingComunidades />`, gestiona estado vacío filtrado (*"No hay comunidades con esos filtros."* + `"Limpiar filtros"`) y estado de error (*"No se pudo cargar el ranking. Intenta de nuevo."* + `"Reintentar"`).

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
  - Aplicar `@Transactional(readOnly = true)`, filtrado por `tipoHuerto` y `disenoPrincipal` sobre el `Huerto` de cada comunidad activa, cálculo de `puntajeNormalizado` con `BigDecimal` (`scale = 2`, `RoundingMode.HALF_UP`), ordenamiento con desempate (`puntajeNormalizado DESC`, `puntosComunidad DESC`, `creadoEn ASC`, `id ASC`) y asignación de `posicion`.
- [x] **Mapper (`com.huertos.mapper.RankingMapper.java`):**
  - Actualizar `toResponse(Comunidad comunidad, Huerto huerto, Integer posicion, Integer miembrosActivos, BigDecimal puntajeNormalizado)`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** No aplica. Reutiliza tablas `comunidades` (`V2`), `comunidad_miembros` (`V2`) y `huertos` (`V4`).
- [x] **Entidades y Enums existentes:** `Comunidad.java`, `Huerto.java`, `TipoHuerto.java` (`BASICO`, `INTEGRAL`), `DisenoPrincipal.java` (`EN_TIERRA`, `VERTICAL`, `COLGANTE`, `EN_PISO`).
- [x] **Repositories existentes:** `ComunidadRepository`, `HuertoRepository` (o consulta `findByComunidadId` / `findAllByComunidadActivaTrue`), `ComunidadMiembroRepository.countMiembrosActivos(Long comunidadId)`.

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Inclusividad):**
  - Selectores con `<label>` en `FiltrosRanking`, nota clara de la fórmula de equidad, botones `"Limpiar filtros"` y `"Reintentar"`, diseño mobile-first sin desbordamiento desde 360px.
- [x] **Seguridad (Confidencialidad / Integridad):**
  - Endpoint público de solo lectura (`permitAll`), sin exponer `correoContacto`, `telefonoContacto`, cédulas ni datos privados de voluntarios; parámetros tipados como enums Java validados por Spring (`400` vía `GlobalExceptionHandler`).
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional(readOnly = true)`, protección contra división por cero (`max(1, miembrosActivos)`), errores estandarizados en formato RFC 9457 `ProblemDetail`.
- [x] **Mantenibilidad:**
  - Javadoc en `RankingService` detallando la fórmula normalizada y las reglas de desempate; cero código muerto ni lógica duplicada entre podio y tabla.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Orden normalizado equitativo:** Una comunidad con 40 pts y 2 voluntarios activos (`20.00`) aparece por encima de otra con 100 pts y 10 voluntarios activos (`10.00`), tanto en el podio (top 3) como en la tabla.
- [ ] **CA-02 Comunidad con 0 voluntarios activos:** No produce error 500 ni división por cero; calcula `puntosComunidad / 1.00` y muestra `0` voluntarios activos.
- [ ] **CA-03 Desempate determinista:** Dos comunidades con igual `puntajeNormalizado` se ordenan primero por mayor `puntosComunidad` total y luego por menor fecha de creación (`creadoEn ASC`).
- [ ] **CA-04 Filtros por tipo y diseño de huerto:** Filtrar por `tipoHuerto` (`BASICO`, `INTEGRAL`) y/o `disenoPrincipal` (`EN_TIERRA`, `VERTICAL`, `COLGANTE`, `EN_PISO`) actualiza simultáneamente el podio y la tabla, recalculando posiciones desde `#1`.
- [ ] **CA-05 Estado vacío y error:** Con filtros sin coincidencias muestra *"No hay comunidades con esos filtros."* + **"Limpiar filtros"**; con fallo de API muestra *"No se pudo cargar el ranking. Intenta de nuevo."* + **"Reintentar"**.
- [ ] **CA-06 Parámetro inválido (HTTP 400):** Enviar `?tipoHuerto=OTRO` o `?disenoPrincipal=ESPIRAL` responde HTTP `400` con `ProblemDetail`.
- [ ] **CA-07 Ranking de voluntarios intacto:** `/ranking/voluntarios` y `GET /api/publico/ranking/miembros` siguen operando sin cambios.
- [ ] **CA-08 Privacidad:** La respuesta JSON de `/api/publico/ranking/comunidades` no contiene `correoContacto` ni `telefonoContacto`.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/RankingServiceImplTest.java`):** Fórmula normalizada, comunidad con 0 voluntarios activos (`max(1, 0)`), desempate por puntos totales y antigüedad, y filtros por `tipoHuerto` y `disenoPrincipal` (individuales y combinados).
- [ ] **Prueba de Controlador (`backend/src/test/java/com/huertos/controller/RankingPublicoControllerTest.java`):** `@WebMvcTest` validando `200 OK` público sin filtros y con query params válidos, y `400 Bad Request` ante un valor de enum inexistente.
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `RankingComunidadesPage.test.tsx`: nota de fórmula visible, filtros `tipoHuerto` / `disenoPrincipal` actualizando podio y tabla, estado vacío con `"Limpiar filtros"` y estado de error con `"Reintentar"`.
  - `PodioComunidades.test.tsx` y `TablaRankingComunidades.test.tsx`: actualizadas para mostrar `puntajeNormalizado` y `miembrosActivos`.

