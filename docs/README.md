# Documentación

## Para empezar

- [Primeros pasos](primeros-pasos.md): instalación en Windows, `.env`, levantar todo con Docker.

## Por área

| Área | Estructura | Ejecución | Errores comunes |
|---|---|---|---|
| Back | [estructura](backend/estructura.md) | [ejecución](backend/ejecucion.md) | [errores](backend/errores-comunes.md) |
| Front | [estructura](frontend/estructura.md) | [ejecución](frontend/ejecucion.md) | [errores](frontend/errores-comunes.md) |
| Base de datos | [estructura](db/estructura.md) | [ejecución](db/ejecucion.md) | [errores](db/errores-comunes.md) |

## Documentación por versión

- **Versión 1 (`version1/`):** [casos de uso](version1/casos_de_uso/), [issues](version1/issues/), [diagramas C4](version1/C4/), [dominio](version1/diagramas_de_clases/), [MER](version1/MER.puml), [arquitectura en capas](version1/arquitectura-capas-ntier-mvc.puml), [casos de prueba](version1/casos_de_prueba/) y [defectos](version1/defectos/).
- **Versión 2 (`version2/`):**
  - [Requisitos](version2/requisitos/README.md): índice de 16 casos de uso, `CU_Version2.puml`, matriz ISO/IEC 25010 y 25019 y requisitos de calidad (`RNF-01` a `RNF-04`).
  - [Arquitectura y diseño](version2/arquitectura-y-diseno/README.md): documento de arquitectura V2, herramientas y tecnologías, guía para evaluadores, despliegue en AWS y diagramas C4, capas, dominio y MER.
  - [Pruebas y calidad](version2/pruebas-y-calidad/README.md): casos de prueba consolidados, reporte de defectos, evidencias Docker (`RNF-02`), coberturas (`RNF-03`) y auditoría Lighthouse (`RNF-04`).
  - [Issues](version2/issues/README.md): respaldo de las especificaciones de cada caso de uso de V2.
  - [Informe](version2/informe/README.md): ubicación del informe final `Proyecto-Version2-NoctuaSolutions.pdf`.

## Reglas de trabajo

- [Flujo de trabajo con Git](reglas/flujo-de-trabajo-git.md): ramas, Pull Requests, revisión y cierre de incrementos.
- [Estándar de commits](reglas/estandar-commits.md): formato de los mensajes y de los títulos de PR.
- [Estándar de GitHub Issues](reglas/estandar-issues.md): tipos, etiquetas, hitos, tablero y definición de terminado.
- [Uso de IA para escribir código](reglas/uso-de-ia.md): cómo debe quedar el código generado con IA en el back y el front.

## Estructura de esta carpeta

```
docs/
├── README.md                 este índice
├── primeros-pasos.md
├── backend/
│   ├── estructura.md
│   ├── ejecucion.md
│   └── errores-comunes.md
├── frontend/
│   ├── estructura.md
│   ├── ejecucion.md
│   └── errores-comunes.md
├── db/
│   ├── estructura.md
│   ├── ejecucion.md
│   └── errores-comunes.md
├── reglas/
│   ├── flujo-de-trabajo-git.md
│   ├── estandar-commits.md
│   ├── estandar-issues.md
│   └── uso-de-ia.md
├── version1/
│   ├── C4/
│   ├── casos_de_prueba/
│   ├── casos_de_uso/
│   ├── defectos/
│   ├── diagramas_de_clases/
│   ├── issues/
│   ├── MER.puml
│   └── arquitectura-capas-ntier-mvc.puml
└── version2/
    ├── requisitos/
    ├── arquitectura-y-diseno/
    ├── pruebas-y-calidad/
    ├── issues/
    └── informe/
```
