# Guía de ejecución local para evaluadores — Hampi Muyu (Versión 2)

Manual paso a paso para levantar, verificar y evaluar **Hampi Muyu — Huertos Medicinales Comunitarios (Versión 2)** en entorno local mediante **Docker Compose**, sin necesidad de instalar Java, Maven, Node.js ni MariaDB en el equipo evaluador. Incluye la verificación desde computadora y desde dispositivos móviles o tabletas conectados a la misma red Wi-Fi local.

Relacionados: [README principal](../../../README.md) · [Primeros pasos (desarrolladores)](../../primeros-pasos.md) · [Casos de uso V2](../requisitos/casos-de-uso-v2.md) · [Requisitos de calidad (RNF)](../requisitos/requisitos-calidad-rnf.md)

---

## 1. Arquitectura desplegada en Docker local

El archivo `docker-compose.yml` levanta tres contenedores conectados en una red interna aislada y dos volúmenes persistentes:

| Servicio | Tecnología | Puerto en tu equipo | Función |
|---|---|---|---|
| `db` | MariaDB 11.4 | `3306` (`DB_PORT`) | Base de datos relacional (volumen `db-data`). |
| `api` | Spring Boot 4.1 (Java 21) + Flyway (`V1`–`V20`) | `8080` (`API_PORT`) | API REST, seguridad JWT, migraciones automáticas, carga inicial de fotos y semillas `dev` (volumen `fotos-data`). |
| `web` | React 19 + Nginx 1.28 | `5173` (`WEB_PORT`) | Interfaz web estática y proxy inverso de `/api/` hacia `api:8080`. |

> **Nota sobre correos electrónicos (SMTP):** el sistema está preparado para funcionar sin servidor SMTP local. Si el evaluador aprueba o rechaza una solicitud de creación de comunidad, el flujo se completa con normalidad en la aplicación y el intento de envío de correo queda registrado en los logs del servicio `api`.

---

## 2. Prerrequisitos mínimos

Para evaluar el producto en Docker local únicamente se requiere:

| Herramienta | Requisito | Cómo comprobarlo |
|---|---|---|
| **Git** | Versión reciente | `git --version` |
| **Docker Desktop** | Reciente (en Windows requiere **WSL 2** y virtualización activada en BIOS) | `docker --version` y `docker compose version` |
| **Navegador web** | Chrome, Edge, Firefox o Safari actualizado (**no requiere WebGL**) | — |

### Comprobación previa en Windows (PowerShell)

1. Abre **Docker Desktop** desde el menú Inicio y espera a que el ícono de la ballena en la barra de tareas muestre estado **Engine running**.
2. Abre una terminal de **PowerShell** y verifica:

```powershell
git --version
docker --version
docker compose version
```

