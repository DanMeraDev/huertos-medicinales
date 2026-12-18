---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "FO-CU02: Foro Comunitario humano: consulta pública paginada, creación de hilos y respuestas entre usuarios"
labels: ["caso-de-uso", "back", "front", "imprescindible", "necesita-info"]
---
## 1. Información General (PUDS)

* **Código:** `FO-CU02`
* **Iteración:** `Iteración C3`
* **Actor Principal:** `Visitante` (lee, busca y filtra sin cuenta) y `Usuario autenticado activo` (crea consultas y responde): `Usuario del Foro (USUARIO_FORO)`, `Responsable de Comunidad`, `Técnico MSP` o `Técnico SIS`.
* **Descripción:** `Foro Comunitario 100 % humano (el asistente con IA queda para V3) para intercambiar dudas, experiencias de cultivo y saberes ancestrales entre ciudadanos, responsables de huertos y técnicos. La lectura, búsqueda y filtro por categoría son públicos y paginados; publicar consultas (hilos) y respuestas requiere sesión activa. La publicación es inmediata y la moderación se hace después (FO-CU03). Cada publicación muestra el nombre corto del autor con el badge de su rol, y el foro muestra siempre un aviso educativo médico.`
* **Dependencias:** `Depende de FO-CU01 (#201: tablas foro_hilos y foro_mensajes de la V19, rol USUARIO_FORO y reglas de SecurityConfig). FO-CU03 (#203) agrega sobre este caso de uso el filtro de palabras, el límite de 10 mensajes por hora (429), ocultar publicaciones y la Nota Oficial MSP; aquí solo se muestra la insignia "Nota Oficial MSP" de los mensajes que ya la tengan, no se crea.`

### Precondiciones
1. `Existen las tablas foro_hilos y foro_mensajes (V19) y el rol USUARIO_FORO (FO-CU01).`
2. `SecurityConfig deja /api/publico/** abierto y exige sesión en /api/foro/** (FO-CU01).`
3. `Para publicar, el usuario inició sesión con una cuenta activa de cualquier rol.`

