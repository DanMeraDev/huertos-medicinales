# Guía de ejecución local para evaluadores — Hampi Muyu (Versión 2)

Manual paso a paso para levantar, verificar y evaluar **Hampi Muyu — Huertos Medicinales Comunitarios (Versión 2)** en entorno local mediante **Docker Compose**, sin necesidad de instalar Java, Maven, Node.js ni MariaDB en el equipo evaluador. Incluye las credenciales precargadas de los 5 perfiles, los datos de demostración del Ecuador y la prueba desde dispositivos móviles o tabletas en la misma red Wi-Fi local.

Relacionados: [README principal](../../../README.md) · [Despliegue en AWS (demo pública)](despliegue-aws.md) · [Primeros pasos (desarrolladores)](../../primeros-pasos.md) · [Casos de uso V2](../requisitos/casos-de-uso-v2.md) · [Requisitos de calidad (RNF)](../requisitos/requisitos-calidad-rnf.md)

> **Demo pública en línea (AWS Lightsail + HTTPS):** además del levantamiento reproducible en Docker local detallado en esta guía, el equipo mantiene una instancia pública en <https://hampi-muyu.98-89-184-58.sslip.io> (ver [despliegue-aws.md](despliegue-aws.md)). En la demo pública funcionan las mismas credenciales de la Sección 5 salvo `TECNICO_SIS` (cuya contraseña se rotó por seguridad y se entrega a solicitud); por tratarse de un entorno compartido, **no registres datos personales reales** en esa dirección. Para una evaluación completamente aislada o desde cero, sigue los pasos de Docker local a continuación.

---

## 1. Arquitectura desplegada en Docker local

El archivo `docker-compose.yml` levanta tres contenedores conectados en una red interna aislada y dos volúmenes persistentes:

| Servicio | Tecnología | Puerto en tu equipo | Función |
|---|---|---|---|
| `db` | MariaDB 11.4 | `3306` (`DB_PORT`) | Base de datos relacional con `healthcheck` (volumen `db-data`). |
| `api` | Spring Boot 4.1 (Java 21) + Flyway (`V1`–`V20`) | `8080` (`API_PORT`) | API REST, seguridad JWT, migraciones automáticas, copias de fotos iniciales (`plantas/` y `huertos/`), semillas `dev` y `healthcheck` en `/actuator/health` (volumen `fotos-data`). |
| `web` | React 19 + Nginx 1.28 | `5173` (`WEB_PORT`) | Interfaz web estática, cabeceras HTTP de seguridad y proxy inverso `/api/` → `api:8080` (arranca cuando `api` está `healthy`). |

> **Nota sobre correos electrónicos (SMTP):** el sistema funciona sin servidor SMTP local. Si el evaluador aprueba o rechaza una solicitud de comunidad, el flujo se completa normalmente en la aplicación y el intento de envío de correo queda registrado en los logs del servicio `api`.

---

## 2. Prerrequisitos mínimos

Para evaluar el producto en Docker local únicamente se requiere:

| Herramienta | Requisito | Cómo comprobarlo |
|---|---|---|
| **Git** | Versión reciente | `git --version` |
| **Docker Desktop** | Reciente (en Windows requiere **WSL 2** y virtualización activada en BIOS) | `docker --version` y `docker compose version` |
| **Navegador web** | Chrome, Edge, Firefox o Safari actualizado (**no requiere WebGL**) | — |

### Comprobación previa en Windows (PowerShell)

1. Abre **Docker Desktop** desde el menú Inicio y espera a que el estado sea **Engine running**.
2. Abre una terminal de **PowerShell** y verifica:

```powershell
git --version
docker --version
docker compose version
```

