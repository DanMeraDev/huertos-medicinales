---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "US-CU08: Aceptación obligatoria de Términos y Condiciones, Datos Personales (LOPDP) y Reglas del Foro + pie de página legal"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `US-CU08`
* **Iteración:** `Iteración C1` (Ola 1)
* **Actor Principal:** `Visitante (solicitante de comunidad, sin cuenta)` y `Usuario autenticado (Responsable de Comunidad, Técnico MSP, Técnico SIS)`
* **Descripción:** `Incorpora las 3 aceptaciones legales obligatorias de Hampi Muyu: Términos y Condiciones de uso, Autorización de tratamiento de datos personales (LOPDP del Ecuador) y Reglas de participación del Foro. Cada aceptación queda registrada con su fecha y hora en la base de datos (en su propia migración Flyway: V<N>__agregar_aceptacion_legal_usuarios_y_solicitudes.sql, con el siguiente número libre en develop al fusionar) en los dos puntos de entrada al sistema: el registro (formulario público de solicitud de comunidad, US-CU04) y el acceso (inicio de sesión, US-CU01) de los usuarios que aún no las aceptaron. Además agrega un pie de página legal visible en todas las pantallas, desde donde cualquier persona puede leer los 3 documentos en una ventana modal sin iniciar sesión.`
* **Dependencias:** `Extiende US-CU04 (solicitud pública de comunidad), US-CU06 (aprobación de solicitud, crea al Responsable) y US-CU01 (inicio de sesión), todos de V1. La aceptación del rol USUARIO_FORO queda fuera: se resuelve en FO-CU01 (Iteración C3).`

### Precondiciones
1. `Existe el formulario público de solicitud de comunidad en /solicitar-comunidad, que hoy ya exige consentimientoDatos (LOPDP) y guarda consentimiento_datos y consentimiento_en en solicitudes_comunidad.`
2. `Existe el inicio de sesión POST /api/publico/auth/login, cuyo LoginResponse ya indica requiereCambioClave para redirigir a /cambiar-clave.`
3. `La migración de este caso de uso agrega las columnas de fecha/hora de aceptación legal en usuarios y solicitudes_comunidad (nombres finales en la Sec. 4.3).`
4. `Los textos de Términos y Condiciones, Política de Datos (LOPDP) y Reglas del Foro están redactados y aprobados en esta Issue.`