### Postcondiciones
1. `Cualquier visitante consulta, busca, filtra y lee de forma paginada los hilos y respuestas visibles (oculto = false).`
2. `Una consulta nueva queda en foro_hilos con autor_id tomado del token, visible al instante.`
3. `Una respuesta nueva queda en foro_mensajes con autor_id tomado del token y es_nota_oficial_msp = false, visible al instante al final del hilo, y el actualizado_en del hilo se actualiza para que suba en la lista.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

**Flujo A: leer, buscar y filtrar (Visitante, sin sesión)**
1. El **Visitante** pulsa **"`Foro`"** en el menú y abre `/foro`.
2. El **Sistema** muestra:
   - El aviso educativo fijo: *"Este foro es un espacio educativo comunitario y no reemplaza la consulta médica. Ante síntomas graves, acuda al establecimiento de salud del MSP más cercano."*
   - El buscador por texto (`q`), el filtro por categoría (`Todas`, `CULTIVO`, `PLANTAS_MEDICINALES`, `SABERES_ANCESTRALES`, `GENERAL`; en pantalla "Cultivo", "Plantas medicinales", "Saberes ancestrales", "General") y el botón **"`Nueva consulta`"**.
   - La lista paginada de hilos visibles (`GET /api/publico/foro/hilos?q=&categoria=&page=0&size=10`), **10 por página**, ordenados por **última actividad** (`actualizado_en` descendente). Cada tarjeta muestra título, categoría, nombre corto del autor con su badge, fecha de publicación y número de respuestas visibles.
3. El **Visitante** escribe un texto y/o elige una categoría. El **Sistema** vuelve a la página 1 y muestra los hilos cuyo **título o contenido** contienen el texto (sin distinguir mayúsculas ni tildes) en esa categoría.
4. El **Visitante** abre un hilo y el **Sistema** muestra `/foro/:id` (`GET /api/publico/foro/hilos/{id}`): título, categoría, contenido, nombre corto y badge del autor, fecha, y todas las respuestas visibles en orden cronológico ascendente (sin paginar), destacando las que tienen la insignia **"Nota Oficial MSP"**.

**Flujo B: crear una consulta (usuario autenticado)**
1. El **Usuario** pulsa **"`Nueva consulta`"**.
2. El **Sistema** abre el formulario en un modal con los campos en este orden: `Categoría` (`categoria`: obligatoria), `Título` (`titulo`: obligatorio, 5–150 caracteres) y `Contenido` (`contenido`: obligatorio, 10–2000 caracteres, con contador de caracteres).
3. El **Usuario** completa los campos y pulsa **"`Publicar`"**.
4. El **Sistema** envía `POST /api/foro/hilos`, toma el autor del token (nunca del cuerpo), guarda el hilo y responde `201 Created` con el detalle del hilo.
5. El **Sistema** cierra el modal, lleva al **Usuario** a `/foro/:id` del hilo nuevo y muestra la notificación *"Tu consulta fue publicada."*.

**Flujo C: responder un hilo (usuario autenticado)**
1. Al final del detalle del hilo, el **Usuario** escribe en el campo **"`Responder`"** (`contenido`: obligatorio, 10–2000 caracteres, con contador) y pulsa **"`Publicar respuesta`"**.
2. El **Sistema** envía `POST /api/foro/hilos/{id}/mensajes`, toma el autor del token, guarda la respuesta con `es_nota_oficial_msp = false`, actualiza `actualizado_en` del hilo y responde `201 Created` con la respuesta.
3. El **Sistema** agrega la respuesta al final de la lista, limpia el campo y muestra la notificación *"Tu respuesta fue publicada."*.

**Nombre corto y badges del autor:** el back arma el nombre visible con la primera palabra de `nombre_completo` y la inicial de la segunda seguida de punto ("María Pérez" → *"María P."*; si solo hay una palabra, se muestra esa). El badge depende del rol: `USUARIO_FORO` → *"Ciudadano"*, `RESPONSABLE_COMUNIDAD` → *"Responsable de Comunidad"*, `TECNICO_MSP` → *"Técnico MSP"*, `TECNICO_SIS` → *"Técnico SIS"*. Nunca se muestran correo, cédula ni el nombre completo.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **A-2a. No hay hilos todavía:**
  - **Comportamiento:** El Sistema muestra *"Aún no hay consultas en el foro."* y el botón "Nueva consulta".
* **A-2b. Error al cargar la lista o el detalle:**
  - **Comportamiento:** El Sistema muestra *"No se pudo cargar el foro."* con el botón **"`Reintentar`"**.
* **A-3a. La búsqueda o el filtro no encuentran hilos:**
  - **Comportamiento:** El Sistema muestra *"No se encontraron consultas con esos filtros."* y conserva el texto y la categoría elegidos.
* **A-3b. Categoría inválida en la URL (HTTP 400 Bad Request):**
  - **Comportamiento:** El `GlobalExceptionHandler` actual (`MethodArgumentTypeMismatchException`) responde `400` con `ProblemDetail`.
* **A-2c. `size` mayor a 50:**
  - **Comportamiento:** El Sistema usa 50 como máximo; sin `size` usa 10.
* **A-4a. Hilo inexistente u oculto por moderación (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con el mensaje exacto *"El hilo indicado no existe"*, el mismo en los dos casos para no revelar que fue moderado. El hilo oculto no aparece en la lista ni en la búsqueda.
* **A-4b. Respuestas ocultas dentro de un hilo visible:**
  - **Comportamiento:** No se muestran al público ni cuentan en el número de respuestas (lo que ve el Técnico MSP lo define FO-CU03).
* **B-1a / C-1a. Visitante sin sesión intenta publicar:**
  - **Comportamiento:** El front no llama al back; muestra *"Para publicar en el foro inicia sesión o crea tu cuenta."* con los enlaces **"`Iniciar sesión`"** (`/login`) y **"`Crear cuenta para el Foro`"** (`/foro/registro`).
* **B-4a / C-2a. Campos vacíos o fuera de rango (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema rechaza la petición (`ProblemDetail` con error por campo) y muestra el error junto al campo sin borrar lo escrito; el modal no se cierra. Mensajes exactos:
    - `categoria` vacía: *"La categoría es obligatoria"*
    - `titulo` vacío: *"El título es obligatorio"*
    - `titulo` fuera de rango: *"El título debe tener entre 5 y 150 caracteres"*
    - `contenido` vacío (hilo o respuesta): *"El contenido es obligatorio"*
    - `contenido` fuera de rango (hilo o respuesta): *"El contenido debe tener entre 10 y 2000 caracteres"*
* **B-4b / C-2b. Petición sin sesión o con token inválido (HTTP 403 Forbidden):**
  - **Comportamiento:** `SecurityConfig` la rechaza; no se guarda nada.
* **B-4c / C-2c. Cuenta suspendida o inactiva (HTTP 403 Forbidden):**
  - **Comportamiento:** `JwtAuthenticationFilter` ya rechaza las cuentas inactivas; no se publica nada (la suspensión la hace FO-CU03).
* **C-2d. Responder un hilo inexistente u oculto (HTTP 404 Not Found):**
  - **Comportamiento:** El Sistema lanza `RecursoNoEncontradoException` con *"El hilo indicado no existe"*; la comprobación se hace dentro de la misma transacción en la que se guarda la respuesta.
* **G-1. Contenido con HTML o scripts:**
  - **Comportamiento:** Se guarda tal cual y se muestra siempre como texto plano (React escapa el texto, sin `dangerouslySetInnerHTML`); los saltos de línea se respetan con CSS.
* **Regla de negocio:** En V2 las consultas y respuestas no se editan ni se borran por su autor (queda para V3); solo el Técnico MSP puede ocultarlas (FO-CU03). Cualquier usuario autenticado y activo puede publicar, sea cual sea su rol. El filtro de palabras prohibidas y el límite de 10 mensajes por hora (429) son de FO-CU03.

---

## 4. Análisis de Robustez y Diseño Técnico
### 4.1. Frontend (`frontend/src/features/foro/`, `pages/` y `components/`)
- `foroApi.ts`, `foroMockHandlers.ts` (integrado en `src/test/mocks/handlers.ts`), `types.ts`.
- `ListaForoView.tsx` (paginación con `Paginador.tsx`, buscador, filtro de categoría, botón **"Nueva consulta"**, aviso educativo fijo, badges de rol con `Insignia.tsx`).
- `DetalleHiloForoView.tsx` (hilo + respuestas con badges de rol usando `Insignia.tsx` y `"Nota Oficial MSP"` + formulario de respuesta y aviso con enlaces a `/login` y `/foro/registro` para visitantes).
- `CrearHiloModal.tsx` (con `Modal.tsx` y `CampoTexto.tsx`) y páginas `ForoPage.tsx` (`/foro`) y `DetalleHiloForoPage.tsx` (`/foro/:id`) registradas en `App.tsx` (`/foro` en `RUTAS_PUBLICAS`).
- Actualizar `REGLAS_FORO` en `frontend/src/components/documentosLegales.ts` (reglas 2, 3 y 7 sin menciones a IA, manteniendo `Versión 1.0`) y revisar `ModalDocumentoLegal.test.tsx`.
### 4.2. Backend
- Enum `CategoriaForo` (`CULTIVO`, `PLANTAS_MEDICINALES`, `SABERES_ANCESTRALES`, `GENERAL`).
- Repositorios `ForoHiloRepository` y `ForoMensajeRepository` con consulta paginada que filtre `oculto = false` y ordene por `actualizado_en` descendente.
- `ForoPublicoController.java` (`GET /api/publico/foro/hilos` paginado con `PaginaResponse` y parámetros `q`, `categoria`, `page`, `size`; `GET /api/publico/foro/hilos/{id}`) y `ForoController.java` (`POST /api/foro/hilos`, `POST /api/foro/hilos/{id}/mensajes`), con `@Tag` y `@Operation`.
- `ForoService.java` (interfaz con Javadoc) y `ForoServiceImpl.java` (`@Transactional`, `Clock`, armado de nombre corto en el back).
- DTOs `record`:
  - `HiloForoResumenResponse` (`id`, `titulo`, `categoria`, `autorNombre` como nombre corto, `autorRol`, `creadoEn`, `actualizadoEn`, `numeroRespuestas`).
  - `HiloForoDetalleResponse` (`id`, `titulo`, `contenido`, `categoria`, `autorNombre`, `autorRol`, `creadoEn`, `mensajes`).
  - `MensajeForoResponse` (`id`, `contenido`, `autorNombre`, `autorRol`, `esNotaOficialMsp`, `creadoEn`).
  - `CrearHiloForoRequest` (`categoria`, `titulo`, `contenido`) y `CrearMensajeForoRequest` (`contenido`, `Boolean esNotaOficialMsp` opcional para `#203`).
