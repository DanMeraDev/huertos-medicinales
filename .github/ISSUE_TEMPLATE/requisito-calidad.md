---
name: Requisito de Calidad (ISO 25010 / 25019)
about: RNF transversal trazable a ISO 25010 / 25019.
title: "RNF-NN: [Nombre del Requisito de Calidad]"
labels: ["calidad", "iso-25010"]
---

## 1. Norma y Subcaracterística

- **Norma:** ISO/IEC 25010:2023 (o 25019:2023)
- **Característica:** [Ej: Seguridad]
- **Subcaracterística:** [Ej: Integridad]
- **Iteración:** Iteración C[1-4]
- **Prioridad:** [imprescindible | importante]

## 2. Especificación Verificable y Alcance

- **Qué debe cumplirse:** [Regla concreta y medible]
- **Archivos / capas:** [Ej: nginx.conf, SecurityConfig]

## 3. Criterios de Aceptación y Evidencia QA

- [ ] Prueba automatizada o verificación reproducible.
- [ ] Evidencia en docs/version2/pruebas-y-calidad/.
- [ ] CI en verde (mvnw verify + lint/test/build).