### Postcondiciones
1. `Toda solicitud de comunidad nueva queda guardada con las 3 aceptaciones en true y la fecha/hora de cada una tomada del Clock inyectado (la LOPDP sigue usando consentimiento_datos y consentimiento_en; se agregan la de Términos y la de Reglas del Foro).`
2. `Al aprobar una solicitud (US-CU06), el usuario Responsable creado hereda las 3 fechas de aceptación de su solicitud, por lo que no se le vuelven a pedir en su primer inicio de sesión.`
3. `Todo usuario que inicia sesión sin alguna de las 3 aceptaciones registradas (cuentas creadas por el Técnico SIS en US-CU03 o existentes antes de esta migración) no puede continuar a su panel hasta aceptarlas; al aceptarlas, sus 3 fechas quedan guardadas en usuarios con el Clock del sistema.`
4. `El pie de página legal se muestra en todas las páginas (públicas y privadas) del Layout.`
5. `Las fechas de aceptación ya registradas nunca se sobrescriben (la primera aceptación es la evidencia legal).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

**Flujo A: Consultar los documentos legales desde el pie de página (cualquier actor, sin sesión)**
1. El **Visitante** ve en la parte inferior de cualquier pantalla el **pie de página legal**, con el texto `"© Hampi Muyu — Noctua Solutions · EPN"` y 3 enlaces: **"`Términos y Condiciones`"**, **"`Protección de Datos (LOPDP)`"** y **"`Reglas del Foro`"**.
2. El **Visitante** pulsa uno de los enlaces.
3. El **Sistema** abre una ventana modal (`Modal` en escritorio, `BottomSheet` en móvil) con el título del documento, su versión y fecha de vigencia (`Versión 1.0 · Vigente desde [fecha]`) y el texto completo con desplazamiento interno, más el botón **"`Cerrar`"**. La modal se cierra también con `Esc` y devuelve el foco al enlace que la abrió.

**Flujo B: Aceptar en el registro (solicitud de comunidad, extiende US-CU04)**
4. El **Visitante** completa el formulario de `/solicitar-comunidad` y pulsa el botón de envío del formulario, como hoy.
5. En la ventana de confirmación previa al envío (`ModalConsentimientoLopdp`, la que hoy pide la LOPDP), el **Sistema** muestra 3 casillas separadas, todas desmarcadas por defecto, cada una con su enlace **"`Leer`"** que abre el documento del Flujo A:
   - `Acepto los Términos y Condiciones de uso de Hampi Muyu` (`aceptaTerminos`: booleano, obligatorio en `true`).
   - `Autorizo el tratamiento de mis datos personales conforme a la LOPDP` (`consentimientoDatos`: booleano, obligatorio en `true`; **ya existe**).
   - `Acepto las Reglas de participación del Foro Comunitario` (`aceptaReglasForo`: booleano, obligatorio en `true`).
6. El botón **"`Confirmar y enviar`"** permanece deshabilitado hasta que las 3 casillas estén marcadas.
7. El **Sistema** (backend) valida que los 3 valores lleguen en `true`, registra la fecha/hora de cada aceptación con el `Clock` inyectado (`ClockConfig.java`), guarda la solicitud y responde `201 Created` como hoy.
8. Cuando el Técnico MSP aprueba la solicitud (US-CU06), el **Sistema** copia las 3 fechas de aceptación de la solicitud al usuario Responsable que crea.

**Flujo C: Aceptar en el acceso (inicio de sesión, extiende US-CU01)**
9. El **Usuario** inicia sesión en `/login` con su correo y contraseña.
10. El **Sistema** responde `200 OK` con el `LoginResponse` actual más el campo `requiereAceptacionLegal` (`true` si al usuario le falta alguna de las 3 fechas de aceptación).
11. Si `requiereAceptacionLegal` es `true`, el **Sistema** (frontend) redirige a `/aceptacion-legal` **antes** que a `/cambiar-clave` o al panel del rol. La pantalla muestra a Kinti con el mensaje `"Antes de continuar, revisa y acepta nuestras reglas de convivencia"` y las mismas 3 casillas del paso 5, con sus enlaces **"`Leer`"**.
12. El **Usuario** marca las 3 casillas y pulsa **"`Aceptar y continuar`"** (deshabilitado hasta marcar las 3).
13. El **Sistema** registra las fechas de aceptación del usuario **autenticado** (identificado por el token, nunca por un id enviado en el cuerpo) y responde `204 No Content`.
14. El **Sistema** (frontend) continúa el flujo normal: `/cambiar-clave` si `requiereCambioClave` es `true`; si no, el panel de su rol. En los siguientes inicios de sesión `requiereAceptacionLegal` llega en `false` y no se vuelve a mostrar la pantalla.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **5a. El Visitante cierra la ventana de confirmación sin marcar las 3 casillas:**
  - **Comportamiento:** La solicitud no se envía y el formulario conserva todos los datos ingresados.
* **7a. Alguna aceptación llega en `false` o ausente en la solicitud (HTTP 400 Bad Request):**
  - **Condición:** `aceptaTerminos`, `consentimientoDatos` o `aceptaReglasForo` es `null` o `false` (validación con `@NotNull` + `@AssertTrue` en `CrearSolicitudComunidadRequest`).
  - **Comportamiento:** El `GlobalExceptionHandler` devuelve `ProblemDetail` con el error por campo y el frontend lo muestra junto a la casilla correspondiente, sin borrar los datos. Mensajes exactos:
    - `aceptaTerminos`: *"Debe aceptar los Términos y Condiciones"*
    - `consentimientoDatos`: *"Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP"* (mensaje actual, no cambia)
    - `aceptaReglasForo`: *"Debe aceptar las Reglas de participación del Foro"*
* **12a. El Usuario no acepta y cierra sesión:**
  - **Condición:** En `/aceptacion-legal` pulsa **"`Cerrar sesión`"**.
  - **Comportamiento:** El Sistema elimina el token y vuelve a `/login`; la próxima vez que inicie sesión se le vuelve a pedir la aceptación.
* **12b. El Usuario intenta entrar a otra ruta privada sin aceptar:**
  - **Comportamiento:** El frontend lo redirige de nuevo a `/aceptacion-legal` mientras `requiereAceptacionLegal` sea `true`.
* **13a. Alguna aceptación llega en `false` o ausente al aceptar tras el login (HTTP 400 Bad Request):**
  - **Comportamiento:** Mismos mensajes exactos del caso 7a.
* **13b. Petición sin token o con token inválido (HTTP 401 Unauthorized):**
  - **Comportamiento:** El Sistema rechaza la petición y el frontend redirige a `/login`.
* **13c. El usuario ya tenía aceptados los 3 documentos (idempotencia, HTTP 204 No Content):**
  - **Comportamiento:** El Sistema responde `204 No Content` **sin sobrescribir** las fechas originales.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

<!--
Marca con [x] las capas que toca este Caso de Uso y especifica los nombres exactos
respetando la estructura del repositorio (docs/backend/estructura.md, docs/frontend/estructura.md, docs/db/estructura.md).
-->
### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)

- [x] **Componentes Compartidos (`frontend/src/components/`):**
  - `PiePaginaLegal.tsx` y `PiePaginaLegal.css`: Pie de página global renderizado al final de `Layout.tsx` en todas las vistas públicas y privadas. Presenta el texto copyright `"© Hampi Muyu — Noctua Solutions · EPN"` y enlaces interactivos para `"Términos y Condiciones"`, `"Protección de Datos (LOPDP)"`, `"Reglas del Foro"` y `"Referencias"`. Implementa navegación por teclado accesible (`role="contentinfo"`, contrastes Savia Andina WCAG AA).
  - `ModalDocumentoLegal.tsx`: Modal centrado accesible (en escritorio) y BottomSheet táctil (en móvil desde 360px). Recibe el documento a visualizar (`tipoDocumento: 'TERMINOS' | 'LOPDP' | 'REGLAS_FORO'`), su versión y fecha de vigencia. Dispone de trampa de foco (`focus trap`), cierre mediante tecla `Esc` o botón `Cerrar`, y retorna automáticamente el foco al elemento desencadenante (`trigger`) que abrió el modal.

- [x] **Feature Autenticación (`frontend/src/features/auth/`):**
  - `FormularioAceptacionLegal.tsx` y `FormularioAceptacionLegal.css`: Formulario con 3 casillas de verificación obligatorias desmarcadas por defecto (`aceptaTerminos`, `consentimientoDatos`, `aceptaReglasForo`), cada una con su `<label>` asociado mediante `htmlFor`, mensaje descriptivo y botón `"Leer"` que abre `ModalDocumentoLegal`. Acompañado por `KintiGuia` (`variante="sabiduria"`, 96px). Botón primario `"Aceptar y continuar"` deshabilitado hasta que las 3 casillas estén en `true`. Enlace secundario `"Cerrar sesión"` para cancelar el flujo.
  - `authApi.ts`: Incorpora la función `aceptarTerminosLegales(datos: AceptarTerminosLegalesRequest): Promise<void>` invocando `PUT /api/usuarios/aceptacion-legal` mediante el cliente de `api/client.ts`. Se actualiza el tipo `LoginResponse` para incluir el atributo `requiereAceptacionLegal: boolean`.

- [x] **Feature Solicitudes Público (`frontend/src/features/solicitudes-publico/`):**
  - `ModalConsentimientoLopdp.tsx` (ya existe; hoy pide solo la LOPDP): Se extiende el modal de confirmación previo al envío de solicitud para presentar las 3 casillas de aceptación legal obligatorias desmarcadas (`aceptaTerminos`, `consentimientoDatos` y `aceptaReglasForo`) con enlaces `"Leer"`. El botón `"Confirmar y enviar"` permanece deshabilitado hasta marcar las 3 casillas.
  - `solicitudesPublicoApi.ts`: Se actualiza la interfaz `CrearSolicitudComunidadRequest` añadiendo `aceptaTerminos: boolean` y `aceptaReglasForo: boolean`.

- [x] **Página / Ruteo (`frontend/src/pages/` y `frontend/src/App.tsx`):**
  - `AceptacionLegalPage.tsx`: Vista dedicada bajo la ruta `/aceptacion-legal`. Evalúa la sesión; si el usuario no requiere aceptación legal o no está autenticado, redirige pertinentemente.
  - `App.tsx`: Registro de la ruta protegida `<Route path="/aceptacion-legal" element={<AceptacionLegalPage />} />`. Se actualiza la lógica de redirección post-login en `features/auth/LoginForm.tsx` (la usa `pages/LoginPage.tsx`) para priorizar `/aceptacion-legal` antes de `/cambiar-clave` o el panel principal cuando `requiereAceptacionLegal === true`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)

- [x] **Controller (`com.huertos.controller`):**
  - `UsuarioController.java` (junto a `PUT /api/usuarios/cambiar-clave`, que ya exige usuario autenticado):
    - `PUT /api/usuarios/aceptacion-legal` -> Usuario autenticado (agregar la regla `.authenticated()` en `SecurityConfig`, igual que `cambiar-clave`). Recibe `@Valid @RequestBody AceptarTerminosLegalesRequest request` y toma el correo del token. Retorna `204 No Content`.
  - `AuthController.java`:
    - `POST /api/publico/auth/login` -> Mantiene la ruta actual, retornando `LoginResponse` extendido con el campo `requiereAceptacionLegal`.
  - `SolicitudComunidadController.java`:
    - `POST /api/publico/solicitudes-comunidad` -> Recibe `CrearSolicitudComunidadRequest` con las 3 validaciones booleanas obligatorias, retornando `201 Created`.

- [x] **DTOs (`com.huertos.dto`):**
  - `AceptarTerminosLegalesRequest.java` (`record`):
    - `@NotNull(message = "Debe aceptar los Términos y Condiciones") @AssertTrue(message = "Debe aceptar los Términos y Condiciones") Boolean aceptaTerminos`
    - `@NotNull(message = "Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP") @AssertTrue(message = "Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP") Boolean consentimientoDatos`
    - `@NotNull(message = "Debe aceptar las Reglas de participación del Foro") @AssertTrue(message = "Debe aceptar las Reglas de participación del Foro") Boolean aceptaReglasForo`
  - `LoginResponse.java` (`record`): Se añade el campo `boolean requiereAceptacionLegal`.
  - `CrearSolicitudComunidadRequest.java` (`record`): Se añaden los campos `@NotNull @AssertTrue Boolean aceptaTerminos` y `@NotNull @AssertTrue Boolean aceptaReglasForo`, manteniendo `consentimientoDatos`.

- [x] **Service (`com.huertos.service` y `com.huertos.service.impl`):**
  - `AuthService.java` y `AuthServiceImpl.java` (login):
    - Inyección por constructor de `UsuarioRepository`, `JwtService` y `Clock` (`ClockConfig.java`).
    - Modificación de `iniciarSesion(...)` para evaluar si el usuario tiene `aceptaTerminosEn == null || consentimientoDatosEn == null || aceptaReglasForoEn == null` y asignar `requiereAceptacionLegal`.
  - `UsuarioService.java` y `UsuarioServiceImpl.java` (aceptación, junto a `cambiarClave`):
    - Nuevo método `void registrarAceptacionLegal(String correo, AceptarTerminosLegalesRequest request)` anotado con `@Transactional`.
    - **Javadoc obligatorio:** En `UsuarioService.java` documentando la regla de inmutabilidad legal: *"Las fechas de aceptación ya registradas nunca se sobrescriben ante peticiones redundantes (idempotencia para preservación de evidencia de consentimiento legal LOPDP)"*.
  - `SolicitudComunidadService.java` y `SolicitudComunidadServiceImpl.java`:
    - En `registrarSolicitud(...)`: Asigna con el `Clock` del sistema las fechas `aceptaTerminosEn`, `consentimientoEn` y `aceptaReglasForoEn`.
    - En `aprobarSolicitud(...)`: Hereda en la misma transacción (`@Transactional`) las 3 fechas de la solicitud al nuevo objeto `Usuario` Responsable (`aceptaTerminosEn`, `consentimientoDatosEn = solicitud.getConsentimientoEn()`, `aceptaReglasForoEn`).

- [x] **Mapper (`com.huertos.mapper`):**
  - `SolicitudComunidadMapper.java`: Asignación de `aceptaTerminos` y `aceptaReglasForo` desde el request hacia la entidad `SolicitudComunidad`.

> **Nota QA:** esta issue tiene su propia migración: `V<N>__agregar_aceptacion_legal_usuarios_y_solicitudes.sql`. Antes de abrir el PR, hacer `git pull origin develop` y reemplazar `<N>` por el siguiente número libre (regla del Gestor: una migración por PR, sin reservar números).

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)

- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V<N>__agregar_aceptacion_legal_usuarios_y_solicitudes.sql`):**
  - Alteración de tabla `solicitudes_comunidad`:
    ```sql
    ALTER TABLE solicitudes_comunidad
        ADD COLUMN acepta_terminos BOOLEAN NOT NULL DEFAULT TRUE,
        ADD COLUMN acepta_terminos_en DATETIME NULL,
        ADD COLUMN acepta_reglas_foro BOOLEAN NOT NULL DEFAULT TRUE,
        ADD COLUMN acepta_reglas_foro_en DATETIME NULL;
    ```
  - Alteración de tabla `usuarios`:
    ```sql
    ALTER TABLE usuarios
        ADD COLUMN acepta_terminos_en DATETIME NULL,
        ADD COLUMN consentimiento_datos_en DATETIME NULL,
        ADD COLUMN acepta_reglas_foro_en DATETIME NULL;
    ```

