# Casos de uso de la Versión 2

Índice de trazabilidad de los 16 casos de uso que entran en Hampi Muyu V2 (iteraciones C1 a C3). Cada fila enlaza la especificación respaldada en `docs/version2/issues/`, la Issue en GitHub y su paquete en el diagrama unificado [CU_Version2.puml](CU_Version2.puml). Los códigos coinciden con los que cita la [matriz ISO/IEC 25010 y 25019](matriz-iso-25010-25019.md).

Relacionados: [Diagrama de casos de uso V2](CU_Version2.puml) · [Matriz ISO/IEC 25010 y 25019](matriz-iso-25010-25019.md) · [Requisitos de calidad (RNF)](requisitos-calidad-rnf.md)

## 1. Casos de uso de V2

| # | Código | Caso de uso | Iter. | Actor principal | Paquete en el diagrama | Especificación | Issue | Migración |
|---|---|---|---|---|---|---|---|---|
| 1 | US-CU08 | Aceptar Términos, LOPDP y Reglas del Foro, y consultar el pie legal | C1 | Visitante y usuario autenticado | Usuarios y Solicitudes (US) | [US-CU08.md](../issues/Usuarios_Solicitudes/US-CU08.md) | [#162](https://github.com/DanMeraDev/huertos-medicinales/issues/162) | V16 |
| 2 | CP-CU09 | Gestionar y consultar fuentes de información y vista de Referencias | C1 | Técnico MSP y Visitante | Catálogo de Plantas (CP) | [CP-CU09.md](../issues/Cat%C3%A1logo_Plantas/CP-CU09.md) | [#163](https://github.com/DanMeraDev/huertos-medicinales/issues/163) | V17 |
| 3 | SA-CU11 | Checklist educativo (sin bloqueo) del saber ancestral | C1 | Responsable de Comunidad y Técnico MSP | Saberes Ancestrales y Calendario Lunar (SA) | [SA-CU11.md](../issues/Saber_Ancestral/SA-CU11.md) | [#164](https://github.com/DanMeraDev/huertos-medicinales/issues/164) | V15 |
| 4 | BO-CU04 | Registrar ingreso de herramienta o implemento | C1 | Responsable de Comunidad | Bodega de la Comunidad (BO) | [BO-CU04.md](../issues/Bodega/BO-CU04.md) | [#166](https://github.com/DanMeraDev/huertos-medicinales/issues/166) | V13 |
| 5 | BO-CU05 | Consultar inventario de herramientas e implementos | C1 | Responsable de Comunidad y Técnico MSP | Bodega de la Comunidad (BO) | [BO-CU05.md](../issues/Bodega/BO-CU05.md) | [#167](https://github.com/DanMeraDev/huertos-medicinales/issues/167) | — |
| 6 | BO-CU06 | Reducir cantidad de herramienta o implemento | C1 | Responsable de Comunidad | Bodega de la Comunidad (BO) | [BO-CU06.md](../issues/Bodega/BO-CU06.md) | [#168](https://github.com/DanMeraDev/huertos-medicinales/issues/168) | — |
| 7 | BO-CU07 | Registrar ingreso de abono orgánico o compost | C1 | Responsable de Comunidad | Bodega de la Comunidad (BO) | [BO-CU07.md](../issues/Bodega/BO-CU07.md) | [#169](https://github.com/DanMeraDev/huertos-medicinales/issues/169) | V14 |
| 8 | BO-CU08 | Consultar inventario de abonos orgánicos y compost | C1 | Responsable de Comunidad y Técnico MSP | Bodega de la Comunidad (BO) | [BO-CU08.md](../issues/Bodega/BO-CU08.md) | [#170](https://github.com/DanMeraDev/huertos-medicinales/issues/170) | — |
| 9 | BO-CU10 | Reducir cantidad de abono orgánico o compost | C1 | Responsable de Comunidad | Bodega de la Comunidad (BO) | [BO-CU10.md](../issues/Bodega/BO-CU10.md) | [#171](https://github.com/DanMeraDev/huertos-medicinales/issues/171) | — |
| 10 | HR-CU09 | Gestionar galería multimedia del huerto (0 a 10 fotos o videos de YouTube) | C2 | Responsable de Comunidad | Huerto Real y Actividades Internas (HR) | [HR-CU09.md](../issues/Huerto/HR-CU09.md) | [#195](https://github.com/DanMeraDev/huertos-medicinales/issues/195) | V18 |
| 11 | CM-CU09 | Consultar mapa interactivo del Ecuador y ficha comunitaria | C2 | Visitante | Comunidades y Miembros (CM) | [CM-CU09.md](../issues/Comunidades_Miembros/CM-CU09.md) | [#196](https://github.com/DanMeraDev/huertos-medicinales/issues/196) | — |
| 12 | GM-CU07 | Consultar ranking normalizado por voluntarios activos con filtros | C2 | Visitante | Gamificación (GM) | [GM-CU07.md](../issues/Gamificacion/GM-CU07.md) | [#197](https://github.com/DanMeraDev/huertos-medicinales/issues/197) | — |
| 13 | HR-CU10 | Consultar siembras y actualizar el estado del cultivo | C2 | Responsable de Comunidad | Huerto Real y Actividades Internas (HR) | [HR-CU10.md](../issues/Huerto/HR-CU10.md) | [#198](https://github.com/DanMeraDev/huertos-medicinales/issues/198) | — |
| 14 | FO-CU01 | Registrarse en el foro como `USUARIO_FORO` con aceptación legal | C3 | Visitante | Foro Comunitario (FO) | [FO-CU01.md](../issues/Foro/FO-CU01.md) | [#201](https://github.com/DanMeraDev/huertos-medicinales/issues/201) | V19 |
| 15 | FO-CU02 | Consultar el foro, crear hilos y responder | C3 | Visitante y usuario autenticado | Foro Comunitario (FO) | [FO-CU02.md](../issues/Foro/FO-CU02.md) | [#202](https://github.com/DanMeraDev/huertos-medicinales/issues/202) | — |
| 16 | FO-CU03 | Moderar el foro (filtro, límite de publicaciones, ocultar, Nota Oficial y suspender) | C3 | Técnico MSP y Sistema | Foro Comunitario (FO) | [FO-CU03.md](../issues/Foro/FO-CU03.md) | [#203](https://github.com/DanMeraDev/huertos-medicinales/issues/203) | — |

Resumen: 9 casos de uso en C1, 4 en C2 y 3 en C3. La columna **Migración** indica el script de Flyway que agrega el caso de uso (V13 a V19); "—" significa que reutiliza el esquema existente.

## 2. Diferido a V3

- **Huerto virtual 2D** (HV-CU01, Issue [#199](https://github.com/DanMeraDev/huertos-medicinales/issues/199) cerrada).
- **Asistente de IA en el foro** (LLM con RAG sobre el catálogo MSP): el foro de V2 es 100 % humano.
- **Pestaña de misiones o hitos MSP** en el ranking (GM-CU07).
- **Solicitar el registro de una planta nueva** por parte del Responsable de Comunidad; en V2 el catálogo lo gestiona solo el Técnico MSP.
- **Convertir una cuenta `USUARIO_FORO` en Responsable de Comunidad**; en V2 son cuentas independientes.
- **Editar o borrar publicaciones propias** en el foro.
- **Volver a mostrar publicaciones ocultas y reactivar cuentas suspendidas** desde la moderación.

La Farmacia Comunitaria sigue fuera del alcance del proyecto.
