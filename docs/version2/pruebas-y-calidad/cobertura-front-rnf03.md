# Evidencia de Cobertura y Calidad Frontend — RNF-03 (#206)

- **Fecha:** 2026-12-14
- **Rama:** `refactor/206-rnf03-mantenibilidad-front` (base `develop` `cc2b665`, #238)
- **Comando ejecutado:** `cd frontend; npm run coverage`
- **Resultado de pruebas (local):** 772 pruebas ejecutadas, 769 superadas y 3 fallos locales preexistentes ajenos a RNF-03 (`plantasAdminApi.test.ts`: error `UND_ERR_REQ_CONTENT_LENGTH_MISMATCH` de undici/MSW en entorno Windows; `FormularioCrearPlanta.test.tsx`: 2 timeouts por saturación al ejecutar los 108 archivos jsdom en paralelo). La corrida local usó `--testTimeout=20000`; el pipeline `Frontend` de GitHub Actions sobre `develop` tras #238 está en verde.

## Cobertura Vitest (provider v8)

| Métrica | Cubierto | Total | Porcentaje | Umbral CI (RNF-03.5) |
| :--- | ---: | ---: | ---: | :---: |
| Sentencias (`statements`) | 4686 | 5490 | **85.35 %** | ≥ 75.00 % |
| Ramas (`branches`) | 2964 | 3772 | **78.57 %** | ≥ 75.00 % |
| Funciones (`functions`) | 1376 | 1604 | **85.78 %** | ≥ 75.00 % |
| Líneas (`lines`) | 4417 | 5127 | **86.15 %** | ≥ 75.00 % |

El umbral quedó activado en `frontend/vite.config.ts` (`coverage.thresholds` con mínimo 75 % en las cuatro métricas) y la corrida con el umbral activo no reportó errores de threshold. La métrica más ajustada es `branches` (78.57 %, margen de 3.57 puntos).

## Modularización de ConfiguracionHuertoView (RNF-03.1)

| Archivo | Líneas |
| :--- | ---: |
| `ConfiguracionHuertoView.tsx` (orquestador) | 290 |
| `SeccionTerreno.tsx` | 188 |
| `SeccionSuelo.tsx` | 92 |
| `SeccionCerramiento.tsx` | 73 |
| `huertoOpciones.ts` | 72 |
| `OpcionVisualBoton.tsx` | 21 |

Todos los archivos miden ≤ 300 líneas. La prueba existente `ConfiguracionHuertoView.test.tsx` (7 pruebas) no se modificó y pasa sin cambios.

## Lint (RNF-03.4)

- `npm run lint` (oxlint) termina con **0 errores y 0 advertencias**.
- Se limpiaron las advertencias `react(set-state-in-effect)` en `FichaMiembroModal.tsx`, `TablaMiembrosComunidad.tsx`, `CrearTalentoForm.tsx` y `SeccionChecklistPasos.tsx`, más las dos introducidas por #238 en `ModalMotivoModeracion.tsx` y `PanelModeracionForoView.tsx`, derivando los valores en render en lugar de copiar props al estado dentro de efectos.

## Verificación adicional

- Pruebas relacionadas con los archivos modificados: 69/69 superadas (`huerto-configuracion`, `miembros`, `talentos`, `actividades-ancestrales`, `foro` y `Layout`).
- `npm run build` termina sin errores.
