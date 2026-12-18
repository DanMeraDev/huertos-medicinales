# Documento de Arquitectura — Hampi Muyu Versión 2

## 1. Propósito y contexto

Hampi Muyu (Huertos Medicinales Comunitarios) es una plataforma web educativa y gamificada orientada al seguimiento de huertos comunitarios de plantas medicinales en Ecuador bajo los lineamientos del Ministerio de Salud Pública (MSP). Este documento consolida las decisiones de arquitectura de la **Versión 2** sobre la base construida en la Versión 1, reflejando exactamente el código integrado en `develop`.

Relacionados:
- [Contexto C4 Nivel 1](C4/c4-nivel1-v2.puml) · [Contenedores C4 Nivel 2](C4/c4-nivel2-v2.puml) · [Arquitectura en capas](arquitectura-capas-v2.puml)
- [Modelo de dominio](Dominio_Version2.puml) · [MER V2](MER_Version2.puml) · [Casos de uso V2](../requisitos/CU_Version2.puml)
- [Herramientas y tecnologías V2](herramientas-y-tecnologias-v2.md) · [Guía para evaluadores](guia-ejecucion-evaluadores.md) · [Despliegue en AWS](despliegue-aws.md)
- [Índice de casos de uso](../requisitos/casos-de-uso-v2.md) · [Matriz ISO/IEC 25010 y 25019](../requisitos/matriz-iso-25010-25019.md) · [Requisitos de calidad (RNF)](../requisitos/requisitos-calidad-rnf.md)

## 2. Alcance delimitado de la Versión 2 y trabajo futuro (V3)

La Versión 2 incorpora **16 casos de uso** distribuidos en cuatro iteraciones (`C1`–`C4`):
- **C1 — Base legal, fuentes, checklist y bodega avanzada:** aceptación legal LOPDP (`US-CU08`, migración `V16`), fuentes bibliográficas APA y vista `/referencias` (`CP-CU09`, `V17` + corrección de citas `V20`), checklist educativo sin bloqueo (`SA-CU11`, `V15`), inventario de herramientas (`BO-CU04`–`BO-CU06`, `V13`) y abonos (`BO-CU07`, `BO-CU08`, `BO-CU10`, `V14`).
- **C2 — Multimedia, mapa nacional, ranking y siembras:** galería multimedia de 0 a 10 fotos/videos YouTube (`HR-CU09`, `V18`), mapa interactivo del Ecuador con Leaflet 2D y ficha comunitaria (`CM-CU09`, cierre de `DEF-31` sin WebGL), ranking normalizado por voluntarios activos (`GM-CU07`) y gestión de estados de siembra con causas de pérdida (`HR-CU10`).
- **C3 — Foro Comunitario humano:** registro ciudadano `USUARIO_FORO` (`FO-CU01`, `V19`), consulta pública paginada, creación de hilos y respuestas (`FO-CU02`), y moderación MSP con filtro de palabras, límite de 10 publicaciones por hora (`429`), ocultación y suspensión auditables (`FO-CU03`).
- **C4 — Calidad ISO/IEC 25010 y 25019 (`RNF-02`–`RNF-04`):** cabeceras de seguridad en Nginx, `healthcheck` de `api`, refactor de mantenibilidad, cobertura y accesibilidad WCAG 2.1 AA (Lighthouse ≥ 90).

### Trabajo futuro diferido a Versión 3
Para preservar la estabilidad, la evaluabilidad en Docker local sin claves externas y el cumplimiento de calidad sin sobrecarga, los siguientes elementos quedaron explícitamente fuera de V2 y diferidos a **V3**:
- Huerto Virtual 2D (`HV-CU01`, Issue `#199` cerrada).
- Asistente conversacional con IA / LLM / RAG en el foro (reemplazado en V2 por el Foro Comunitario 100 % humano).
- Pestaña adicional de misiones o hitos MSP en el ranking (`GM-CU07`).
- Solicitud de alta de nuevas plantas por parte del Responsable de Comunidad.
- Conversión de cuentas `USUARIO_FORO` a `RESPONSABLE_COMUNIDAD` conservando historial, edición/borrado de publicaciones propias y reactivación de publicaciones/cuentas desde la moderación.
- Farmacia Comunitaria (fuera de alcance desde V1).

