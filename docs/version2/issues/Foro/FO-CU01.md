---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "FO-CU01: Registro público y autenticación de USUARIO_FORO con aceptación legal (migración V19 del foro)"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible", "necesita-info"]
---
## 1. Información General (PUDS)

* **Código:** `FO-CU01`
* **Iteración:** `Iteración C3`
* **Actor Principal:** `Visitante` (al registrarse pasa a ser `Usuario del Foro`, rol `USUARIO_FORO`)
* **Descripción:** `Permite que un Visitante cree una cuenta ciudadana gratuita con el rol ligero USUARIO_FORO para participar en el Foro Comunitario humano (sin IA). El registro pide solo nombre completo, correo, fecha de nacimiento y contraseña; exige ser mayor de 18 años y aceptar las 3 casillas legales de US-CU08 (Términos y Condiciones, Protección de Datos LOPDP y Reglas de participación del Foro). No pide cédula, género ni teléfono: por eso la migración V19__crear_foro_comunitario.sql deja identificacion y genero como opcionales (NULL) en usuarios, sin cambiar las cuentas existentes, y además crea las tablas foro_hilos y foro_mensajes que usan FO-CU02 y FO-CU03.`
* **Dependencias:** `Reutiliza las aceptaciones legales de US-CU08 (#162: columnas de la V16, ModalDocumentoLegal y sus mensajes), la regla de contraseña y de mayoría de edad de US-CU02 (CrearUsuarioRequest / UsuarioServiceImpl), BCrypt y el login actual (AuthController, POST /api/publico/auth/login). Lo usan FO-CU02 (#202, crear hilos y responder) y FO-CU03 (#203, suspender cuentas USUARIO_FORO).`

### Precondiciones
1. `Existen en usuarios las columnas de la V16: acepta_terminos_en, consentimiento_datos_en y acepta_reglas_foro_en.`
2. `Existen ModalDocumentoLegal (con los textos de Términos, LOPDP y Reglas del Foro) y el login de AuthController.`
3. `La V19 deja identificacion y genero como NULL en usuarios (fecha_nacimiento sigue NOT NULL porque sí se pide).`

### Postcondiciones
1. `Se crea un registro en usuarios con rol = USUARIO_FORO, activo = true, requiere_cambio_clave = false, la contraseña con BCrypt, identificacion, genero y telefono en NULL, y las 3 fechas de aceptación legal (acepta_terminos_en, consentimiento_datos_en, acepta_reglas_foro_en) con la fecha y hora del registro.`
2. `El ciudadano puede iniciar sesión en /login; como las 3 fechas legales ya están guardadas y requiere_cambio_clave es false, el login no le pide aceptación legal ni cambio de clave y lo lleva directo a /foro.`
3. `Existen las tablas foro_hilos y foro_mensajes en MariaDB (V19).`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Visitante** pulsa **"`Crear cuenta para el Foro`"** desde `/login` o desde el enlace **"`Foro`"** del menú.
2. El **Sistema** despliega el formulario `/foro/registro` con los campos en este orden:
   - `Nombre completo` (`nombreCompleto`: texto, obligatorio, máx. 120 caracteres).
   - `Correo electrónico` (`correo`: obligatorio, formato de correo, máx. 180 caracteres).
   - `Fecha de nacimiento` (`fechaNacimiento`: fecha, obligatoria, anterior a hoy).
   - `Contraseña` (`password`: obligatoria, mín. 12 caracteres con al menos una mayúscula, una minúscula y un número).
   - `Confirmar contraseña` (`confirmarPassword`: obligatoria, igual a la contraseña).
   - Las 3 casillas legales, **sin marcar**, cada una con su enlace de lectura en `ModalDocumentoLegal`: *"Acepto los Términos y Condiciones"* (`aceptaTerminos`), *"Autorizo el tratamiento de mis datos personales (LOPDP)"* (`consentimientoDatos`) y *"Acepto las Reglas de participación del Foro"* (`aceptaReglasForo`).
