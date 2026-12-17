# Evidencia Docker de seguridad y fiabilidad: RNF-02 (#205)

- **Fecha:** 2026-12-16
- **Responsable:** Daniel Mera
- **Versión:** `develop` en `4cb804f`
- **Entorno:** Docker local, sin volúmenes previos (`docker compose down -v` y `docker compose up -d --build`)

## 1. Resumen

| Comprobación | Resultado |
|---|---|
| Las 3 cabeceras seguras en `/` y `/api/ping`, sin duplicados | Cumple |
| `db` y `api` en `healthy` antes de arrancar `web` | Cumple |
| Bloqueo 429 en el inicio de sesión y en el foro | Cumple |
| Perfil `prod`: health sin detalles, Swagger con 404 y arranque fallido sin variables obligatorias | Cumple |
| Los datos y las fotos se conservan tras `down` y `up` | Cumple |
| Un error 500 no muestra el detalle en `prod` | No se provocó en vivo; `PerfilProdConfigTest` comprueba la configuración |

## 2. Cabeceras

```
$ curl -I http://localhost:5173/
HTTP/1.1 200 OK
Server: nginx/1.28.3
Content-Type: text/html
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: strict-origin-when-cross-origin

$ curl -I http://localhost:5173/api/ping
HTTP/1.1 200 
Server: nginx/1.28.3
Content-Type: application/json
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: strict-origin-when-cross-origin

```

Se muestran solo las líneas relevantes. `/comunidades` y `/api/no-existe` (403) también llevan las 3 cabeceras.

## 3. Orden de arranque

```
$ docker compose ps
SERVICE   IMAGE                     STATUS
api       huertos-medicinales-api   Up 44 seconds (healthy)
db        mariadb:11.4              Up 55 seconds (healthy)
web       huertos-medicinales-web   Up 28 seconds

$ docker compose events
1797454701 huertos-medicinales-db-1 start
1797454711 huertos-medicinales-db-1 health_status: healthy
1797454712 huertos-medicinales-api-1 start
1797454727 huertos-medicinales-api-1 health_status: healthy
1797454727 huertos-medicinales-web-1 start
```

Flyway aplicó las 20 migraciones (V1 a V20).

El primer intento de construcción falló en el `apt-get` de `backend/Dockerfile`, porque el repositorio de Ubuntu estaba sincronizándose (`Mirror sync in progress?`). El segundo intento terminó bien sin cambios.

## 4. Límite de intentos (429)

**Inicio de sesión**, `POST /api/publico/auth/login` con contraseña incorrecta:

```
intento 1: {"detail":"Correo o contraseña incorrectos","instance":"/api/publico/auth/login","status":401,"title":"Unauthorized"} HTTP 401
intento 2: {"detail":"Correo o contraseña incorrectos","instance":"/api/publico/auth/login","status":401,"title":"Unauthorized"} HTTP 401
intento 3: {"detail":"Correo o contraseña incorrectos","instance":"/api/publico/auth/login","status":401,"title":"Unauthorized"} HTTP 401
intento 4: {"detail":"Correo o contraseña incorrectos","instance":"/api/publico/auth/login","status":401,"title":"Unauthorized"} HTTP 401
intento 5: {"detail":"Correo o contraseña incorrectos","instance":"/api/publico/auth/login","status":401,"title":"Unauthorized"} HTTP 401
intento 6: {"detail":"Demasiados intentos fallidos. Intente nuevamente en 15 minutos","instance":"/api/publico/auth/login","status":429,"title":"Too Many Requests"} HTTP 429
```

**Foro**, 11 publicaciones seguidas de una cuenta `USUARIO_FORO`: las 10 primeras responden 201 y la 11:

```
{"detail":"Alcanzaste el límite de 10 publicaciones por hora. Intenta nuevamente más tarde.","instance":"/api/foro/hilos/9/mensajes","status":429,"title":"Too Many Requests"}
```

## 5. Perfil `prod`

```
$ curl /actuator/health -> HTTP 200 {"groups":["liveness","readiness"],"status":"UP"}
$ curl /swagger-ui.html -> HTTP 404 {"timestamp":"2026-12-16T21:10:43.445Z","status":404,"error":"Not Found","path":"/swagger-ui.html"}
$ curl /v3/api-docs -> HTTP 404 {"timestamp":"2026-12-16T21:10:43.493Z","status":404,"error":"Not Found","path":"/v3/api-docs"}
$ curl /api/publico/plantas/99999 -> HTTP 404 {"detail":"La ficha solicitada no está disponible","instance":"/api/publico/plantas/99999","status":404,"title":"Not Found"}
$ curl /api/publico/plantas/abc -> HTTP 400 {"detail":"El valor de id no es válido","instance":"/api/publico/plantas/abc","status":400,"title":"Bad Request"}
```

Sin cada variable obligatoria, la API termina con código de salida 1:

| Variable ausente | Código de salida | Causa |
|---|---|---|
| `JWT_SECRET` | 1 | `Could not resolve placeholder 'JWT_SECRET'` |
| `CORS_ORIGINS` | 1 | `Could not resolve placeholder 'CORS_ORIGINS'` |
| `DB_URL` | 1 | La URL de conexión no es válida |
| `DB_USER` | 1 | `Access denied` de MariaDB |
| `DB_PASSWORD` | 1 | `Access denied` de MariaDB |

## 6. Persistencia tras `docker compose down` y `up`

| Dato | Antes | Después |
|---|---:|---:|
| Comunidades | 7 | 7 |
| Medios de galería | 11 | 11 |
| Hilos del foro | 11 | 11 |
| Siembras | 15 | 15 |
| Usuarios | 77 | 77 |
| Hash de la foto subida | `43b685c35dcf1bec` | `43b685c35dcf1bec` |