## 3. Estilo arquitectónico y organización del código

Se mantiene una arquitectura **N-Tier + MVC en capas** con separación estricta entre presentación, borde proxy, lógica de negocio y persistencia:

- **Backend (`backend/src/main/java/com/huertos`):**
  - `controller`: expone la API REST documentada con `@Tag` y `@Operation` (springdoc-openapi), recibe y devuelve exclusivamente `record` DTOs (`dto/`) validados con Jakarta Validation.
  - `service` / `service/impl`: concentra la lógica de negocio con `@Transactional`, inyección por constructor (`@RequiredArgsConstructor`), `java.time.Clock` inyectado (`ClockConfig`) para pruebas deterministas y conversión mediante `mapper/` (MapStruct).
  - `repository` / `model`: acceso a datos con Spring Data JPA, especificaciones dinámicas (`PlantaSpecification`) y bloqueos pesimistas (`PESSIMISTIC_WRITE`) para concurrencia en bodega, galería y rate-limit del foro.
  - `config` / `exception`: `SecurityConfig` sin estado, `JwtService`, `GlobalExceptionHandler` basado en `ProblemDetail` (RFC 9457) y semillas de demostración (`SeedUsuariosDevRunner`, `SeedDatosDemoDevRunner`).
- **Frontend (`frontend/src/`):**
  - `pages/`: enrutamiento con React Router (`App.tsx`) y guardia de aceptación legal (`requiereAceptacionLegal`).
  - `features/<modulo>/`: módulos funcionales aislados (ninguna feature importa archivos de otra).
  - `components/`: elementos compartidos entre vistas (`Layout`, `Modal`, `BottomSheet`, `Paginador`, `BloqueFuenteInformacion`, `ModalDocumentoLegal`, `VisorGaleriaHuerto`, `KintiGuia`).
  - `api/`: cliente HTTP único (`client.ts`), manejo de sesión JWT (`sesion.ts`) y rutas de imágenes (`fotos.ts`).

## 4. Decisiones clave de diseño en V2

### 4.1. Seguridad, privacidad (LOPDP) y control de acceso
- **JWT sin estado y roles:** `TECNICO_SIS`, `TECNICO_MSP`, `RESPONSABLE_COMUNIDAD` y `USUARIO_FORO`. Las rutas `/api/publico/**` son abiertas sin exponer datos personales internos (`autorId` ni `autorActivo` en detalle público del foro); `/api/msp/**` exige `TECNICO_MSP` y `/api/foro/**` exige usuario autenticado y activo (`JwtAuthenticationFilter` rechaza cuentas inactivas).
- **Evidencia legal LOPDP:** `usuarios` conserva las tres fechas de aceptación (`acepta_terminos_en`, `consentimiento_datos_en`, `acepta_reglas_foro_en`) sin sobrescribirlas; `solicitudes_comunidad` registra `acepta_terminos_en` y `acepta_reglas_foro_en` (V16), mientras que su consentimiento LOPDP se guarda en `consentimiento_en` (V1).
- **Protección contra abuso en foro:** límite de 10 publicaciones por hora en ventana continua (`Clock`) con `429 Too Many Requests` (`DemasiadosIntentosException`), filtro de palabras prohibidas por palabra completa configurable en `app.foro.palabras-prohibidas`, y renderizado como texto plano en React sin `dangerouslySetInnerHTML`.
- **Endurecimiento en Nginx (`frontend/nginx.conf`):** cabeceras `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y `Referrer-Policy: strict-origin-when-cross-origin`, límite de subida de `6m` para imágenes y ocultación de cabeceras duplicadas del upstream.

### 4.2. Persistencia, migraciones y multimedia
- **Esquema versionado con Flyway:** `V1`–`V11` (V1) y `V12`–`V20` (V2) sobre **MariaDB 11.4**, con `ddl-auto: validate` y sin edición de migraciones ya fusionadas.
- **Almacenamiento local de imágenes:** `AlmacenamientoServiceImpl` valida magic bytes (JPG, PNG, WEBP ≤ 5 MB) y previene *path traversal*, persistiendo en el volumen Docker `fotos-data` (`/app/fotos`) organizado en `plantas/`, `actividades/` y `huertos/`. Los videos de YouTube almacenan únicamente su `youtube_video_id` y se reproducen con `youtube-nocookie.com`.

### 4.3. Mapas 2D y accesibilidad (WCAG 2.1 AA)
- **Leaflet 2D sin WebGL (`DEF-31`):** reemplazo definitivo del `<iframe>` del mapa y componentes dependientes de WebGL por mapas Leaflet 2D con teselas de OpenStreetMap tanto en configuración de huerto (`MapaUbicacion`) como en el mapa nacional (`MapaComunidadesEcuador`), asegurando compatibilidad multi-navegador sin aceleración por hardware (los videos de YouTube de la galería siguen usando `<iframe>` con `youtube-nocookie.com`).
- **Accesibilidad:** contraste WCAG 2.1 AA (`>= 4.5:1`), `lang="qu"` en términos kichwas, cierre con `Escape` y retorno de foco en modales, y auditorías Lighthouse Accessibility ≥ 90 en móvil y escritorio (`docs/version2/pruebas-y-calidad/lighthouse/`).

## 5. Despliegue en Docker Compose

El sistema se ejecuta localmente con tres servicios orquestados en `docker-compose.yml`:
1. **`db` (`mariadb:11.4`):** volumen `db-data` y `healthcheck` con `healthcheck.sh`.
2. **`api` (Spring Boot sobre `eclipse-temurin:21-jre`):** espera a `db` (`condition: service_healthy`), monta `fotos-data` en `/app/fotos` y expone `healthcheck` sobre `http://localhost:8080/actuator/health`.
3. **`web` (Nginx `1.28-alpine`):** espera a `api` (`condition: service_healthy`), sirve la SPA y hace proxy de `/api/` hacia `api:8080`.