3. El **Visitante** completa los datos, lee los documentos que desee y marca las 3 casillas.
4. El **Visitante** pulsa **"`Crear cuenta`"**.
5. El **Sistema** valida los campos y envía `POST /api/publico/foro/registro`. El cuerpo **nunca** trae el rol: el servidor asigna siempre `USUARIO_FORO`.
6. El **Sistema** comprueba que el Visitante es mayor de 18 años, que la contraseña y su confirmación coinciden y que el correo no está registrado.
7. El **Sistema** guarda el usuario con la contraseña en BCrypt, `activo = true`, `requiereCambioClave = false` y las 3 fechas de aceptación legal, y responde `201 Created` con los datos públicos de la cuenta (sin contraseña ni hash).
8. El **Sistema** lleva al Visitante a `/login` y muestra la notificación *"Tu cuenta fue creada. Ya puedes iniciar sesión."*.
9. El **Usuario del Foro** inicia sesión con su correo y contraseña y el **Sistema** lo lleva a `/foro`.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **A-2a. El Visitante ya tiene una sesión iniciada:**
  - **Comportamiento:** El Sistema no muestra el formulario y lo redirige a su panel (`/foro` para `USUARIO_FORO`, el panel de su rol para los demás).
* **A-2b. El Visitante abre un documento legal:**
  - **Comportamiento:** El Sistema muestra el texto completo en `ModalDocumentoLegal` sin perder los datos escritos; leerlo **no** marca la casilla.
