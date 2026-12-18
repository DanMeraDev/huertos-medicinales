# Auditoría Lighthouse Accessibility y Matriz WCAG 2.1 AA (`RNF-04`)

Evidencia de la auditoría de accesibilidad ejecutada con **Lighthouse** (modo móvil y escritorio) sobre el compilado de producción (`vite build` + `vite preview`) tras los ajustes de contraste y marcado semántico (`#207`).

## 1. Resultados Lighthouse Accessibility (umbral ≥ 90)

| Ruta | Vista | Móvil | Escritorio | Reportes HTML |
|---|---|---|---|---|
| `/` | Inicio | 100 | 100 | [inicio-mobile](inicio-mobile.report.html) · [inicio-desktop](inicio-desktop.report.html) |
| `/comunidades` | Directorio y Mapa Ecuador (`CM-CU09`) | 100 | 100 | [comunidades-mobile](comunidades-mobile.report.html) · [comunidades-desktop](comunidades-desktop.report.html) |
| `/catalogo-plantas` | Catálogo de Plantas | 100 | 97 | [catalogo-mobile](catalogo-mobile.report.html) · [catalogo-desktop](catalogo-desktop.report.html) |
| `/referencias` | Referencias Bibliográficas (`CP-CU09`) | 100 | 100 | [referencias-mobile](referencias-mobile.report.html) · [referencias-desktop](referencias-desktop.report.html) |
| `/saberes-ancestrales` | Saberes Ancestrales | 94 | 94 | [saberes-mobile](saberes-mobile.report.html) · [saberes-desktop](saberes-desktop.report.html) |
| `/calendario-lunar` | Calendario Lunar | 96 | 96 | [calendario-mobile](calendario-mobile.report.html) · [calendario-desktop](calendario-desktop.report.html) |
| `/ranking/comunidades` | Ranking Normalizado (`GM-CU07`) | 96 | 96 | [ranking-mobile](ranking-mobile.report.html) · [ranking-desktop](ranking-desktop.report.html) |
| `/foro` | Foro Comunitario (`FO-CU02`) | 100 | 100 | [foro-mobile](foro-mobile.report.html) · [foro-desktop](foro-desktop.report.html) |
| `/login` | Inicio de sesión | 100 | 100 | [login-mobile](login-mobile.report.html) · [login-desktop](login-desktop.report.html) |

## 2. Ajustes WCAG 2.1 AA aplicados en `#207`

- **Contraste de color (`>= 4.5:1` texto normal):**
  - `frontend/src/index.css`: `--text-secondary` ajustado de `#6A6E64` a `#595D54` y `--color-accent-dark` de `#D96C00` a `#B35000`.
  - `frontend/src/features/inicio/HeroInicio.css` y `CtaComunidadInicio.css`: botones CTA con fondo `var(--color-accent-dark)` y texto `#ffffff` (subiendo `/` de 95 a **100/100** en Lighthouse).
- **Atributo de idioma en kichwa (`lang="qu"`):**
  - `frontend/src/features/calendario-lunar/VisorFaseLunar.tsx`: agregado `lang="qu"` en `fase.nombreKichwa` (completando la cobertura junto a plantas y saberes ancestrales).

## 3. Verificación responsive, teclado y compatibilidad

- **Teclado y modales:** `Modal` y `BottomSheet` con `role="dialog"`, `aria-modal="true"`, cierre con `Escape` y retorno de foco al elemento disparador; `VisorGaleriaHuerto` y `MapaComunidadesEcuador` navegables por teclado (`ArrowLeft`/`ArrowRight`, `Enter`/`Espacio`).
- **Responsive sin desbordamiento:** validado en diseño mobile-first desde `360px` hasta `1920px` (puntos de corte `360px`, `768px`, `1024px`, `1920px`).
- **Sin dependencia WebGL:** mapa territorial y mapa nacional basados en **Leaflet 2D** (sin `iframe` ni WebGL, cierre de `DEF-31`), compatibles con Chrome, Edge, Firefox y Safari aun con aceleración por hardware desactivada.