- [x] **Entidad JPA (`com.huertos.model.Usuario.java` y `SolicitudComunidad.java`):**
  - `Usuario.java`:
    - `private LocalDateTime aceptaTerminosEn;`
    - `private LocalDateTime consentimientoDatosEn;`
    - `private LocalDateTime aceptaReglasForoEn;`
  - `SolicitudComunidad.java`:
    - `private boolean aceptaTerminos;`
    - `private LocalDateTime aceptaTerminosEn;`
    - `private boolean aceptaReglasForo;`
    - `private LocalDateTime aceptaReglasForoEn;`

- [x] **Repository (`com.huertos.repository.UsuarioRepository.java`):**
  - Uso de `findByCorreo(String correo)` para consultar y actualizar el estado de aceptación del usuario autenticado.

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)

<!--
Marca con [x] las características de calidad que aplican a este Caso de Uso.
Los requisitos transversales que no pertenecen a un solo CU van en una Issue
"Requisito de Calidad" (RNF-NN) y no aquí.
-->
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Casillas desmarcadas por defecto y botón deshabilitado hasta marcar las 3; mensajes exactos en español por casilla; cada casilla con `<label>` asociado; modales de lectura con cierre por `Esc`, foco atrapado y retorno del foco; pie de página y modales legibles desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad / Responsabilidad):**
  - La aceptación tras el login solo aplica al usuario del token (`isAuthenticated()`), nunca a un id del cuerpo; las fechas de aceptación no se exponen en respuestas públicas; las fechas registradas no se sobrescriben (evidencia de consentimiento LOPDP).
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service; todas las fechas con el `Clock` inyectado; errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`); la aprobación de solicitud copia las 3 fechas en la misma transacción que crea al usuario.
- [x] **Mantenibilidad:**
  - Javadoc en los métodos de service nuevos (regla: no sobrescribir fechas, herencia de fechas desde la solicitud); textos legales en un único lugar reutilizado por el pie de página, la solicitud y `/aceptacion-legal`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

<!-- Todo PR debe pasar los workflows .github/workflows/backend.yml y frontend.yml -->
### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Pie de página:** se ve en todas las pantallas públicas y privadas con el texto `"© Hampi Muyu — Noctua Solutions · EPN"` y los 3 enlaces; cada enlace abre su documento con título, versión y fecha de vigencia.
- [ ] **CA-02 Modal accesible:** la modal se cierra con `Esc` y con **"Cerrar"**, y el foco vuelve al enlace que la abrió; en 360px se muestra como `BottomSheet`.
- [ ] **CA-03 Solicitud con las 3 casillas:** en `/solicitar-comunidad` las 3 casillas salen desmarcadas y **"Confirmar y enviar"** está deshabilitado hasta marcar las 3; con las 3 marcadas la solicitud responde `201` y en `solicitudes_comunidad` quedan `acepta_terminos_en`, `consentimiento_en` y `acepta_reglas_foro_en` con la hora del `Clock`.
- [ ] **CA-04 Validación en el servidor:** un `POST /api/publico/solicitudes-comunidad` con `aceptaTerminos`, `consentimientoDatos` o `aceptaReglasForo` en `false` o ausente responde `400` con el mensaje exacto de la Sec. 3 (7a) en el campo correspondiente, y el formulario conserva los datos.
- [ ] **CA-05 Herencia al aprobar:** al aprobar una solicitud (US-CU06), el usuario Responsable creado tiene las 3 fechas iguales a las de su solicitud y en su primer login recibe `requiereAceptacionLegal = false`.
- [ ] **CA-06 Login sin aceptaciones:** un usuario sin alguna de las 3 fechas (por ejemplo, uno creado por el Técnico SIS) recibe `requiereAceptacionLegal = true`, es llevado a `/aceptacion-legal` **antes** de `/cambiar-clave`, y si intenta abrir otra ruta privada vuelve a `/aceptacion-legal`.
- [ ] **CA-07 Aceptar tras el login:** al marcar las 3 y pulsar **"Aceptar y continuar"**, se guardan las 3 fechas del usuario del token; el siguiente login trae `requiereAceptacionLegal = false`.
- [ ] **CA-08 Idempotencia:** aceptar por segunda vez responde `204` y **no cambia** las fechas guardadas.
- [ ] **CA-09 Seguridad:** el endpoint de aceptación sin token o con token inválido responde `403`; las fechas de aceptación no aparecen en ninguna respuesta pública.
- [ ] **CA-10 Cerrar sesión:** en `/aceptacion-legal`, **"Cerrar sesión"** borra el token y vuelve a `/login`.

### 5.2. Pruebas automatizadas requeridas
- [ ] **`AuthServiceImplTest`** (JUnit 5 + Mockito, `Clock.fixed(...)`): `requiereAceptacionLegal` en `true` si falta cualquiera de las 3 fechas y en `false` si están las 3; `requiereAceptacionLegal` llega en el `LoginResponse` (CA-06).
- [ ] **`UsuarioServiceImplTest`** (JUnit 5 + Mockito, `Clock.fixed(...)`): `registrarAceptacionLegal` guarda las 3 fechas con el `Clock` en el usuario del correo del token; no sobrescribe fechas existentes (CA-07, CA-08).
- [ ] **`SolicitudComunidadServiceImplTest`:** `registrarSolicitud` guarda las 3 fechas con el `Clock`; `aprobarSolicitud` copia las 3 fechas al Responsable creado (CA-05).
- [ ] **`SolicitudComunidadPublicoControllerTest`** (`@WebMvcTest`): `201` con las 3 en `true`; `400` con el mensaje exacto por cada una en `false` y por cada una ausente (CA-04).
- [ ] **`UsuarioControllerTest`** (`@WebMvcTest`): aceptación legal `204` con token válido, `400` con alguna casilla en `false`, `403` sin token (CA-07, CA-09).
- [ ] **`AuthControllerTest`:** el login devuelve `requiereAceptacionLegal`.
- [ ] **Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `PiePaginaLegal.test.tsx`: muestra los 3 enlaces y abre la modal del documento correcto.
  - `ModalDocumentoLegal.test.tsx`: cierra con `Esc` y devuelve el foco (CA-02).
  - `ModalConsentimientoLopdp.test.tsx`: botón deshabilitado hasta marcar las 3 casillas y muestra el error por campo que responde el back (CA-03, CA-04).
  - `FormularioAceptacionLegal.test.tsx`: botón deshabilitado hasta marcar las 3; al aceptar llama al endpoint y redirige; **"Cerrar sesión"** vuelve a `/login` (CA-07, CA-10).
  - `LoginForm.test.tsx`: con `requiereAceptacionLegal = true` redirige a `/aceptacion-legal` antes que a `/cambiar-clave` (CA-06).