> Si estás en Windows y vas a clonar el repositorio por primera vez, se recomienda activar rutas largas en Git y clonar en una ruta corta **fuera de OneDrive** (por ejemplo `C:\eval\`):
> ```powershell
> git config --global core.longpaths true
> ```

---

## 3. Descarga del repositorio y configuración del archivo `.env`

### 3.1 Clonar el repositorio

En **Windows (PowerShell)**:

```powershell
mkdir C:\eval -Force
cd C:\eval
git clone https://github.com/DanMeraDev/huertos-medicinales.git
cd huertos-medicinales
```

En **macOS / Linux (Bash/Zsh)**:

```bash
git clone https://github.com/DanMeraDev/huertos-medicinales.git
cd huertos-medicinales
```

### 3.2 Seleccionar la versión a evaluar

Para la prueba previa durante el cierre de C4 (estado actual del repositorio):

```powershell
git checkout develop
git pull origin develop
```

> **Pendiente por redacción hasta que:**
> - Se fusione `develop` hacia `main` (`release: version 2.0`, `#209`).
> - Se cree y publique el tag oficial **`v2.0`** en GitHub (para actualizar este paso a `git checkout v2.0` y documentar cómo comparar contra el tag `v1.0`).

### 3.3 Crear el archivo `.env`

Copia la plantilla `.env.example` en la raíz del proyecto **sin modificar el archivo original**:

En **Windows (PowerShell)**:

```powershell
Copy-Item .env.example .env
```

En **macOS / Linux**:

```bash
cp .env.example .env
```

Los valores por defecto de `.env.example` ya vienen listos para levantar todo en local con el perfil `dev` (que carga los datos iniciales de prueba):

| Variable | Valor por defecto | Propósito |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Activa el perfil de demostración/desarrollo con usuarios y datos semilla. |
| `DB_NAME` / `DB_USER` / `DB_PASSWORD` | `huertos` / `huertos` / `huertos` | Credenciales de MariaDB (se aplican la primera vez que se crea el volumen `db-data`). |
| `DB_ROOT_PASSWORD` | `root` | Contraseña `root` del contenedor MariaDB. |
| `DB_PORT` | `3306` | Puerto expuesto de MariaDB en el equipo anfitrión. |
| `API_PORT` | `8080` | Puerto expuesto del backend Spring Boot. |
| `WEB_PORT` | `5173` | Puerto expuesto del frontend servido por Nginx. |
| `JWT_SECRET` | `clave-de-desarrollo-solo-para-uso-local` | Clave de firma JWT (mínimo 32 caracteres). |
| `FRONTEND_URL` | `http://localhost:5173` | URL incluida en correos generados por el sistema. |

> **Importante:** si alguno de los puertos `3306`, `8080` o `5173` está ocupado en tu equipo, puedes cambiar `DB_PORT`, `API_PORT` o `WEB_PORT` en `.env` antes de levantar los contenedores.

---

## 4. Levantamiento paso a paso en Docker local

### 4.1 Arranque limpio desde cero

Si es la primera ejecución (o si quieres reiniciar por completo la base de datos y los archivos locales), ejecuta desde la **raíz del repositorio**:

```powershell
docker compose down -v
docker compose up -d --build
```

> La primera compilación puede tardar entre **2 y 6 minutos**, ya que descarga las imágenes base (`mariadb:11.4`, `eclipse-temurin:21`, `node:22-alpine`, `nginx:1.28-alpine`), compila el backend con Maven y genera el bundle del frontend con Vite. Las ejecuciones posteriores tardan solo unos segundos.

### 4.2 Verificar el estado de los contenedores

```powershell
docker compose ps
```

Debes observar los 3 servicios en ejecución (`db`, `api` y `web`), con `db` en estado **`healthy`**.

> **Pendiente por redacción hasta que:**
> - Se fusione el **PR #244** (`#205` / `RNF-02`), momento en el cual `docker compose ps` mostrará también a **`api` en estado `healthy`** (via `/actuator/health`) antes de que arranque `web`, y se podrá incluir la verificación de las 3 cabeceras HTTP de seguridad con `curl -I http://localhost:5173/` y `curl -I http://localhost:5173/api/ping`.

### 4.3 Verificar logs de migraciones Flyway y arranque del API

```powershell
docker compose logs -f api
```

Espera hasta ver las líneas de confirmación:
1. Flyway aplicando las migraciones hasta la versión más reciente (`Successfully applied ... migrations to schema ...`).
2. `Started HuertosApiApplication in ... seconds`.

Pulsa `Ctrl + C` para salir de la vista de logs sin detener los contenedores.

### 4.4 Comprobación rápida de conectividad

Abre en el navegador o consulta desde la terminal las siguientes direcciones:

| Servicio | URL | Resultado esperado |
|---|---|---|
| **Aplicación web (Front)** | http://localhost:5173 | Carga la portada de Hampi Muyu y el pie legal. |
| **Ping de arquitectura** | http://localhost:8080/api/ping | JSON HTTP `200` con `"estado": "ok"` y la versión de MariaDB (`11.4...`). |
| **Ping a través de Nginx** | http://localhost:5173/api/ping | Mismo JSON HTTP `200`, confirmando el proxy `/api/` de Nginx. |
| **Salud (Actuator)** | http://localhost:8080/actuator/health | JSON HTTP `200` con `"status": "UP"`. |
| **Documentación OpenAPI (Swagger)** | http://localhost:8080/swagger-ui.html | Interfaz interactiva de todos los endpoints REST (activa en perfil `dev`). |

En PowerShell puedes comprobar el ping y la salud directamente con:

```powershell
Invoke-RestMethod http://localhost:5173/api/ping
Invoke-RestMethod http://localhost:8080/actuator/health
```

---

## 5. Credenciales de prueba de los 5 perfiles

Con `SPRING_PROFILES_ACTIVE=dev` (valor por defecto en `.env.example`), al arrancar el backend (`SeedUsuariosDevRunner`) quedan listas las siguientes cuentas:

| # | Perfil / Rol | Correo electrónico | Contraseña | Acceso inicial tras login |
|---|---|---|---|---|
| 1 | **Visitante** (sin cuenta) | *(No requiere inicio de sesión)* | — | Navegación directa en http://localhost:5173 |
| 2 | **Usuario del Foro (`USUARIO_FORO`)** | *Crear en vivo en `/foro/registro`* *(ver nota abajo)* | *Elegida al registrarse (mín. 12 caracteres, mayúscula, minúscula y número)* | `/foro` |
| 3 | **Responsable de Comunidad (`RESPONSABLE_COMUNIDAD`)** | `responsable.comunidad@huertos.gob.ec` | `Pruebas123!` | `/aceptacion-legal` → `/mi-comunidad` |
| 4 | **Técnico MSP (`TECNICO_MSP`)** | `tecnico.msp@huertos.gob.ec` | `Pruebas123!` | `/aceptacion-legal` → `/solicitudes` |
| 5 | **Técnico SIS (`TECNICO_SIS`)** | `tecnico.sis@huertos.gob.ec` | `Pruebas123!` | `/aceptacion-legal` → `/usuarios/nuevo` |

> **Nota sobre aceptación legal (`US-CU08`):** en el estado actual de `develop`, al iniciar sesión por primera vez con cualquiera de las cuentas semilla (`RESPONSABLE_COMUNIDAD`, `TECNICO_MSP` o `TECNICO_SIS`), el sistema redirige primero a `/aceptacion-legal` para marcar las 3 casillas legales obligatorias (Términos y Condiciones, LOPDP y Reglas del Foro). Una vez aceptadas, los ingresos posteriores llevan directo al panel del rol.

> **Pendiente por redacción hasta que:**
> - Se implemente y fusione la semilla enriquecida de datos demo de **`#208` (`TAREA-06`)**, que incluirá:
>   1. Cuenta precargada de **`USUARIO_FORO`** (correo y contraseña fijos en esta tabla).
>   2. **5 comunidades reales** en distintas provincias del Ecuador (Pichincha, Imbabura, Chimborazo, Azuay y Loja) con sus respectivos responsables, coordenadas reales, subhuertos, siembras en distintos estados, fotos locales reales y enlaces de YouTube en galería (`HR-CU09`), bodega poblada (semillas, herramientas y abonos) y **4 hilos realistas en el Foro Comunitario**.
>   3. Confirmar si las cuentas demo precargadas ya traerán las aceptaciones legales registradas o si se mantiene una cuenta pendiente para demostrar `US-CU08`.

---

## 6. Recorrido funcional sugerido por perfil (Versión 2)

Para evaluar las funcionalidades de la Versión 2 sin omitir ningún módulo:

### Perfil 1 — Visitante (sin iniciar sesión)
1. **Inicio y pie legal (`US-CU08`):** abrir http://localhost:5173 y verificar los enlaces del pie de página (*Referencias*, *Términos y Condiciones*, *Protección de Datos (LOPDP)* y *Reglas del Foro*).
2. **Mapa interactivo del Ecuador y galería (`CM-CU09`, `HR-CU09`, cierre `DEF-31`):** ir a `/comunidades`, comprobar los marcadores en el mapa Leaflet (**sin WebGL**), probar filtros por provincia/tipo y abrir la ficha comunitaria + visor de galería.
3. **Catálogo de plantas, fuentes APA y referencias (`CP-CU09`):** abrir `/catalogo-plantas`, ingresar a una ficha técnica (verificar cita bibliográfica del MSP y aviso médico preventivo) y revisar `/referencias`.
4. **Saberes ancestrales y calendario lunar:** explorar `/saberes-ancestrales` y `/calendario-lunar` comprobando la cita oficial del MSP y la de Meeus (1998).
5. **Ranking normalizado (`GM-CU07`):** abrir `/ranking/comunidades`, verificar la nota de fórmula (`puntosComunidad / max(1, miembrosActivos)`) y probar los filtros por tipo y diseño de huerto.
6. **Foro comunitario en lectura pública (`FO-CU02`):** abrir `/foro`, probar buscador, filtro por categoría y paginación; intentar pulsar *Nueva consulta* y confirmar el aviso con enlaces a `/login` y `/foro/registro`.
7. **Solicitud de comunidad (`US-CU04` / `US-CU08`):** abrir `/solicitar-comunidad` y verificar las 3 casillas legales obligatorias.

### Perfil 2 — Usuario del Foro (`USUARIO_FORO`)
1. Desde `/login` pulsar **"Crear cuenta para el Foro"** (`/foro/registro`).
2. Comprobar validaciones (menor de 18 años, contraseña débil, casillas sin marcar, lectura de documentos en modal sin perder los datos escritos).
3. Completar un registro válido (`FO-CU01`), confirmar la redirección a `/login` con la notificación de éxito e iniciar sesión comprobando el ingreso directo a `/foro`.
4. Crear un hilo y publicar una respuesta (`FO-CU02`); verificar que una palabra prohibida responde `400` sin guardar y que el panel de usuario (*Mi Panel*) **no** muestra rutas administrativas ni de comunidad (`403` en rutas privadas).

### Perfil 3 — Responsable de Comunidad (`RESPONSABLE_COMUNIDAD`)
1. Iniciar sesión con `responsable.comunidad@huertos.gob.ec` / `Pruebas123!` y completar `/aceptacion-legal` si aparece.
2. **Galería multimedia 1–10 (`HR-CU09`):** abrir *Mi Panel → Configurar Huerto* (`/huerto/configuracion?seccion=multimedia`), subir una foto local (JPG/PNG/WEBP ≤ 5 MB), agregar un enlace válido de YouTube, probar el visor con flechas del teclado (`ArrowLeft`/`ArrowRight`) y eliminar con confirmación.
3. **Siembras y estados del cultivo (`HR-CU10`):** abrir *Mi Panel → Siembras del Huerto* (`/huerto/siembras`), filtrar por estado y actualizar el estado de una siembra (comprobar que `PERDIDO` exige causa de pérdida).
4. **Bodega 3 pestañas (`BO-CU04`–`BO-CU08`, `BO-CU10`):** abrir *Mi Panel → Bodega* (`/bodega/inventario`), verificar las pestañas *Material Vegetal*, *Herramientas* y *Abonos*, registrar un ingreso y realizar una reducción con motivo.
5. **Checklist educativo sin bloqueo (`SA-CU11`):** abrir *Mi Panel → Saberes del Huerto* (`/actividades-ancestrales/nueva`), seleccionar un saber ancestral y comprobar que el checklist permite marcar pasos sin bloquear el envío.

### Perfil 4 — Técnico MSP (`TECNICO_MSP`)
1. Iniciar sesión con `tecnico.msp@huertos.gob.ec` / `Pruebas123!`.
2. **Revisión de actividades y checklist (`SA-CU06` / `SA-CU11`):** abrir *Mi Panel → Revisión Actividades* (`/msp/revision-actividades`) y pulsar *Auditar Evidencia* para revisar fotografía, bitácora y pasos MSP.
3. **Catálogo de plantas y fuentes (`CP-CU05` / `CP-CU09`):** abrir *Mi Panel → Nueva Planta* (`/admin/plantas/nueva`) y verificar la obligatoriedad de la fuente de información.
4. **Bodega en solo lectura (`BO-CU05` / `BO-CU08`):** consultar `/bodega/inventario` verificando acceso de lectura sin botones de ingreso/baja.
5. **Moderación del Foro (`FO-CU03`):**

> **Pendiente por redacción hasta que:**
> - Se fusione el **PR #238** (`FO-CU03` frontend de moderación MSP), para dejar documentado el paso a paso definitivo de:
>   - *Mi Panel → Moderación del Foro* (`/msp/foro-moderacion`) con filtros *Todas / Visibles / Ocultas* y auditoría.
>   - Casilla *"Publicar como Nota Oficial MSP"*, botón *"Ocultar"* y botón *"Suspender usuario del foro"* en `/foro/:id` (visibles únicamente para `TECNICO_MSP`).

### Perfil 5 — Técnico SIS (`TECNICO_SIS`)
1. Iniciar sesión con `tecnico.sis@huertos.gob.ec` / `Pruebas123!`.
2. Verificar la creación de cuentas en *Mi Panel → Crear Usuario* (`/usuarios/nuevo`) y la participación autenticada en `/foro`.

---

## 7. Prueba desde celular o tablet en la misma red Wi-Fi local

Para verificar la adaptabilidad real en dispositivos móviles y tabletas (`360px` a `1920px`) sin desplegar en un servidor externo:

### Paso 1 — Confirmar misma red Wi-Fi
Conecta la computadora donde corre Docker y el celular/tablet a la **misma red Wi-Fi**. En Windows, asegúrate de que el perfil de red esté en **Red privada** (*Configuración → Red e Internet → Wi-Fi → Propiedades → Perfil de red: Privada*).

### Paso 2 — Obtener la dirección IP local de la computadora

En **Windows (PowerShell)**:

```powershell
ipconfig
```

Busca el adaptador **Adaptador de LAN inalámbrica Wi-Fi** y anota el valor de **Dirección IPv4** (por ejemplo `192.168.1.25`).

En **macOS / Linux**:

```bash
hostname -I
```
*(En macOS también puedes usar `ipconfig getifaddr en0`).*

### Paso 3 — Permitir el puerto `5173` en el Firewall de Windows (solo si el celular no carga la página)

Abre PowerShell **como administrador** y crea una regla temporal para el puerto `5173` (o el `WEB_PORT` configurado en `.env`):

```powershell
New-NetFirewallRule -DisplayName "Hampi Muyu Evaluacion 5173" -Direction Inbound -Protocol TCP -LocalPort 5173 -Action Allow -Profile Private
```

Al terminar la evaluación puedes eliminar la regla con:

```powershell
Remove-NetFirewallRule -DisplayName "Hampi Muyu Evaluacion 5173"
```

### Paso 4 — Abrir la aplicación en el celular o tablet

En el navegador del celular o tablet (Chrome o Safari), ingresa:

```text
http://<IP_LOCAL>:5173
```

Ejemplo: `http://192.168.1.25:5173`.

Comprueba en vista móvil:
- Encabezado sin desborde horizontal, menú hamburguesa (`☰`) y pie legal con `BottomSheet` para leer Términos, LOPDP y Reglas del Foro.
- Mapa interactivo de Ecuador (`/comunidades`) y visor de galería funcionando sin WebGL.
- Fichas de plantas, rankings y foro legibles sin cortes.

> **Pendiente por redacción hasta que:**
> - Se habilite en `docker-compose.yml` la variable `CORS_ORIGINS` (o `proxy_set_header Host $http_host;` en `frontend/nginx.conf`) dentro de **`#208` / `#205`**, porque actualmente `docker-compose.yml` fija `CORS_ORIGINS: http://localhost:${WEB_PORT:-5173}`. Mientras no se parametrice, desde `http://<IP_LOCAL>:5173` en celular funcionan todas las vistas públicas de lectura (`GET`), pero peticiones con escritura (`POST`/`PUT`/`PATCH` como iniciar sesión desde el celular) pueden ser rechazadas con `403 Invalid CORS request` si el origen del navegador no coincide con `CORS_ORIGINS`.

---

## 8. Persistencia de datos, reinicio limpio y apagado

### Verificar persistencia del volumen de fotos y base de datos

```powershell
docker compose down
docker compose up -d
```

Al volver a abrir http://localhost:5173, los usuarios creados, las fotografías subidas (`fotos-data`) y los registros de MariaDB (`db-data`) **se conservan**.

### Reiniciar completamente desde cero (borra datos locales)

```powershell
docker compose down -v
docker compose up -d --build
```

### Detener los contenedores al finalizar la evaluación

```powershell
docker compose stop
```

O eliminar contenedores conservando volúmenes:

```powershell
docker compose down
```

---

## 9. Verificación opcional de pruebas automatizadas y cobertura

Si el evaluador dispone de **JDK 21** y **Node.js 22 LTS** y desea ejecutar las suites automatizadas localmente (además de revisar el CI verde en GitHub Actions):

### Backend (JUnit 5 + Mockito + Testcontainers + JaCoCo)

Con **Docker Desktop abierto**:

```powershell
cd backend
.\mvnw.cmd verify
```

El reporte de cobertura JaCoCo queda generado en `backend/target/site/jacoco/index.html`.

### Frontend (Oxlint + Vitest + MSW + Build TypeScript/Vite)

```powershell
cd frontend
npm install
npm run lint
npm run test:run
npm run coverage
npm run build
```

> **Pendiente por redacción hasta que:**
> - Se fusione **`#206` (`RNF-03`, incluido PR #243)**, para indicar los porcentajes finales reales de cobertura verificados en CI (`JaCoCo ≥ 80 %` y `Vitest ≥ 75 %`) y confirmar `0 warnings` en `npm run lint`.

---

## 10. Solución de problemas frecuentes

| Síntoma / Error | Causa probable | Solución |
|---|---|---|
| `open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified` | Docker Desktop está cerrado o aún iniciando. | Abre Docker Desktop y espera a que el estado sea *Engine running* antes de ejecutar `docker compose`. |
| `WSL 2 installation is incomplete` o `Virtualization support not detected` | WSL 2 desactualizado o virtualización apagada en BIOS. | Ejecuta `wsl --update` como administrador y reinicia; si persiste, habilita *Intel VT-x* o *AMD-V/SVM* en BIOS. |
| `Ports are not available` / `port is already allocated` (`3306`, `8080` o `5173`) | Otro servicio (XAMPP, MySQL local u otro contenedor) ocupa el puerto. | Revisa el proceso con `netstat -ano \| findstr :3306` (o `:8080`/`:5173`) y detenlo, o cambia `DB_PORT` / `API_PORT` / `WEB_PORT` en `.env`. |
| `Access denied for user 'huertos'` o `Unknown database 'huertos'` | Se cambió `.env` después de crear el volumen `db-data`, o responde un MySQL local en el `3306`. | Verifica si hay un MySQL local en el `3306`; si es Docker, ejecuta `docker compose down -v` y `docker compose up -d --build`. |
| Error de Flyway (`checksum mismatch` o `resolved migration not applied`) | Base local creada con una versión anterior del repositorio. | Recrea la base desde cero: `docker compose down -v` seguido de `docker compose up -d --build`. |
| El celular no carga `http://<IP_LOCAL>:5173` | Red distinta, perfil de red *Pública* o Firewall bloqueando el puerto `5173`. | Verifica que ambos dispositivos usen el mismo Wi-Fi, cambia el perfil a *Privada* y aplica la regla del Paso 3 de la Sección 7. |
| `Filename too long` al clonar en Windows | Límite de rutas largas de Windows. | Ejecuta `git config --global core.longpaths true` y clona en una ruta corta (`C:\eval\huertos-medicinales`). |

---

## 11. Resumen de secciones pendientes antes del release final `v2.0`

**Pendiente por redacción hasta que:**
- [ ] Se fusione **PR #238 (`FO-CU03` frontend)** → completar el paso a paso de moderación MSP en la Sección 6 (Perfil 4).
- [ ] Se fusione **PR #244 (`#205` / `RNF-02`)** → actualizar la Sección 4.2/4.4 con `api` en estado `healthy` y la verificación `curl -I` de las 3 cabeceras HTTP de seguridad en `/` y `/api/ping`.
- [ ] Se implemente y fusione la **semilla demo enriquecida de `#208`** (5 comunidades reales en Pichincha, Imbabura, Chimborazo, Azuay y Loja, cuenta precargada `USUARIO_FORO`, fotos locales de huertos + YouTube, bodega, siembras y 4 hilos de foro) → actualizar la tabla de credenciales y datos esperados en la Sección 5 y Sección 6.
- [ ] Se habilite **`CORS_ORIGINS` configurable** en `docker-compose.yml` (o `Host $http_host` en `nginx.conf`) → completar y validar el inicio de sesión desde celular/tablet en la Sección 7.
- [ ] Se fusione **`#206` (`RNF-03`)** → registrar los umbrales y porcentajes reales de cobertura (`JaCoCo ≥ 80 %`, `Vitest ≥ 75 %`) y `0 warnings` en la Sección 9.
- [ ] Se fusione `develop` → `main` y se cree el **tag `v2.0`** (`#209`) → actualizar la Sección 3.2 a `git checkout v2.0` (con referencia a `v1.0`).
