---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "FO-CU03: Moderación y seguridad del Foro Comunitario (filtro básico, rate-limit 429, ocultar, Nota Oficial MSP y suspender cuenta)"
labels: ["caso-de-uso", "back", "front", "imprescindible", "necesita-info"]
---
## 1. Información General (PUDS)

* **Código:** `FO-CU03`
* **Iteración:** `Iteración C3`
* **Actor Principal:** `Técnico MSP` (moderación) y `Sistema` (protección automática contra abuso)
* **Descripción:** `Implementa la moderación y la seguridad del Foro Comunitario humano: (1) protección automática en el backend al publicar: límite de 10 publicaciones por hora por usuario (HTTP 429, excepto el Técnico MSP) y filtro de palabras prohibidas (HTTP 400); (2) Nota Oficial MSP: el Técnico MSP puede marcar sus respuestas como oficiales; (3) ocultar hilos o respuestas con motivo auditable; (4) suspender cuentas USUARIO_FORO con motivo auditable; y (5) el panel "Moderación del Foro" (/msp/foro-moderacion) para revisar las publicaciones recientes, incluidas las ocultas. En V2 ocultar y suspender no se pueden deshacer desde la app (queda para V3), por eso ambas acciones piden confirmación.`
* **Dependencias:** `Depende de FO-CU01 (#201: rol USUARIO_FORO y migración V19, que incluye las columnas de auditoría de la suspensión) y de FO-CU02 (#202: hilos, respuestas y su detalle). Implementa la regla RNF-02.4 de docs/version2/requisitos/requisitos-calidad-rnf.md (máximo 10 mensajes por usuario por hora → 429), que se verifica en RNF-02 (#205), y hace cumplir las reglas 6 (límite por hora) y 7 (moderación y suspensión) de las Reglas de participación del Foro (US-CU08).`

### Precondiciones
1. `Existen hilos y respuestas en el foro (FO-CU02).`
2. `La V19 incluye en foro_hilos y foro_mensajes las columnas oculto, motivo_ocultacion, moderado_por_id y moderado_en, en foro_mensajes es_nota_oficial_msp, y en usuarios suspendido_por_id, suspendido_en y motivo_suspension.`
3. `La lista de palabras prohibidas está en la propiedad app.foro.palabras-prohibidas de application.yml (no es una migración).`
4. `Para moderar, el usuario tiene sesión activa con el rol TECNICO_MSP.`