### 4.3. Base de Datos
- Reutiliza tablas `foro_hilos` y `foro_mensajes` de `V19`.
### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables
- [x] **Eficiencia de desempeño (Capacidad / Utilización de recursos):**
  - Lista de hilos siempre paginada con `PaginaResponse` (10 por defecto, máximo 50); filtros de texto, categoría y `oculto = false` resueltos en la consulta a la base, no en memoria.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - El autor se toma siempre del token, nunca del cuerpo; sin sesión o con cuenta inactiva responde `403`; los endpoints públicos solo devuelven publicaciones con `oculto = false` y el mismo `404` para hilos inexistentes u ocultos; todo el texto se muestra como texto plano (anti-XSS, sin `dangerouslySetInnerHTML`); solo se expone el nombre corto y el badge del rol, nunca correo, cédula ni nombre completo; la API devuelve `record` Response y nunca entidades.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Publicación en métodos `@Transactional`; al responder, la comprobación de que el hilo existe y está visible y la actualización de su `actualizado_en` se hacen en la misma transacción; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Safety / Protección (Advertencia de riesgos):**
  - Aviso educativo médico fijo y visible en la lista y en el detalle del foro, con la recomendación de acudir al MSP ante síntomas graves.
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Mensajes exactos de la Sec. 3 junto a cada campo sin borrar lo escrito; contador de caracteres; estados vacío, carga y error con "Reintentar"; aviso con enlaces a iniciar sesión o crear cuenta en lugar de un error; cada campo con `<label>`; uso completo con teclado (incluido el modal y el `Paginador`); responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Mantenibilidad (Reusabilidad / Modificabilidad):**
  - Reutiliza `PaginaResponse`, `Paginador`, `Insignia` (badges), `Notificacion`, `Modal` y `CampoTexto`; el nombre corto y el badge se arman en un solo lugar del back; Javadoc en `ForoService`; sin comentarios obvios ni código muerto.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)
- [ ] **CA-01:** Visitante sin login lee, busca, filtra y pagina hilos en `/foro` y abre el detalle `/foro/:id`.
- [ ] **CA-02:** Usuario autenticado crea un hilo y publica una respuesta; ambos aparecen con nombre y badge de rol.
- [ ] **CA-03:** Hilo con HTML/script se muestra como texto plano sin ejecutarse (anti-XSS).
- [ ] **CA-04:** Validaciones de longitud/campos vacíos responden `400` con mensajes exactos en español.
- [ ] **Pruebas:** `ForoServiceImplTest`, `ForoControllerTest`, `ListaForoView.test.tsx` y `DetalleHiloForoView.test.tsx` (Vitest + MSW).
