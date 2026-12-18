# Evidencia de Cobertura y Calidad Backend — RNF-03 (#206)

- **Fecha:** 2026-12-14
- **Rama:** `refactor/206-rnf03-mantenibilidad-back`
- **Comando ejecutado:** `cd backend; .\mvnw.cmd verify`
- **Resultado de pruebas:** 867 pruebas ejecutadas, 0 fallos, 0 errores, 0 omitidas (`BUILD SUCCESS`).

## Cobertura JaCoCo (227 clases analizadas)

| Métrica | Cubierto | Total | Porcentaje | Umbral CI |
| :--- | ---: | ---: | ---: | :---: |
| Líneas (`LINE`) | 3051 | 3460 | **88.18 %** | ≥ 80.00 % |
| Instrucciones (`INSTRUCTION`) | 14971 | 16407 | **91.25 %** | — |
| Ramas (`BRANCH`) | 630 | 919 | **68.55 %** | — |
| Métodos (`METHOD`) | 650 | 715 | **90.91 %** | — |

El objetivo `jacoco:check` configurado en `backend/pom.xml` (`COVEREDRATIO >= 0.80` sobre `LINE` a nivel de `BUNDLE`) se cumplió durante la fase `verify` (`All coverage checks have been met`).

## Verificación de Javadoc y OpenAPI

- **Interfaces `com.huertos.service.*` (28 interfaces):** 100 % de las interfaces y métodos documentados con Javadoc (completado `GamificacionService`).
- **Controladores `com.huertos.controller.*` (31 controladores):** 100 % con anotación `@Tag` y `@Operation` en todos sus endpoints (completado `PingController`).