### Postcondiciones
1. `Al ocultar una publicación quedan oculto = true, motivo_ocultacion, moderado_por_id (el Técnico MSP del token) y moderado_en. Deja de verse al público; si es un hilo, todo el hilo responde 404 (FO-CU02).`
2. `Al suspender una cuenta USUARIO_FORO quedan activo = false, motivo_suspension, suspendido_por_id (el Técnico MSP del token) y suspendido_en. Su siguiente petición con el token anterior responde 403 (JwtAuthenticationFilter ignora el token de cuentas inactivas) y el login responde 403 con el mensaje actual "Esta cuenta se encuentra inactiva. Comuníquese con la administración del sistema". Sus publicaciones siguen visibles salvo que se oculten una por una.`
3. `Una respuesta del Técnico MSP marcada como oficial queda con es_nota_oficial_msp = true y se ve con la insignia "Nota Oficial MSP" (FO-CU02).`
4. `Una publicación rechazada por el límite por hora o por el filtro no se guarda ni cuenta para el límite.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

**Flujo A: protección automática (Sistema, al crear un hilo o una respuesta de FO-CU02)**
1. El **Usuario** publica un hilo (`POST /api/foro/hilos`) o una respuesta (`POST /api/foro/hilos/{id}/mensajes`).
2. Después de las validaciones de campos de FO-CU02, el **Sistema** cuenta las publicaciones (hilos + respuestas) de ese autor con `creado_en` dentro de la **última hora** (ventana continua calculada con `Clock`). Si ya tiene 10 y su rol **no** es `TECNICO_MSP`, rechaza la publicación con `429` (caso A-2a).
3. El **Sistema** revisa el **título y el contenido** contra la lista `app.foro.palabras-prohibidas`, comparando **palabra completa** sin distinguir mayúsculas ni tildes (una palabra prohibida dentro de otra más larga no se bloquea). Si encuentra una, rechaza la publicación con `400` (caso A-3a).
4. Si pasa ambas revisiones, el **Sistema** guarda la publicación como en FO-CU02.

**Flujo B: Nota Oficial MSP (Técnico MSP)**
1. En el detalle del hilo (`/foro/:id`), el **Técnico MSP** ve en el formulario de respuesta la casilla **"`Publicar como Nota Oficial MSP`"** (sin marcar por defecto). Ningún otro rol la ve.
2. El **Técnico MSP** escribe su respuesta, marca la casilla y pulsa **"`Publicar respuesta`"**.
3. El **Sistema** recibe `esNotaOficialMsp = true` en `POST /api/foro/hilos/{id}/mensajes`, comprueba en el servidor que el rol del token es `TECNICO_MSP` y guarda la respuesta con `es_nota_oficial_msp = true`. La respuesta se ve destacada con la insignia **"Nota Oficial MSP"**. Solo las respuestas pueden ser Nota Oficial, no los hilos.

**Flujo C: ocultar un hilo o una respuesta (Técnico MSP)**
1. El **Técnico MSP** pulsa **"`Ocultar`"** junto a un hilo o una respuesta, en el detalle del hilo o en una fila del panel (Flujo E).
2. El **Sistema** abre un `Modal` con el texto *"¿Ocultar esta publicación? Dejará de verse en el foro y en V2 no se puede volver a mostrar."*, un extracto de la publicación y el campo `Motivo` (`motivo`: obligatorio, máx. 300 caracteres, con contador).
3. El **Técnico MSP** escribe el motivo y pulsa **"`Ocultar publicación`"**.
4. El **Sistema** envía `PATCH /api/msp/foro/hilos/{id}/ocultar` o `PATCH /api/msp/foro/mensajes/{id}/ocultar` con el motivo, guarda la auditoría de la Postcondición 1 y responde `204 No Content`.
5. El **Sistema** cierra el modal y muestra la notificación *"Publicación ocultada."*. Si era una respuesta, desaparece del detalle; si era un hilo, vuelve a la lista del foro o del panel.

**Flujo D: suspender una cuenta USUARIO_FORO (Técnico MSP)**
1. El **Técnico MSP** pulsa **"`Suspender usuario del foro`"**, que solo aparece junto al autor cuando su badge es *"Ciudadano"* (`USUARIO_FORO`), en el detalle del hilo o en el panel.
2. El **Sistema** abre un `Modal` con el texto *"¿Suspender la cuenta de {nombre corto}? No podrá iniciar sesión ni publicar, y en V2 no se puede reactivar."* y el campo `Motivo` (`motivo`: obligatorio, máx. 300 caracteres, con contador).
3. El **Técnico MSP** escribe el motivo y pulsa **"`Suspender cuenta`"**.
4. El **Sistema** envía `PATCH /api/msp/foro/usuarios/{id}/suspender` con el motivo, guarda la suspensión de la Postcondición 2 y responde `204 No Content`.
5. El **Sistema** cierra el modal y muestra la notificación *"Cuenta suspendida: {nombre corto}."*.

**Flujo E: panel "Moderación del Foro" (Técnico MSP)**
1. El **Técnico MSP** pulsa **"`Moderación del Foro`"** en el menú (solo visible para `TECNICO_MSP`) y abre `/msp/foro-moderacion`.
2. El **Sistema** muestra la lista paginada (10 por página, `GET /api/msp/foro/publicaciones?estado=TODAS&page=0&size=10`) de las **publicaciones más recientes, hilos y respuestas, incluidas las ocultas**, ordenadas por `creado_en` descendente, con el filtro **Todas / Visibles / Ocultas**. Cada fila muestra: tipo (*Hilo* / *Respuesta*), título del hilo, extracto del contenido (primeros 120 caracteres), nombre corto del autor con su badge, fecha y estado (*Visible* / *Oculta*). Las ocultas muestran además el motivo, quién la ocultó (nombre corto) y cuándo.
3. Desde cada fila, el **Técnico MSP** puede **"`Ver hilo`"** (abre `/foro/:id` si el hilo está visible), **"`Ocultar`"** (Flujo C, solo si está visible) o **"`Suspender usuario del foro`"** (Flujo D, solo si el autor es `USUARIO_FORO` y su cuenta está activa).

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **A-2a. Se supera el límite de 10 publicaciones por hora (HTTP 429 Too Many Requests):**
  - **Condición:** El autor (rol `USUARIO_FORO`, `RESPONSABLE_COMUNIDAD` o `TECNICO_SIS`) ya tiene 10 publicaciones en la última hora.
  - **Comportamiento:** El Sistema lanza `DemasiadosIntentosException` (ya mapeada a 429 en `GlobalExceptionHandler`) con el mensaje exacto *"Alcanzaste el límite de 10 publicaciones por hora. Intenta nuevamente más tarde."*; el formulario conserva lo escrito. El `TECNICO_MSP` no tiene límite.
* **A-3a. El título o el contenido tienen una palabra prohibida (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con el mensaje exacto *"El contenido infringe las reglas de participación del foro"*; no se guarda ni cuenta para el límite, y el formulario conserva lo escrito para que el usuario lo corrija. El mensaje no dice cuál palabra se detectó.
* **B-3a. Otro rol envía `esNotaOficialMsp = true`:**
  - **Comportamiento:** El Sistema ignora la marca y guarda la respuesta con `es_nota_oficial_msp = false`; la publicación no se rechaza.
* **C-4a / D-4a. Motivo vacío o demasiado largo (HTTP 400 Bad Request):**
  - **Comportamiento:** El error se muestra junto al campo sin cerrar el modal. Mensajes exactos:
    - vacío: *"El motivo es obligatorio"*
    - más de 300 caracteres: *"El motivo no puede superar los 300 caracteres"*
* **C-4b. La publicación ya está oculta (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con *"La publicación ya está oculta"* y no modifica la auditoría existente.
* **C-4c. La publicación no existe (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con *"La publicación indicada no existe"*.
* **D-4b. Se intenta suspender una cuenta que no es `USUARIO_FORO` (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con *"Solo se pueden suspender cuentas de usuarios del foro"*. Nunca se suspende a un `TECNICO_MSP`, `TECNICO_SIS` ni `RESPONSABLE_COMUNIDAD` desde el foro.
* **D-4c. La cuenta ya está suspendida (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con *"La cuenta ya está suspendida"* y no modifica la auditoría existente.
* **D-4d. El usuario no existe (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con *"El usuario indicado no existe"*.
* **D-5a. La cuenta suspendida intenta publicar o iniciar sesión (HTTP 403 Forbidden):**
  - **Comportamiento:** Con el token anterior, `JwtAuthenticationFilter` lo ignora y la petición responde 403. Al iniciar sesión, `AuthServiceImpl` responde 403 con *"Esta cuenta se encuentra inactiva. Comuníquese con la administración del sistema"*.
* **E-2a. No hay publicaciones con el filtro elegido:**
  - **Comportamiento:** El panel muestra *"No hay publicaciones para mostrar."*.
* **G-1. Usuario sin rol `TECNICO_MSP` (HTTP 403 Forbidden):**
  - **Comportamiento:** Cualquier otro rol, o una petición sin token, recibe 403 en `/api/msp/foro/**`; los botones de moderación y la casilla de Nota Oficial no se muestran a otros roles.
* **Regla de negocio:** Moderar es ocultar, nunca borrar: las publicaciones ocultas y las cuentas suspendidas se conservan con su auditoría (quién, cuándo y por qué). En V2 no se puede volver a mostrar una publicación ni reactivar una cuenta desde la app (queda para V3). La lista de palabras prohibidas se edita en `application.yml` y se aplica al reiniciar el backend.

---

## 4. Análisis de Robustez y Diseño Técnico
### 4.1. Frontend (`frontend/src/features/foro/` y `pages/`)
- `PanelModeracionForoView.tsx` + `PanelModeracionForoPage.tsx` en ruta `/msp/foro-moderacion` (entrada **"Moderación del Foro"** en menú de `TECNICO_MSP` en `Layout.tsx`).
- Controles condicionales solo para `TECNICO_MSP` en `DetalleHiloForoView.tsx`: casilla **"Publicar como Nota Oficial MSP"**, botón **"Ocultar"** (con `Modal` de motivo obligatorio máx. 300 caracteres) y botón **"Suspender usuario del foro"** (con `Modal` de confirmación y motivo obligatorio máx. 300 caracteres).
### 4.2. Backend
- `ForoModeracionController.java` (`/api/msp/foro` con `@PreAuthorize("hasRole('TECNICO_MSP')")`, `@Tag` y `@Operation`):
  - `GET /api/msp/foro/publicaciones?estado=TODAS|VISIBLES|OCULTAS&page=&size=` (`PaginaResponse<PublicacionModeracionResponse>`).
  - `PATCH /api/msp/foro/hilos/{id}/ocultar` -> `204 No Content`.
  - `PATCH /api/msp/foro/mensajes/{id}/ocultar` -> `204 No Content`.
  - `PATCH /api/msp/foro/usuarios/{id}/suspender` -> `204 No Content`.
- `ModeracionForoService.java` (interfaz con Javadoc) y `ModeracionForoServiceImpl.java` (`@Transactional`, `Clock` inyectado para ventana continua de 1 hora del rate-limit y timestamps de auditoría).
- DTOs `record`: `MotivoModeracionRequest` (`@NotBlank` + `@Size(max = 300)`), `PublicacionModeracionResponse` y campo opcional `Boolean esNotaOficialMsp` en `CrearMensajeForoRequest` (`#202`).
- Propiedad `app.foro.palabras-prohibidas` en `application.yml` (lista de ~20 palabras base) leída con `@Value` o `@ConfigurationProperties`.
- Reutiliza `DemasiadosIntentosException` (HTTP 429 ya mapeada en `GlobalExceptionHandler`), `ReglaNegocioException` (400) y `RecursoNoEncontradoException` (404).
### 4.3. Base de Datos
- Reutiliza columnas `oculto`, `motivo_ocultacion`, `moderado_por_id`, `moderado_en` y `es_nota_oficial_msp` de `V19`, más `usuarios.activo` y las columnas de auditoría de suspensión en `usuarios` agregadas en `V19` (`suspendido_por_id`, `suspendido_en`, `motivo_suspension`).
### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables
- [x] **Seguridad (Resistencia / Integridad / Responsabilidad / Autenticidad):**
  - Límite de 10 publicaciones por hora por usuario con 429 (RNF-02.4), salvo el Técnico MSP; filtro de palabras aplicado en el backend (no solo en el front); `@PreAuthorize("hasRole('TECNICO_MSP')")` en `/api/msp/foro/**`; la marca de Nota Oficial y el moderador se toman del rol y el usuario del token, nunca del cuerpo; auditoría completa de cada ocultación y suspensión (quién, cuándo y por qué); las cuentas suspendidas quedan bloqueadas de inmediato por `JwtAuthenticationFilter` y en el login.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Métodos `@Transactional`; el conteo de la ventana de 1 hora y el guardado de la publicación ocurren en la misma transacción; ocultar o suspender algo ya oculto o suspendido responde 400 sin alterar la auditoría; la ventana se calcula con `Clock` inyectado (probable con reloj fijo); errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Confirmación obligatoria con motivo y contador antes de ocultar o suspender (acciones que no se deshacen en V2); mensajes exactos de la Sec. 3 sin perder lo escrito; panel con filtro Todas/Visibles/Ocultas y estado vacío; controles de moderación visibles solo para el Técnico MSP; modales y tabla usables solo con teclado; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Mantenibilidad (Reusabilidad / Modificabilidad / Capacidad de ser probado):**
  - Reutiliza `DemasiadosIntentosException`, `ReglaNegocioException`, `RecursoNoEncontradoException`, `Clock`, `Modal`, `Insignia`, `Paginador`, `Notificacion` y el patrón del modal de baja de CP-CU07; lista de palabras en configuración (`app.foro.palabras-prohibidas`), no en el código; Javadoc en `ModeracionForoService`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: el aviso educativo médico del foro está en FO-CU02.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)
- [ ] **CA-01:** La publicación #11 del mismo usuario en menos de 1 hora responde `429` con `ProblemDetail`.
- [ ] **CA-02:** Texto con término prohibido responde `400` y no se guarda.
- [ ] **CA-03:** El Técnico MSP oculta un hilo/mensaje con motivo (deja de mostrarse al público y guarda auditoría) y puede publicar una Nota Oficial MSP.
- [ ] **CA-04:** Al suspender un `USUARIO_FORO`, sus siguientes peticiones con JWT son rechazadas (`403`); intentar suspender a un `TECNICO_MSP` responde `400`.
- [ ] **Pruebas:** `ModeracionForoServiceImplTest`, `ForoModeracionControllerTest`, prueba de integración 429 y `PanelModeracionForoView.test.tsx` (Vitest + MSW).
