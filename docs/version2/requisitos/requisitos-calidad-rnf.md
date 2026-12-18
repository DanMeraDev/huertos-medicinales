# Requisitos de calidad (RNF) de la Versión 2

Especifica los requisitos no funcionales transversales RNF-01 a RNF-04 del plan V2 como reglas medibles y verificables. Cada uno se traza a su subcaracterística de ISO/IEC 25010:2023 y sigue la plantilla `requisito-calidad.md`. Es parte de TAREA-02 (Iteración C1) y se verificó contra el código final de la V2 en TAREA-07.

Relacionados: [Matriz ISO/IEC 25010 y 25019](matriz-iso-25010-25019.md) · [Uso de IA](../../reglas/uso-de-ia.md) · [Estructura del back](../../backend/estructura.md) · [Estructura del front](../../frontend/estructura.md)

## 1. Reglas comunes

- Un RNF se cierra solo cuando **todas** sus reglas se cumplen y su evidencia está en `docs/version2/pruebas-y-calidad/`.
- Cada regla indica **cómo se verifica**: un comando, una prueba automatizada o una auditoría reproducible. Si no se puede verificar así, no es una regla de este documento.
- El CI (`.github/workflows/backend.yml` y `frontend.yml`) debe quedar en verde con `./mvnw -B verify`, `npm run lint`, `npm run coverage` y `npm run build`.
- La línea base de cada RNF se tomó de `develop` en el commit `c330691`, antes de implementarlo. El estado al cierre de la V2 se verificó en el commit `4cb804f` (15 de diciembre de 2026).

## 2. Trazabilidad

| RNF | Iteración | Característica | Subcaracterísticas | Responsable | QA |
|---|---|---|---|---|---|
| RNF-01 | C1 | Mantenibilidad | Modularidad, Analizabilidad | Andrés | Daniel |
| RNF-02 | C4 | Seguridad, Fiabilidad | Confidencialidad, Integridad, Resistencia, Tolerancia a fallos, Disponibilidad | Daniel / Erick | Andrés |
| RNF-03 | C4 | Mantenibilidad, Fiabilidad | Modificabilidad, Analizabilidad, Capacidad de ser probado, Ausencia de fallos | Andrés / Jeimy | Daniel |
| RNF-04 | C4 | Capacidad de interacción, Flexibilidad | Inclusividad, Operabilidad, Adaptabilidad | Franciel / Sabina | Daniel |

## 3. RNF-01: Capas limpias en `service/impl/` y Javadoc base

- **Norma:** ISO/IEC 25010:2023
- **Característica:** Mantenibilidad
- **Subcaracterística:** Modularidad (principal), Analizabilidad
- **Iteración:** Iteración C1
- **Prioridad:** imprescindible

**Línea base:** `ActividadCatalogoServiceImpl` y `SubhuertoServiceImpl` están en `com.huertos.service` en lugar de `com.huertos.service.impl`. `ActividadCatalogoService` no tiene Javadoc.

