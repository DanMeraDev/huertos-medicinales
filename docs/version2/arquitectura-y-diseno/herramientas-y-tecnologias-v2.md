# Herramientas y tecnologías de la Versión 2

Lista las herramientas y tecnologías que usa Hampi Muyu V2, ordenadas por las seis fases del ciclo de desarrollo del *Taller de Construcción y Evolución de Software*: planificación, diseño, construcción, pruebas, despliegue y operación. Cada herramienta se ubica en su categoría técnica y se indica para qué la usa el proyecto.

Las versiones salen de `backend/pom.xml`, `frontend/package-lock.json`, `docker-compose.yml`, los `Dockerfile` y `.github/workflows/` en `develop`. Las versiones que no se fijan en el proyecto las gestiona Spring Boot y se indican así.

Relacionados: [README](../../../README.md) · [Primeros pasos](../../primeros-pasos.md) · [Matriz ISO/IEC 25010 y 25019](../requisitos/matriz-iso-25010-25019.md) · [Uso de IA](../../reglas/uso-de-ia.md)

## 1. Stack de la aplicación

| Capa | Tecnología | Versión | Uso |
|---|---|---|---|
| Back | Java (Eclipse Temurin) | 21 | Lenguaje del back. |
| Back | Spring Boot | 4.1.1 | Base de la API REST: Web MVC, Data JPA, Validation, Mail y Actuator. |
| Back | Spring Security + OAuth2 Resource Server | Gestionada por Spring Boot | Control de acceso por rol y tokens JWT firmados con HS256 (`JwtService`). |
| Back | Flyway (`flyway-mysql`) | Gestionada por Spring Boot | Migraciones versionadas del esquema: V1–V11 en V1 y V12–V20 en V2. |
| Back | MapStruct | 1.6.3 | Conversión entre entidades y DTOs. |
| Back | Lombok | Gestionada por Spring Boot | Reduce código repetitivo en entidades y servicios. |
| Base de datos | MariaDB | 11.4 | Base de datos relacional. El back se conecta con MariaDB Connector/J. |
| Front | React | 19.3.0 | Interfaz de usuario. |
| Front | TypeScript | 6.0.3 | Tipado del front. |
| Front | React Router | 8.5.1 | Rutas públicas y por rol. |
| Front | Leaflet | 1.9.4 | Mapas: ubicación del huerto y mapa público del Ecuador (CM-CU09). |
| Front | CSS propio | — | Estilos mobile-first sin framework de CSS, con la fuente del sistema. |
| Servidor web | Nginx | 1.28 (Alpine) | Sirve el front compilado y reenvía `/api/` al back. |

V2 no agregó dependencias nuevas respecto de V1: las funcionalidades nuevas (bodega, galería, mapa, ranking normalizado y foro) se construyeron con el mismo stack.

## 2. Herramientas por fase

### 2.1. Planificación y análisis

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Gestión de requisitos | GitHub Issues | Cada caso de uso, requisito de calidad, tarea y defecto es una Issue con su plantilla (`.github/ISSUE_TEMPLATE/`). Las Issues validadas se respaldan en `docs/version2/issues/` y se indexan en [casos-de-uso-v2.md](../requisitos/casos-de-uso-v2.md). |
| Gestor de incidencias | GitHub Projects | Tablero "Huertos Medicinales" con las columnas Backlog, Por hacer, En progreso, En revisión, En QA y Hecho; un milestone por iteración (C1–C4). |
| Base de conocimiento | Markdown en `docs/` | Documentación versionada junto al código: reglas de trabajo, estructura del back, front y base de datos, y una carpeta por versión (`version1/`, `version2/`). |

### 2.2. Diseño y arquitectura

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Herramienta de modelado | PlantUML y C4-PlantUML | Diagramas de casos de uso, dominio, modelo entidad-relación y C4 como archivos `.puml` versionados en el repositorio. |
| Prototipado visual | No se usó | Las pantallas se especificaron en Markdown dentro de cada Issue y se construyeron directamente en código con React, sin prototipos intermedios. |
| Plataforma de API | springdoc-openapi 3.1.1 (OpenAPI 3 y Swagger UI) | Contrato de la API en `/swagger-ui.html`; los errores siguen RFC 9457 (`ProblemDetail`). En el perfil `prod` Swagger se apaga salvo con `SWAGGER_ENABLED=true`. |

### 2.3. Construcción y desarrollo

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Entorno integrado | IntelliJ IDEA o VS Code | Cada integrante elige su IDE; la configuración de ambos está en [ejecución del back](../../backend/ejecucion.md). |
| Control de versiones | Git y GitHub | Ramas `main`, `develop` y una rama por Issue; commits con Conventional Commits; Pull Requests con revisión y *Squash and merge*; tag `v1.0` de la primera versión. |
| Gestor de dependencias | Maven 3.10.0 (Maven Wrapper) y npm | `mvnw` fija la versión de Maven para todos; `package-lock.json` fija las versiones del front. |
| Automatización local | Maven Wrapper, scripts de npm y Vite 8.3.4 | `./mvnw verify` compila y prueba el back; `npm run dev`, `lint`, `test:run`, `coverage` y `build` (TypeScript + Vite) en el front. |
| Asistentes de IA | Google Antigravity y Claude | Apoyo para escribir código a partir del contrato de cada Issue y para revisar Issues, Pull Requests y documentación. El código que generan sigue las reglas de [uso de IA](../../reglas/uso-de-ia.md) y `AGENTS.md`, y lo revisa una persona antes del commit. |