La configuración sensible y de puertos se centraliza en `.env` (a partir de `.env.example`), permitiendo acceso desde PC y dispositivos móviles en la misma red Wi-Fi mediante `CORS_ORIGINS` y `FRONTEND_URL`.

Adicionalmente, el mismo `docker-compose.yml` se complementa en una demo pública desplegada en **AWS Lightsail** (<https://hampi-muyu.98-89-184-58.sslip.io>) mediante CloudFormation, Caddy para HTTPS automático y scripts de respaldo diario; la arquitectura de red, medidas de seguridad y operación están detalladas en [despliegue-aws.md](despliegue-aws.md).

## 6. Atributos de calidad

La arquitectura responde a las prioridades de la [matriz ISO/IEC 25010 y 25019](../requisitos/matriz-iso-25010-25019.md) (23 subcaracterísticas en prioridad Alta) y a los requisitos de calidad [RNF-01 a RNF-04](../requisitos/requisitos-calidad-rnf.md), verificados contra el código de `develop`:

| Requisito | Característica ISO 25010 | Cómo lo resuelve la arquitectura |
|---|---|---|
| RNF-01 | Mantenibilidad (modularidad) | Capas `controller` → `service` → `repository`, con las 28 implementaciones en `service/impl/` y ningún controller que acceda a `repository`. |
| RNF-02 | Seguridad y fiabilidad | Cabeceras de seguridad y `proxy_read_timeout` en Nginx, `healthcheck` de `db` y `api`, perfil `prod` sin stacktraces ni Swagger y límite de 10 publicaciones por hora en el foro. |
| RNF-03 | Mantenibilidad y fiabilidad | Javadoc en todas las interfaces de `service/`, `@Tag` en todos los controllers, Oxlint sin advertencias y umbrales de cobertura que hacen fallar el CI (JaCoCo ≥ 80 % y Vitest ≥ 75 %). |
| RNF-04 | Capacidad de interacción y flexibilidad | Diseño mobile-first de 360 a 1920 px, mapas Leaflet sin WebGL, contraste WCAG 2.1 AA y Lighthouse Accessibility entre 94 y 100. |

La calidad en uso (ISO/IEC 25019:2023) fue validada en la prueba piloto con 4 participantes externos ([evaluacion-calidad-en-uso-25019.md](../pruebas-y-calidad/evaluacion-calidad-en-uso-25019.md)): **85,0 %** de efectividad global, puntaje **SUS de 78,13 / 100** (umbral ≥ 68), **4,50 / 5** en ausencia de riesgos y **4,00 / 5** en aceptabilidad y confianza.