**Estado al cierre de la V2:** cumple RNF-01.1 a RNF-01.4 (#176). Las 28 implementaciones están en `service/impl/`, ningún controller importa `com.huertos.repository` y las 28 interfaces de `service/` tienen Javadoc ([cobertura-back-rnf03.md](../pruebas-y-calidad/cobertura-back-rnf03.md)).

**Archivos / capas:** `backend/src/main/java/com/huertos/service/`, `service/impl/` y sus pruebas.

| ID | Regla medible | Cómo se verifica |
|---|---|---|
| RNF-01.1 | 0 clases `*ServiceImpl` fuera de `com.huertos.service.impl`. | `find backend/src/main/java/com/huertos/service -maxdepth 1 -name "*ServiceImpl.java"` no devuelve resultados. |
| RNF-01.2 | 0 controllers que importen `com.huertos.repository`. | `grep -l "import com.huertos.repository" backend/src/main/java/com/huertos/controller/*.java` no devuelve resultados. |
| RNF-01.3 | `ActividadCatalogoService` y `SubhuertoService` tienen Javadoc en el 100 % de sus métodos. | Revisión del PR: cada método de ambas interfaces tiene un bloque `/** */`. |
| RNF-01.4 | El movimiento no cambia el comportamiento: las pruebas existentes de ambos servicios pasan sin modificar lo que esperan. | `./mvnw verify` en verde; el diff de las pruebas solo cambia `package` e `import`. |

## 4. RNF-02: Endurecimiento de seguridad y fiabilidad

- **Norma:** ISO/IEC 25010:2023
- **Característica:** Seguridad y Fiabilidad
- **Subcaracterística:** Confidencialidad, Integridad, Resistencia, Tolerancia a fallos, Disponibilidad
- **Iteración:** Iteración C4
- **Prioridad:** imprescindible

**Línea base:** `frontend/nginx.conf` no envía cabeceras de seguridad ni define `proxy_read_timeout`. `docker-compose.yml` solo tiene healthcheck del servicio `db`. `application-prod.yml` ya exige variables sin valor por defecto, oculta stacktraces y desactiva Swagger por defecto.

**Estado al cierre de la V2:** cumple RNF-02.1, RNF-02.2 y RNF-02.4 a RNF-02.7 (#244 y FO-CU03). `frontend/nginx.conf` envía las 3 cabeceras con `always` y define `proxy_read_timeout 30s` en `location /api/`; el servicio `api` tiene healthcheck sobre `/actuator/health` y `web` espera con `condition: service_healthy`; `PerfilProdConfigTest` comprueba el perfil `prod` (sin detalle de health ni stacktrace, Swagger solo con `SWAGGER_ENABLED=true` y arranque fallido si falta una variable obligatoria); `ForoServiceImplTest` y `ForoModeracionIntegrationTest` comprueban el límite de publicaciones y la exención del Técnico MSP. La verificación en Docker está en [evidencia-docker-rnf02.md](../pruebas-y-calidad/evidencia-docker-rnf02.md).

**Archivos / capas:** `frontend/nginx.conf`, `docker-compose.yml`, `backend/src/main/resources/application-prod.yml` y el límite de publicaciones del foro (FO-CU03).

| ID | Regla medible | Cómo se verifica | Subcaracterística |
|---|---|---|---|
| RNF-02.1 | Toda respuesta de Nginx incluye `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y `Referrer-Policy`. | `curl -I http://localhost:5173/` y `curl -I http://localhost:5173/api/ping` muestran las 3 cabeceras. | Integridad |
| RNF-02.2 | `location /api/` define `proxy_read_timeout 30s`. | Revisión de `nginx.conf`: el bloque `location /api/` contiene `proxy_read_timeout 30s`. | Tolerancia a fallos |
| RNF-02.3 | *Retirada: el asistente de IA del foro pasó a V3.* | — | — |
| RNF-02.4 | Si un usuario que no es `TECNICO_MSP` intenta publicar más de 10 veces (hilos y respuestas) en una hora, la API responde 429 con `ProblemDetail`. Lo implementa FO-CU03. | `onceavaPublicacionEnLaHoraLanza429EnMariaDb` en `ForoModeracionIntegrationTest` y `tecnicoMspEstaExentoDelLimiteDePublicaciones` en `ForoServiceImplTest`. | Resistencia |
| RNF-02.5 | El servicio `api` de `docker-compose.yml` tiene healthcheck sobre `/actuator/health` y `web` espera a que esté sano. | `docker compose ps` muestra `api` como `healthy` antes de que arranque `web`. | Disponibilidad |
| RNF-02.6 | En el perfil `prod`, ninguna respuesta de error incluye stacktrace ni el detalle de health, y Swagger no responde salvo con `SWAGGER_ENABLED=true`. | Con `SPRING_PROFILES_ACTIVE=prod`: `/actuator/health` no muestra `components`, `/swagger-ui.html` responde 404 y un error 500 no muestra `trace`. | Confidencialidad |
| RNF-02.7 | En el perfil `prod`, la aplicación no arranca si falta `JWT_SECRET`, `DB_URL`, `DB_USER`, `DB_PASSWORD` o `CORS_ORIGINS`. | Arrancar con `prod` sin cada variable: el arranque falla. | Confidencialidad |

## 5. RNF-03: Refactor de mantenibilidad y cobertura mínima

- **Norma:** ISO/IEC 25010:2023
- **Característica:** Mantenibilidad y Fiabilidad
- **Subcaracterística:** Modificabilidad, Analizabilidad, Capacidad de ser probado, Ausencia de fallos
- **Iteración:** Iteración C4
- **Prioridad:** imprescindible

**Línea base:** `ConfiguracionHuertoView.tsx` mide 581 líneas. `ActividadCatalogoService` y `PingService` no tienen Javadoc. `PingController` no tiene `@Tag`. JaCoCo solo genera el reporte (`backend/pom.xml`) y Vitest no define umbrales (`frontend/vite.config.ts`): la cobertura baja no hace fallar el CI. `develop` ya trae 3 advertencias de Oxlint `react(set-state-in-effect)` (`features/talentos/CrearTalentoForm.tsx`, `features/miembros/FichaMiembroModal.tsx` y `features/miembros/TablaMiembrosComunidad.tsx`) que se deben limpiar dentro de RNF-03 para cumplir RNF-03.5.

**Estado al cierre de la V2:** cumple RNF-03.1 a RNF-03.7 (#243 y #247). `ConfiguracionHuertoView.tsx` mide 290 líneas y ningún componente de `huerto-configuracion/` pasa de 300; las 28 interfaces de `service/` tienen Javadoc y los 31 controllers `@Tag` y `@Operation`; `npm run lint` termina con 0 errores y 0 advertencias; la regla `check` de JaCoCo exige 80 % de líneas (hoy 88,18 %) y Vitest exige 75 % en sentencias, ramas, funciones y líneas (hoy 85,35 %, 78,57 %, 85,78 % y 86,15 %) ([back](../pruebas-y-calidad/cobertura-back-rnf03.md), [front](../pruebas-y-calidad/cobertura-front-rnf03.md)). RNF-03.8: tras la regresión final, el reporte de defectos V2 (DEF-01 a DEF-43) no tiene defectos críticos ni altos abiertos ([casos-de-prueba-v2.pdf](../pruebas-y-calidad/casos-de-prueba-v2.pdf)).

**Archivos / capas:** `frontend/src/features/huerto-configuracion/`, interfaces de `backend/src/main/java/com/huertos/service/`, controllers, `backend/pom.xml` (plugin JaCoCo ya existente) y `frontend/vite.config.ts`.

| ID | Regla medible | Cómo se verifica | Subcaracterística |
|---|---|---|---|
| RNF-03.1 | `ConfiguracionHuertoView.tsx` y cada componente que se extraiga de él miden 300 líneas o menos. | `wc -l frontend/src/features/huerto-configuracion/*.tsx`. | Modificabilidad |
| RNF-03.2 | El refactor no cambia el comportamiento: `ConfiguracionHuertoView.test.tsx` pasa sin cambiar lo que espera. | `npm run test:run` en verde; el diff de la prueba no toca `expect`. | Modificabilidad |
| RNF-03.3 | El 100 % de los métodos de las interfaces de `com.huertos.service` tiene Javadoc. | Revisión del PR por cada interfaz de `service/`. | Analizabilidad |
| RNF-03.4 | El 100 % de los controllers tiene `@Tag` y cada endpoint `@Operation`. | `grep -L "@Tag" backend/src/main/java/com/huertos/controller/*.java` no devuelve resultados. | Analizabilidad |
| RNF-03.5 | `npm run lint` termina con 0 errores y 0 advertencias. | Salida de `npm run lint` en el CI. | Analizabilidad |
| RNF-03.6 | Cobertura de líneas del back ≥ 80 %, aplicada como regla `check` de JaCoCo que hace fallar `./mvnw verify`. | Reporte `backend/target/site/jacoco/index.html` y CI en rojo si baja del umbral. | Capacidad de ser probado |
| RNF-03.7 | Cobertura de líneas del front ≥ 75 %, aplicada como `coverage.thresholds` de Vitest que hace fallar `npm run coverage`. | Salida de `npm run coverage` en el CI. | Capacidad de ser probado |
| RNF-03.8 | 0 defectos de severidad crítica o alta abiertos al cerrar la iteración. | Reporte de defectos V2. | Ausencia de fallos |

## 6. RNF-04: Accesibilidad, inclusividad y adaptabilidad

- **Norma:** ISO/IEC 25010:2023
- **Característica:** Capacidad de interacción y Flexibilidad
- **Subcaracterística:** Inclusividad (principal), Operabilidad, Adaptabilidad
- **Iteración:** Iteración C4
- **Prioridad:** imprescindible

**Línea base:** `index.html` declara `lang="es"`; los nombres quichuas usan `lang="qu"` en `FichaTecnicaView.tsx`, `TarjetaPlanta.tsx` y `ListaResultadosPlantas.tsx`. Hay atributos `aria-*` en 68 componentes. No hay auditoría Lighthouse registrada.

**Estado al cierre de la V2:** cumple RNF-04.1 a RNF-04.5 (#245). Lighthouse Accessibility da entre 94 y 100 en las 9 páginas auditadas, en móvil y escritorio; se ajustó el contraste en `index.css` y se agregó `lang="qu"` en `VisorFaseLunar.tsx` ([lighthouse/README.md](../pruebas-y-calidad/lighthouse/README.md)). RNF-04.6 a RNF-04.8 están verificados en el navegador según esa misma auditoría; la prueba en un celular y una tablet reales se hace en la regresión total (TAREA-07).

**Páginas auditadas:** inicio, directorio y mapa de comunidades (CM-CU09), catálogo de plantas, referencias (CP-CU09), saberes ancestrales, calendario lunar, ranking (GM-CU07), foro (FO-CU02) y login. La ficha de planta y la bodega no se auditaron con Lighthouse; se revisan en la regresión total.

**Archivos / capas:** `frontend/src/components/`, `features/` y `pages/`, sus archivos `.css`.

| ID | Regla medible | Cómo se verifica | Subcaracterística |
|---|---|---|---|
| RNF-04.1 | Lighthouse Accessibility ≥ 90 en cada página auditada, en modo móvil y escritorio. | Reportes de Lighthouse (Chrome DevTools) guardados en `docs/version2/pruebas-y-calidad/lighthouse/`. | Inclusividad |
| RNF-04.2 | Contraste ≥ 4.5:1 en texto normal y ≥ 3:1 en texto grande y en bordes de controles (WCAG 2.1 AA, 1.4.3 y 1.4.11). | Auditoría de contraste de Lighthouse sin fallos. | Inclusividad |
| RNF-04.3 | Toda imagen informativa tiene `alt` descriptivo y toda imagen decorativa `alt=""`. | Auditoría de Lighthouse sin fallos de `image-alt`; revisión del PR. | Inclusividad |
| RNF-04.4 | Todo campo de formulario tiene una etiqueta asociada y los errores se anuncian con `role="alert"` o `aria-live`. | Pruebas Vitest que buscan los campos con `getByLabelText` y los errores con `getByRole('alert')`. | Inclusividad |
| RNF-04.5 | Todo texto en quichua lleva `lang="qu"`. | Revisión del PR de cada vista con nombres o textos quichuas. | Inclusividad |
| RNF-04.6 | Toda acción se puede completar solo con teclado, con foco visible y sin trampas de foco en `Modal` y `BottomSheet`. | Caso de prueba manual de navegación con Tab, Shift+Tab, Enter y Esc por página auditada. | Operabilidad |
| RNF-04.7 | Sin desplazamiento horizontal ni contenido cortado en anchos de 360, 768, 1024 y 1920 px. | Matriz de prueba en el modo dispositivo de Chrome y en un celular y una tablet reales. | Adaptabilidad |
| RNF-04.8 | Las páginas auditadas funcionan en la última versión de Chrome, Edge, Firefox y Safari, sin requerir WebGL. | Matriz multi-navegador; el mapa se verifica con la aceleración por hardware desactivada. | Adaptabilidad |
