<p align="center">
  <img src="docs/assets/noctua-solutions.jpg" alt="Noctua Solutions" width="600">
</p>

# Hampi Muyu — Huertos Medicinales Comunitarios

Aplicación web educativa y gamificada para crear y sostener huertos medicinales comunitarios en el Ecuador, según los lineamientos del MSP: catálogo de plantas, saberes ancestrales, registro de actividades del huerto, bodega, ranking y foro. Proyecto de ISWD652 Calidad de Software, período 2026B, Noctua Solutions.

## Versiones

| Versión | Dónde | Contenido |
|---|---|---|
| V1 | Tag [`v1.0`](https://github.com/DanMeraDev/huertos-medicinales/tree/v1.0) | Catálogo de plantas, comunidades y miembros, huerto real y actividades, bodega de material vegetal, saberes ancestrales con calendario lunar y gamificación. |
| V2 | Rama `develop` (tag `v2.0` al cerrar la versión) | Los 16 casos de uso de la tabla siguiente y los requisitos de calidad ISO/IEC 25010. |

### Qué agrega la V2

| Módulo | Casos de uso |
|---|---|
| Bodega | Herramientas e implementos, abonos y compost: registrar, consultar y reducir (BO-CU04 a BO-CU08 y BO-CU10). |
| Huerto | Galería de 0 a 10 fotos o videos de YouTube (HR-CU09) y estado de las siembras (HR-CU10). |
| Comunidades | Mapa del Ecuador con la ficha de cada comunidad (CM-CU09). |
| Gamificación | Ranking normalizado por voluntarios activos, con filtros (GM-CU07). |
| Catálogo y saberes | Fuentes de información y página de Referencias (CP-CU09); checklist educativo (SA-CU11). |
| Usuarios | Aceptación de Términos, LOPDP y Reglas del Foro (US-CU08). |
| Foro comunitario | Registro de `USUARIO_FORO`, hilos y respuestas, y moderación del Técnico MSP (FO-CU01 a FO-CU03). |

El detalle de cada caso de uso, su Issue y lo que pasa a V3 está en [casos de uso de V2](docs/version2/requisitos/casos-de-uso-v2.md).

## Inicio rápido

Con Docker Desktop abierto:

```bash
cp .env.example .env
docker compose up -d --build
```

| Servicio | URL |
|---|---|
| Front | http://localhost:5173 |
| API | http://localhost:8080/api |
| Swagger | http://localhost:8080/swagger-ui.html |
| Ping del API | http://localhost:8080/api/ping |
| MariaDB | localhost:3306 (usuario y clave en `.env`) |

`GET /api/ping` recorre Controller, Service, Repository y la base de datos, y responde 200 con la versión de MariaDB. Si responde, la arquitectura está conectada de punta a punta.

Para evaluar la aplicación (credenciales de los 5 perfiles, recorrido por perfil y prueba desde el celular), sigue la [guía de ejecución para evaluadores](docs/version2/arquitectura-y-diseno/guia-ejecucion-evaluadores.md). También está disponible una **demo pública en AWS** en <https://hampi-muyu.98-89-184-58.sslip.io> (ver [despliegue en AWS](docs/version2/arquitectura-y-diseno/despliegue-aws.md)); la evaluación reproducible se puede ejecutar en Docker local o sobre la demo desplegada. Para instalar las herramientas en Windows y desarrollar en local, sigue [Primeros pasos](docs/primeros-pasos.md).

## Verificación antes de un Pull Request

Son los mismos pasos que corre el CI en GitHub Actions:

```bash
# Back (en Windows: .\mvnw.cmd verify)
cd backend
./mvnw verify

# Front
cd frontend
npm ci
npm run lint
npm run test:run
npm run build
```

`./mvnw verify` usa Testcontainers, así que Docker Desktop debe estar abierto.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Back | Java 21, Spring Boot 4.1, Spring Data JPA, Spring Security (JWT), Flyway, springdoc (Swagger), MapStruct, Lombok |
| Front | React 19, TypeScript, Vite, React Router, Leaflet |
| Base de datos | MariaDB 11.4 |
| Pruebas | JUnit, Mockito, Testcontainers, JaCoCo, Vitest, Testing Library, MSW, Oxlint |
| Infraestructura | Docker Compose, Nginx, GitHub Actions, AWS Lightsail, CloudFormation, Caddy |

Las versiones exactas y las herramientas de cada fase del desarrollo están en [herramientas y tecnologías de V2](docs/version2/arquitectura-y-diseno/herramientas-y-tecnologias-v2.md).

## Estructura del repositorio

```
huertos-medicinales/
├── backend/                Spring Boot (ver docs/backend/estructura.md)
├── frontend/               React + Vite (ver docs/frontend/estructura.md)
├── docs/                   documentación del proyecto
│   ├── version1/           casos de uso, diagramas, casos de prueba y defectos de V1
│   └── version2/           requisitos, arquitectura, pruebas e informe de V2
├── .github/
│   ├── workflows/          CI del back y del front (corren solo si cambia su carpeta)
│   ├── ISSUE_TEMPLATE/     plantillas de caso de uso, requisito de calidad, defecto y tarea
│   └── pull_request_template.md
├── docker-compose.yml      MariaDB + API + front
├── .env.example
├── CONTRIBUTING.md         enlaces a las reglas de trabajo
└── AGENTS.md               reglas para asistentes de IA
```

## Documentación

Todo está en [`docs/`](docs/README.md):

| Área | Estructura | Ejecución | Errores comunes |
|---|---|---|---|
| Back | [estructura](docs/backend/estructura.md) | [ejecución](docs/backend/ejecucion.md) | [errores](docs/backend/errores-comunes.md) |
| Front | [estructura](docs/frontend/estructura.md) | [ejecución](docs/frontend/ejecucion.md) | [errores](docs/frontend/errores-comunes.md) |
| Base de datos | [estructura](docs/db/estructura.md) | [ejecución](docs/db/ejecucion.md) | [errores](docs/db/errores-comunes.md) |

Documentación de la V1:

| Carpeta | Contenido |
|---|---|
| [Casos de uso](docs/version1/casos_de_uso/) | Diagrama de casos de uso de la V1. |
| [Issues](docs/version1/issues/) | Respaldo de las Issues de cada caso de uso, por módulo. |
| [Diagramas](docs/version1/) | Clases del dominio (`diagramas_de_clases/`), C4 (`C4/`), modelo entidad-relación (`MER.puml`) y capas (`arquitectura-capas-ntier-mvc.puml`). |
| [Casos de prueba](docs/version1/casos_de_prueba/) y [defectos](docs/version1/defectos/) | Casos de prueba ejecutados y reporte de defectos de la V1. |

Documentación de la V2:

| Carpeta | Contenido |
|---|---|
| [Requisitos](docs/version2/requisitos/README.md) | Casos de uso, diagrama de casos de uso, matriz ISO/IEC 25010 y 25019 y requisitos de calidad (RNF). |
| [Arquitectura y diseño](docs/version2/arquitectura-y-diseno/README.md) | Arquitectura, herramientas y tecnologías, guía para evaluadores, despliegue en AWS y diagramas C4, de dominio y de base de datos. |
| [Pruebas y calidad](docs/version2/pruebas-y-calidad/README.md) | Casos de prueba, reporte de defectos y evaluación de calidad en uso. |
| [Issues](docs/version2/issues/README.md) | Respaldo de las Issues de cada caso de uso. |

Reglas de trabajo: [flujo con Git](docs/reglas/flujo-de-trabajo-git.md) · [commits](docs/reglas/estandar-commits.md) · [GitHub Issues](docs/reglas/estandar-issues.md) · [uso de IA](docs/reglas/uso-de-ia.md)

---

<p align="center">
  <img src="docs/assets/noctua-buho.png" alt="Logo de Noctua Solutions" width="64"><br>
  Desarrollado por <strong>Noctua Solutions</strong>
</p>