### 2.4. Pruebas y calidad

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Analizador estático | Oxlint 1.87.0 y el compilador de TypeScript | `npm run lint` revisa el front; `tsc -b` falla el build ante errores de tipos. |
| Framework de testing (back) | JUnit Jupiter, Mockito, Spring MockMvc y Spring Security Test (gestionados por Spring Boot) | Pruebas unitarias de servicios y pruebas de controllers con roles. |
| Framework de testing (back, integración) | Testcontainers con MariaDB | Pruebas de integración contra una base MariaDB real en un contenedor. |
| Framework de testing (front) | Vitest 5.0.4, jsdom 30.1.2, Testing Library 16.3.3 y MSW 3.0.3 | Pruebas de componentes y páginas con respuestas de la API simuladas. |
| Cobertura | JaCoCo 0.8.15 y `@vitest/coverage-v8` 5.0.4 | Reporte de cobertura del back y del front. El CI falla si la cobertura de líneas baja de 80 % en el back (regla check de JaCoCo) o de 75 % en el front (coverage.thresholds de Vitest). |
| Gestor de casos de prueba | Plantilla de casos de prueba del curso y reporte de defectos en Excel | `docs/version2/pruebas-y-calidad/`: casos de prueba por iteración y `reporte-defectos-v2.xlsx`. |
| Accesibilidad | Lighthouse (Chrome DevTools) | Auditoría de accesibilidad de RNF-04 en 9 páginas, con los reportes en docs/version2/pruebas-y-calidad/lighthouse/. |

### 2.5. Despliegue y orquestación

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Servidor de CI | GitHub Actions | `backend.yml` (Temurin 21) corre `./mvnw -B verify` y guarda el reporte de JaCoCo; `frontend.yml` (Node 22) corre `npm ci`, `lint`, `coverage` y `build`. Cada uno corre solo cuando cambia su carpeta. |
| Repositorio | GitHub | Código, documentación y versiones publicadas con tags: `v1.0` y, al cerrar esta versión, `v2.0`. |
| Contenedores | Docker y Docker Compose | Tres servicios: `db` (`mariadb:11.4`, con healthcheck), `api` (compilado en `eclipse-temurin:21-jdk` y ejecutado en `eclipse-temurin:21-jre`) y `web` (compilado en `node:22-alpine` y servido por `nginx:1.28-alpine`). Los volúmenes `db-data` y `fotos-data` guardan los datos y las fotos; la configuración va en `.env`. |
| Alojamiento en la nube | AWS Lightsail (`Ubuntu 24.04`, plan `small_3_0`) | Demo pública accesible en <https://hampi-muyu.98-89-184-58.sslip.io>, ejecutando el mismo `docker-compose.yml` con la capa `docker-compose.aws.yml` ([despliegue en AWS](despliegue-aws.md)). |
| Infraestructura como código | AWS CloudFormation | Plantilla `servidor.yml` (stack `huertos-demo`) que aprovisiona la instancia Lightsail, la IP estática, reglas de firewall (puertos 80/443 públicos y SSH restringido), Docker y swap de 2 GB. |
| Proxy inverso y HTTPS | Caddy 2 (`caddy:2-alpine`) + `sslip.io` | Terminación TLS con certificado HTTPS automático, compresión gzip, cabecera `Strict-Transport-Security` y `X-Robots-Tag: noindex, nofollow` delante del contenedor `web`. |

### 2.6. Operación y monitoreo

| Categoría | Herramienta | Uso en Hampi Muyu |
|---|---|---|
| Salud de la aplicación | Spring Boot Actuator | `/actuator/health` y `/api/ping` indican si la API está activa; en Docker Compose tanto `db` como `api` cuentan con `healthcheck` (sobre `http://localhost:8080/actuator/health`), de modo que `api` espera a `db` y `web` espera a que `api` esté `healthy`. |
| Agregación de logs | Logs de Spring Boot y `docker compose logs` | Nivel de log configurado por perfil (`application-dev.yml` y `application-prod.yml`). |
| Gestor de alertas | No configurado en V2 | La demo pública en AWS no cuenta con un servidor de alertas automáticas; el estado del servicio y el mantenimiento se revisan con `docker compose ps`, `docker compose logs` y los scripts operativos `respaldar.sh` (cron diario 03:00 con 7 días de retención), `actualizar.sh` y `restablecer.sh` ([despliegue en AWS](despliegue-aws.md)). |

## 3. Servicios externos

| Servicio | Uso | Dónde |
|---|---|---|
| Teselas de OpenStreetMap | Fondo de los mapas con Leaflet. | `MapaUbicacion.tsx`, `MapaComunidadesEcuador.tsx` |
| Nominatim (OpenStreetMap) | Nombre del lugar a partir de las coordenadas al configurar el huerto. | `api/ubicacionApi.ts` |
| YouTube (`youtube-nocookie.com`) | Reproducción de los videos de la galería; solo se guarda el `youtube_video_id`. | `VisorGaleriaHuerto.tsx`, `FichaComunidadMapaModal.tsx` |
| Servidor SMTP | Envío de credenciales y respuestas de las solicitudes (US-CU07); se configura con las variables `MAIL_*`. | `EmailServiceImpl` |