* **A-5a. Campos vacíos o con formato inválido (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema rechaza la petición (`GlobalExceptionHandler`, `ProblemDetail` con error por campo) y muestra cada error junto a su campo, sin borrar los demás datos. Mensajes exactos (los mismos de `CrearUsuarioRequest`):
    - `nombreCompleto` vacío: *"El nombre completo es obligatorio"*
    - `nombreCompleto` largo: *"El nombre completo admite hasta 120 caracteres"*
    - `correo` vacío: *"El correo es obligatorio"*
    - `correo` mal escrito: *"Formato de correo inválido"*
    - `correo` largo: *"El correo admite hasta 180 caracteres"*
    - `fechaNacimiento` vacía: *"La fecha de nacimiento es obligatoria"*
    - `fechaNacimiento` hoy o futura: *"La fecha de nacimiento debe ser anterior a hoy"*
    - `password` vacía: *"La contraseña es obligatoria"*
    - `password` débil: *"La contraseña debe tener al menos 12 caracteres, incluyendo al menos una mayúscula, una minúscula y un número"*
    - `confirmarPassword` vacía: *"La confirmación de la contraseña es obligatoria"*
* **A-5b. Falta marcar una casilla legal (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema no crea la cuenta y muestra el error junto a la casilla sin marcar. Mensajes exactos (los mismos de `AceptarTerminosLegalesRequest`):
    - `aceptaTerminos`: *"Debe aceptar los Términos y Condiciones"*
    - `consentimientoDatos`: *"Debe autorizar el tratamiento de datos personales bajo los términos de la LOPDP"*
    - `aceptaReglasForo`: *"Debe aceptar las Reglas de participación del Foro"*
* **A-6a. El Visitante es menor de 18 años (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con el mensaje exacto actual: *"El usuario debe ser mayor de 18 años para ser registrado en la plataforma"*. No se guarda ningún dato.
* **A-6b. La contraseña y su confirmación no coinciden (HTTP 400 Bad Request):**
  - **Comportamiento:** El Sistema lanza `ReglaNegocioException` con el mensaje exacto *"La contraseña y su confirmación no coinciden"*, mostrado junto a `Confirmar contraseña`.
* **A-6c. El correo ya está registrado (HTTP 409 Conflict):**
  - **Condición:** Existe una cuenta con ese correo, de cualquier rol (la collation `utf8mb4_unicode_ci` no distingue mayúsculas).
  - **Comportamiento:** El Sistema lanza `ConflictoException` con el mensaje exacto actual: *"Ya existe un usuario registrado con el correo electrónico ingresado"*; el formulario conserva los datos.
* **A-7a. Dos registros simultáneos con el mismo correo (HTTP 409 Conflict):**
  - **Condición:** Ambos pasan la comprobación del paso 6 y la restricción `uk_usuarios_correo` rechaza la segunda inserción.
  - **Comportamiento:** El Sistema convierte la `DataIntegrityViolationException` (persistiendo con `saveAndFlush`) en `ConflictoException` con el mismo mensaje de A-6c; nunca quedan dos cuentas con el mismo correo.
* **G-1. Permisos del rol USUARIO_FORO:**
  - **Puede:** usar todas las rutas públicas (`/api/publico/**`), las rutas autenticadas del foro (`/api/foro/**`, FO-CU02) y `PUT /api/usuarios/cambiar-clave`.
  - **No puede (HTTP 403 Forbidden):** `POST /api/usuarios`, `/api/comunidad/**`, `/api/comunidades/mi-comunidad/**`, `/api/bodega/**`, `/api/actividades-ancestrales/**`, `/api/msp/**` (incluido `/api/msp/foro/**`) ni `/api/solicitudes-comunidad/**`.
* **Regla de negocio:** El `USUARIO_FORO` es una cuenta ciudadana individual: no pertenece a ninguna comunidad, no suma puntos ni aparece en el ranking y no puede pedir otro rol desde el registro. Su cuenta solo la puede suspender el Técnico MSP (FO-CU03); con la cuenta inactiva el login la rechaza como a cualquier otra.
* **Regla de negocio (cuenta del foro y comunidad):** La cuenta `USUARIO_FORO` nunca se convierte en `RESPONSABLE_COMUNIDAD`. Si el ciudadano quiere fundar una comunidad, envía la solicitud de comunidad (US-CU04) con **otro correo**: si usa el de su cuenta del foro, la solicitud responde `409` con el mensaje actual *"Ya existe una cuenta registrada con el correo electrónico indicado"*. Al aprobarse, el sistema crea una cuenta nueva de Responsable (US-CU06) y la cuenta del foro sigue activa con sus hilos y mensajes; ambas son independientes. El Responsable también puede participar en el foro con su propia cuenta. Convertir la cuenta del foro en Responsable conservando su historial queda para V3.

---

## 4. Análisis de Robustez y Diseño Técnico
### 4.1. Frontend (`frontend/src/features/foro/`, `features/auth/`, `api/` y `pages/`)
- `frontend/src/features/auth/authApi.ts` y `frontend/src/api/sesion.ts`: agregar `'USUARIO_FORO'` a `Rol` / `RolUsuario`, a `esRolValido` y a `PANEL_POR_ROL` (`USUARIO_FORO: '/foro'`).
- `frontend/src/features/foro/`: `foroAuthApi.ts` (`registrarUsuarioForo` con `apiPost('/publico/foro/registro', ...)`) y `RegistroForoForm.tsx` con los campos `nombreCompleto`, `correo`, `fechaNacimiento`, `password`, `confirmarPassword` y las 3 casillas legales sin marcar por defecto reutilizando `ModalDocumentoLegal` de `US-CU08` (`components/`).
- `frontend/src/pages/RegistroForoPage.tsx` (ruta `/foro/registro` en `App.tsx` dentro de `RUTAS_PUBLICAS`), enlace **"Crear cuenta para el Foro"** desde `LoginPage.tsx` y enlace **"Foro"** en `Layout.tsx`.
### 4.2. Backend
- Enum `Rol`: agregar `USUARIO_FORO`.
- `SecurityConfig.java`: `/api/publico/**` ya es `permitAll()` (no requiere agregar `/api/publico/foro/registro`); proteger `/api/foro/**` con `.authenticated()` y `/api/msp/foro/**` con `.hasRole(TECNICO_MSP)`. `PUT /api/usuarios/cambiar-clave` ya está permitido para usuarios autenticados.
- `ForoAuthController.java` (`@RequestMapping("/api/publico/foro")`, `@Tag` y `@Operation`): `POST /api/publico/foro/registro` que responde `201 Created`.
- `ForoRegistroService.java` (interfaz con Javadoc) y `ForoRegistroServiceImpl.java` (`@Transactional`, `Clock` para validar mayoría de 18 años y registrar fechas legales, `PasswordEncoder`, `saveAndFlush` capturando `DataIntegrityViolationException` -> `ConflictoException`).
- DTOs `record`: `RegistrarUsuarioForoRequest` (`nombreCompleto`, `correo`, `fechaNacimiento`, `password`, `confirmarPassword`, `aceptaTerminos`, `consentimientoDatos`, `aceptaReglasForo` reutilizando las validaciones y mensajes exactos de `CrearUsuarioRequest` y `AceptarTerminosLegalesRequest`) y reutilización de `UsuarioDetalleResponse` (sin contraseña ni hash).
### 4.3. Base de Datos
- **Migración Flyway:** `V19__crear_foro_comunitario.sql`:
  - Modificar `usuarios` dejando `NULL` únicamente `identificacion` y `genero` (`fecha_nacimiento` sigue `NOT NULL` porque se pide en el registro), sin valor por defecto en `identificacion` para no chocar con su `UNIQUE`.
  - Agregar en `usuarios` las columnas de auditoría de suspensión requeridas por `FO-CU03` (`#203`): `suspendido_por_id` (`BIGINT NULL`, FK a `usuarios`), `suspendido_en` (`DATETIME NULL`) y `motivo_suspension` (`VARCHAR(300) NULL`).
  - Tablas `foro_hilos` (`id`, `autor_id` FK `usuarios`, `titulo`, `contenido`, `categoria`, `oculto`, `motivo_ocultacion`, `moderado_por_id` FK `usuarios`, `moderado_en`, `creado_en`, `actualizado_en`) y `foro_mensajes` (`id`, `hilo_id` FK `foro_hilos`, `autor_id` FK `usuarios`, `contenido`, `es_nota_oficial_msp`, `oculto`, `motivo_ocultacion`, `moderado_por_id` FK `usuarios`, `moderado_en`, `creado_en`).
### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad / Responsabilidad):**
  - Contraseña con BCrypt (`SecurityConfig.passwordEncoder`); el rol `USUARIO_FORO` lo asigna siempre el servidor y nunca se lee del cuerpo; la respuesta es un `record` sin contraseña ni hash; 403 en todas las rutas de comunidad, bodega, actividades ancestrales, solicitudes y MSP (G-1); las 3 aceptaciones legales quedan con fecha y hora para auditoría LOPDP; solo se registran mayores de 18 años y no se piden cédula, género ni teléfono (minimización de datos); las cuentas inactivas no pueden iniciar sesión.
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Validación en cliente y servidor con los mensajes exactos de la Sec. 3 junto a cada campo, sin borrar los datos escritos; casillas legales sin marcar por defecto y documentos legibles en modal antes de aceptar; cada campo con `<label>`; uso completo con teclado; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - Registro en un método `@Transactional`; restricción `UNIQUE (correo)` como segunda barrera ante registros simultáneos (A-7a, `saveAndFlush`); errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
- [x] **Mantenibilidad (Reusabilidad / Modificabilidad):**
  - Reutiliza la regla y los mensajes de contraseña y mayoría de edad de US-CU02, los mensajes de `AceptarTerminosLegalesRequest` y `ModalDocumentoLegal` de US-CU08 y el login existente (sin lógica nueva de tokens); Javadoc en el método de service que registra al `USUARIO_FORO`; sin comentarios obvios ni código muerto.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)
- [ ] **CA-01:** Un visitante se registra como `USUARIO_FORO` aceptando las 3 casillas legales e inicia sesión correctamente.
- [ ] **CA-02:** Correo duplicado responde `409`; sin aceptar las 3 casillas responde `400`.
- [ ] **CA-03:** `USUARIO_FORO` recibe `403` en `/api/bodega/**`, `/api/comunidad/**` y `/api/msp/**`.
- [ ] **Pruebas:** `ForoRegistroServiceTest`, `SeguridadForoTest` (403 en rutas restringidas), Testcontainers sobre `V19`, `RegistroForoForm.test.tsx` (Vitest + MSW).