> Si clonas el repositorio en Windows por primera vez, activa rutas largas en Git y clona en una carpeta corta **fuera de OneDrive** (por ejemplo `C:\eval\`):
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

Mientras se completa el cierre de C4 previo al release en `main`:

```powershell
git checkout develop
git pull origin develop
```

> **Pendiente por redacción hasta que:**
> - Se fusione `develop` hacia `main` (`#209`) y se publique el tag oficial **`v2.0`** en GitHub, momento en el cual este paso se actualizará a `git checkout v2.0` (con referencia comparativa al tag `v1.0`).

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

Los valores por defecto de `.env.example` ya vienen listos para levantar todo en local con el perfil `dev` (que pobla automáticamente las 5 comunidades, galería, bodega, siembras y foro):

| Variable | Valor por defecto | Propósito |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Activa el perfil de demostración con cuentas de los 5 perfiles y datos semilla. |
| `DB_NAME` / `DB_USER` / `DB_PASSWORD` | `huertos` / `huertos` / `huertos` | Credenciales de MariaDB (aplican al crear el volumen `db-data`). |
| `DB_ROOT_PASSWORD` | `root` | Contraseña `root` de MariaDB. |
| `DB_PORT` | `3306` | Puerto expuesto de MariaDB. |
| `API_PORT` | `8080` | Puerto expuesto del backend Spring Boot. |
| `WEB_PORT` | `5173` | Puerto expuesto del frontend servido por Nginx. |
| `JWT_SECRET` | `clave-de-desarrollo-solo-para-uso-local` | Clave de firma JWT (mínimo 32 caracteres). |
| `FRONTEND_URL` | `http://localhost:5173` | URL incluida en los correos generados por el sistema. |
| `CORS_ORIGINS` *(opcional)* | `http://localhost:5173` | Orígenes CORS adicionales si se consulta el API directamente en `:8080`. |

> **Importante:** si alguno de los puertos `3306`, `8080` o `5173` está ocupado en tu equipo, cambia `DB_PORT`, `API_PORT` o `WEB_PORT` en `.env` antes de levantar los contenedores.

---

## 4. Levantamiento paso a paso en Docker local

### 4.1 Arranque limpio desde cero

Desde la **raíz del repositorio**, ejecuta:

```powershell
docker compose down -v
docker compose up -d --build
```

> La primera compilación tarda entre **2 y 6 minutos** mientras descarga las imágenes base (`mariadb:11.4`, `eclipse-temurin:21`, `node:22-alpine`, `nginx:1.28-alpine`), compila el backend con Maven y genera el bundle del frontend con Vite. Las ejecuciones posteriores tardan solo unos segundos.

### 4.2 Verificar el estado saludable de los contenedores (`RNF-02`)

```powershell
docker compose ps
```

Debes observar los 3 servicios en ejecución, con **`db` en estado `healthy`** y **`api` en estado `healthy`** (via `/actuator/health`), tras lo cual `web` arranca automáticamente.

### 4.3 Verificar logs de migraciones Flyway y semillas

```powershell
docker compose logs -f api
```

Espera hasta observar:
1. Flyway aplicando las migraciones `V1` a `V20` (`Successfully applied 20 migrations to schema ...`).
2. `Started HuertosApiApplication in ... seconds`.

Pulsa `Ctrl + C` para salir de los logs sin detener los contenedores.

### 4.4 Comprobación rápida de conectividad y cabeceras HTTP de seguridad

| Servicio | URL | Resultado esperado |
|---|---|---|
| **Aplicación web (Front)** | http://localhost:5173 | Portada de Hampi Muyu y pie legal. |
| **Ping de arquitectura** | http://localhost:8080/api/ping | JSON HTTP `200` con `"estado": "ok"` y versión de MariaDB (`11.4...`). |
| **Ping a través de Nginx** | http://localhost:5173/api/ping | Mismo JSON HTTP `200`, confirmando el proxy `/api/`. |
| **Salud (Actuator)** | http://localhost:8080/actuator/health | JSON HTTP `200` con `"status": "UP"`. |
| **Documentación OpenAPI (Swagger)** | http://localhost:8080/swagger-ui.html | Interfaz interactiva de los 31 controladores REST (activa en perfil `dev`). |

En PowerShell puedes comprobar el ping, la salud y las **3 cabeceras HTTP de seguridad** (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y `Referrer-Policy: strict-origin-when-cross-origin`, sin duplicados en `/api/`):

```powershell
Invoke-RestMethod http://localhost:5173/api/ping
Invoke-RestMethod http://localhost:8080/actuator/health
curl.exe -I http://localhost:5173/
curl.exe -I http://localhost:5173/api/ping
```

---

## 5. Credenciales precargadas de los 5 perfiles y datos demo del Ecuador

Con `SPRING_PROFILES_ACTIVE=dev`, al arrancar el backend (`FotosIniciales`, `SeedUsuariosDevRunner` y `SeedDatosDemoDevRunner`) quedan cargadas automáticamente las credenciales de los **5 perfiles** (todas las cuentas precargadas usan la contraseña **`Pruebas123!`** y ya tienen registradas sus aceptaciones legales `US-CU08` para ingresar directo a cada panel):

### 5.1 Credenciales principales de los 5 perfiles

| # | Perfil / Rol | Correo electrónico | Contraseña | Acceso directo tras login |
|---|---|---|---|---|
| 1 | **Visitante** (sin cuenta) | *(No requiere inicio de sesión)* | — | http://localhost:5173 |
| 2 | **Usuario del Foro (`USUARIO_FORO`)** | `ciudadano.foro@huertos.gob.ec` | `Pruebas123!` | `/foro` |
| 3 | **Responsable de Comunidad (`RESPONSABLE_COMUNIDAD`)** | `responsable.comunidad@huertos.gob.ec` | `Pruebas123!` | `/mi-comunidad` *(Pichincha — Comunidad San Pedro de Pruebas)* |
| 4 | **Técnico MSP (`TECNICO_MSP`)** | `tecnico.msp@huertos.gob.ec` | `Pruebas123!` | `/solicitudes` |
| 5 | **Técnico SIS (`TECNICO_SIS`)** | `tecnico.sis@huertos.gob.ec` | `Pruebas123!` | `/usuarios/nuevo` |

### 5.2 Comunidades demo precargadas (5 provincias del Ecuador)

Cada comunidad cuenta con su propio responsable (contraseña `Pruebas123!`), huerto configurado con coordenadas reales, subhuertos, galería multimedia (1 fotografía local en `huertos/` + 1 video de YouTube), bodega poblada en las 3 pestañas, siembras y voluntarios activos para el ranking normalizado (`GM-CU07`):

| Provincia | Comunidad | Correo Responsable | Tipo / Diseño | Puntos / Miembros (`Promedio`) |
|---|---|---|---|---|
| **Azuay** | Comunidad Yanuncay Cuenca | `responsable.azuay@huertos.gob.ec` | `INTEGRAL` / `VERTICAL` | 390 / 2 (`195.0`) |
| **Imbabura** | Comunidad Yachay Otavalo | `responsable.imbabura@huertos.gob.ec` | `INTEGRAL` / `EN_TIERRA` | 450 / 3 (`150.0`) |
| **Loja** | Comunidad Valle de Vilcabamba | `responsable.loja@huertos.gob.ec` | `BASICO` / `COLGANTE` | 280 / 2 (`140.0`) |
| **Pichincha** | Comunidad San Pedro de Pruebas | `responsable.comunidad@huertos.gob.ec` | `INTEGRAL` / `EN_TIERRA` | 360 / 3 (`120.0`) |
| **Chimborazo** | Comunidad Sumak Kawsay Riobamba | `responsable.chimborazo@huertos.gob.ec` | `BASICO` / `EN_TIERRA` | 220 / 2 (`110.0`) |

Además se precargan **4 hilos realistas en el Foro Comunitario** (uno por cada categoría: `CULTIVO`, `PLANTAS_MEDICINALES`, `SABERES_ANCESTRALES` y `GENERAL`) con **6 respuestas**, incluyendo **2 respuestas con insignia *Nota Oficial MSP***.

---

## 6. Recorrido funcional sugerido por perfil (Versión 2)

### Perfil 1 — Visitante (sin iniciar sesión)
1. **Inicio y pie legal (`US-CU08`):** abrir http://localhost:5173 y verificar los enlaces del pie de página (*Referencias*, *Términos y Condiciones*, *Protección de Datos (LOPDP)* y *Reglas del Foro*).
2. **Mapa interactivo del Ecuador y galería (`CM-CU09`, `HR-CU09`, cierre `DEF-31`):** ir a `/comunidades`, comprobar los **5 marcadores** distribuidos de norte a sur en el mapa Leaflet (**sin WebGL**), probar filtros por provincia/tipo y abrir la ficha comunitaria + visor de galería (foto local + video de YouTube, navegando con flechas del teclado `ArrowLeft`/`ArrowRight`).
3. **Catálogo de plantas, fuentes APA y referencias (`CP-CU09`):** abrir `/catalogo-plantas`, ingresar a una ficha técnica (verificar cita oficial del MSP 2017 y aviso médico preventivo) y revisar `/referencias`.
4. **Saberes ancestrales y calendario lunar:** explorar `/saberes-ancestrales` y `/calendario-lunar` comprobando las citas oficiales del MSP y de Meeus (1998).
5. **Ranking normalizado (`GM-CU07`):** abrir `/ranking/comunidades`, comprobar que *Comunidad Yanuncay Cuenca* (`390 / 2 = 195.0`) supera a *Comunidad Yachay Otavalo* (`450 / 3 = 150.0`), verificar la fórmula visible y probar los filtros por tipo y diseño de huerto.
6. **Foro comunitario en lectura pública (`FO-CU02`):** abrir `/foro`, visualizar los 4 hilos precargados y las *Notas Oficiales MSP* dentro de los detalles, probar buscador y filtro por categoría; pulsar *Nueva consulta* y confirmar el aviso con enlaces a `/login` y `/foro/registro`.
7. **Solicitud de comunidad (`US-CU04` / `US-CU08`):** abrir `/solicitar-comunidad` y verificar las 3 casillas legales obligatorias.

### Perfil 2 — Usuario del Foro (`USUARIO_FORO`)
1. **Ingreso directo con cuenta demo:** iniciar sesión con `ciudadano.foro@huertos.gob.ec` / `Pruebas123!` y confirmar ingreso a `/foro`.
2. **Registro ciudadano en vivo (`FO-CU01`):** cerrar sesión e ingresar a `/foro/registro` desde `/login` (*Crear cuenta para el Foro*); comprobar validaciones (menor de 18 años, contraseña < 12 caracteres, casillas legales obligatorias) y crear una cuenta nueva.
3. **Participación y aislamiento de rol (`FO-CU02` / `FO-CU03`):** crear un nuevo hilo o publicar una respuesta; probar que una palabra prohibida responde `400` sin guardar, y confirmar que *Mi Panel* **no** muestra rutas administrativas ni de comunidad (`403` en rutas privadas).

### Perfil 3 — Responsable de Comunidad (`RESPONSABLE_COMUNIDAD`)
1. Iniciar sesión con `responsable.comunidad@huertos.gob.ec` / `Pruebas123!` (*Comunidad San Pedro de Pruebas*, Pichincha).
2. **Galería multimedia 0–10 (`HR-CU09`):** abrir *Mi Panel → Configurar Huerto* (`/huerto/configuracion?seccion=multimedia`), comprobar los 2 medios precargados (foto local + YouTube), subir una nueva foto local (JPG/PNG/WEBP ≤ 5 MB), probar el visor con flechas del teclado y eliminar un elemento con confirmación.
3. **Siembras y estados del cultivo (`HR-CU10`):** abrir *Mi Panel → Siembras del Huerto* (`/huerto/siembras`), observar las 4 siembras precargadas en los **4 estados** (`SEMBRADO`, `EN_CRECIMIENTO`, `COSECHADO`, `PERDIDO`), filtrar por subhuerto/estado y actualizar el estado de una siembra (comprobar que `PERDIDO` exige causa de pérdida).
4. **Bodega 3 pestañas (`BO-CU04`–`BO-CU08`, `BO-CU10`):** abrir *Mi Panel → Bodega* (`/bodega/inventario`), verificar los registros precargados en *Material Vegetal*, *Herramientas* y *Abonos*, registrar un ingreso y realizar una reducción *(en Material Vegetal la baja `BO-CU09` solicita causa/motivo; en Herramientas `BO-CU06` y Abonos `BO-CU10` la reducción solicita únicamente cantidad y confirmación)*.
5. **Checklist educativo sin bloqueo (`SA-CU11`):** abrir *Mi Panel → Saberes del Huerto* (`/actividades-ancestrales/nueva`), seleccionar un saber ancestral y comprobar que el checklist permite marcar pasos sin bloquear el envío.

### Perfil 4 — Técnico MSP (`TECNICO_MSP`)
1. Iniciar sesión con `tecnico.msp@huertos.gob.ec` / `Pruebas123!`.
2. **Revisión de actividades y checklist (`SA-CU06` / `SA-CU11`):** abrir *Mi Panel → Revisión Actividades* (`/msp/revision-actividades`) y auditar una evidencia si el Responsable registró una en el paso anterior.
3. **Catálogo de plantas y fuentes (`CP-CU05` / `CP-CU09`):** abrir *Mi Panel → Nueva Planta* (`/admin/plantas/nueva`) y verificar la obligatoriedad de la fuente de información.
4. **Bodega en solo lectura (`BO-CU05` / `BO-CU08`):** consultar `/bodega/inventario` seleccionando cualquiera de las 5 comunidades, comprobando lectura sin botones de ingreso/baja.
5. **Moderación del Foro (`FO-CU03`):**
   - Abrir un hilo en `/foro/:id`, marcar la casilla **"Publicar como Nota Oficial MSP"** y publicar una respuesta comprobando la insignia oficial.
   - Probar el botón **"Ocultar"** en una publicación (comprobar motivo obligatorio y confirmación; al confirmar desaparece de la vista pública).
   - Probar el botón **"Suspender usuario del foro"** en una publicación de `USUARIO_FORO` (comprobar motivo obligatorio, insignia *"Cuenta suspendida"* visible **solo para `TECNICO_MSP`** y bloqueada para visitantes/otros roles por privacidad LOPDP, y que la cuenta suspendida ya no puede iniciar sesión).
   - Abrir *Mi Panel → Moderación del Foro* (`/msp/foro-moderacion`) y verificar los filtros **Todas / Visibles / Ocultas** con motivo, moderador y fecha.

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

Busca **Adaptador de LAN inalámbrica Wi-Fi** y anota la **Dirección IPv4** (por ejemplo `192.168.1.25`).

En **macOS / Linux**:

```bash
hostname -I
```
*(En macOS también puedes usar `ipconfig getifaddr en0`).*

### Paso 3 — Permitir el puerto `5173` en el Firewall de Windows (solo si el celular no carga)

Abre PowerShell **como administrador** y crea una regla temporal para el puerto `5173` (o tu `WEB_PORT`):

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
- Mapa interactivo de Ecuador (`/comunidades`) con los 5 marcadores y visor de galería (foto + YouTube) funcionando sin WebGL.
- Fichas de plantas, rankings y foro legibles sin cortes.
- Inicio de sesión y envío de formularios (`POST`/`PUT`/`PATCH`) funcionando con normalidad a través del proxy `/api/` de Nginx (que reenvía `Host $http_host`).

> **Nota sobre acceso directo al puerto `8080`:** si además necesitas consultar Swagger o endpoints directos en `http://<IP_LOCAL>:8080` desde un origen distinto al proxy de Nginx, agrega `CORS_ORIGINS=http://localhost:5173,http://<IP_LOCAL>:5173` en `.env` y recrea `api` con `docker compose up -d api`.

---

## 8. Persistencia de datos, reinicio limpio y apagado

### Verificar persistencia del volumen de fotos y base de datos

```powershell
docker compose down
docker compose up -d
```

Al volver a abrir http://localhost:5173, los usuarios creados, las fotografías subidas (`fotos-data`) y los registros de MariaDB (`db-data`) **se conservan** y las semillas idempotentes no duplican registros.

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

## 9. Verificación opcional de pruebas automatizadas y cobertura (`RNF-03`)

Si el evaluador dispone de **JDK 21** y **Node.js 22 LTS** y desea ejecutar las suites automatizadas localmente (además de revisar el CI en verde en GitHub Actions):

### Backend (JUnit 5 + Mockito + Testcontainers + JaCoCo)

Con **Docker Desktop abierto**:

```powershell
cd backend
.\mvnw.cmd verify
```

- Ejecuta la suite completa (unitarias, controladores e integración con Testcontainers MariaDB) y valida el umbral obligatorio **`jacoco:check` (`LINE ≥ 80 %`)**.
- **Referencia verificada en `RNF-03`:** cobertura de líneas **88.18 %** (instrucciones 91.25 %, métodos 90.91 %), **100 % Javadoc** en las 28 interfaces `service` y **100 % OpenAPI** (`@Tag` / `@Operation`) en los 31 controladores. Reporte HTML generado en `backend/target/site/jacoco/index.html`.

### Frontend (Oxlint + Vitest + MSW + Build TypeScript/Vite)

```powershell
cd frontend
npm ci
npm run lint
npm run test:run
npm run coverage
npm run build
```

- `npm run lint` (Oxlint): **0 errores y 0 advertencias**.
- `npm run coverage` (Vitest v8): valida umbrales obligatorios **`≥ 75 %`** en las 4 métricas (**referencia verificada en `RNF-03`:** sentencias **85.35 %**, ramas **78.57 %**, funciones **85.78 %**, líneas **86.15 %**).

---

## 10. Solución de problemas frecuentes

| Síntoma / Error | Causa probable | Solución |
|---|---|---|
| `open //./pipe/dockerDesktopLinuxEngine: The system cannot find the file specified` | Docker Desktop está cerrado o aún iniciando. | Abre Docker Desktop y espera a que el estado sea *Engine running* antes de ejecutar `docker compose`. |
| `WSL 2 installation is incomplete` o `Virtualization support not detected` | WSL 2 desactualizado o virtualización apagada en BIOS. | Ejecuta `wsl --update` como administrador y reinicia; si persiste, habilita *Intel VT-x* o *AMD-V/SVM* en BIOS. |
| `Ports are not available` / `port is already allocated` (`3306`, `8080` o `5173`) | Otro servicio (XAMPP, MySQL local u otro contenedor) ocupa el puerto. | Revisa el proceso con `netstat -ano \| findstr :3306` (o `:8080`/`:5173`) y detenlo, o cambia `DB_PORT` / `API_PORT` / `WEB_PORT` en `.env`. |
| `Access denied for user 'huertos'` o `Unknown database 'huertos'` | Se cambió `.env` después de crear `db-data`, o responde un MySQL local en el `3306`. | Verifica si hay un MySQL local en el `3306`; si es Docker, ejecuta `docker compose down -v` y `docker compose up -d --build`. |
| Error de Flyway (`checksum mismatch` o `resolved migration not applied`) | Base local creada con una versión anterior del repositorio. | Recrea la base desde cero: `docker compose down -v` seguido de `docker compose up -d --build`. |
| El celular no carga `http://<IP_LOCAL>:5173` | Red distinta, perfil de red *Pública* o Firewall bloqueando el puerto `5173`. | Verifica que ambos dispositivos usen el mismo Wi-Fi, cambia el perfil a *Privada* y aplica la regla del Paso 3 de la Sección 7. |
| `Filename too long` al clonar en Windows | Límite de rutas largas de Windows. | Ejecuta `git config --global core.longpaths true` y clona en una ruta corta (`C:\eval\huertos-medicinales`). |

---

## 11. Único pendiente antes del release final `v2.0`

**Pendiente por redacción hasta que:**
- [ ] Se fusione `develop` → `main` y se publique el **tag `v2.0`** (`#209`) → actualizar la Sección 3.2 a `git checkout v2.0` (con referencia a `v1.0`).
