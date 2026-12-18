# Evaluación de Calidad en Uso — ISO/IEC 25019:2023 (Hampi Muyu V2)

Resultados oficiales de la prueba piloto de usabilidad, ausencia de riesgos y aceptabilidad ejecutada sobre **Hampi Muyu — Versión 2** en la aplicación desplegada (`https://hampi-muyu.98-89-184-58.sslip.io`), en cumplimiento de [matriz-iso-25010-25019.md](../requisitos/matriz-iso-25010-25019.md).

---

## 1. Información general de la prueba piloto

- **Fecha de ejecución:** 17/12/2026
- **Responsable QA:** Franciel Tipantuña (`QA Engineer & UX / ISO 25019`)
- **Entorno evaluado:** Aplicación desplegada en producción/nube (https://hampi-muyu.98-89-184-58.sslip.io)
- **Participantes:** 4 personas externas al desarrollo de las pantallas evaluadas

| ID | Participante | Contexto / Experiencia previa | Dispositivo utilizado |
|---|---|---|---|
| **P1** | Emily Perez | Sin experiencia previa | PC / Celular |
| **P2** | Andres Tapia | Sin experiencia previa | PC / Celular |
| **P3** | Alisson Tipantuña | Sin experiencia previa | PC / Celular |
| **P4** | Elizabeth Albán | Sin experiencia previa | PC / Celular |

---

## 2. Tareas evaluadas

| Código | Tarea | Ruta / Rol | Criterio de éxito |
|---|---|---|---|
| **T1** | Explorar el mapa interactivo del Ecuador, abrir una ficha comunitaria y revisar su galería | `/comunidades` (Visitante) | Ubica una comunidad en el mapa, abre su ficha y visualiza fotos/video |
| **T2** | Consultar una planta medicinal o saber ancestral y revisar sus contraindicaciones y fuente bibliográfica | `/plantas` o `/saberes` (Visitante) | Abre la ficha completa e identifica la fuente bibliográfica y advertencias |
| **T3** | Consultar el ranking normalizado y filtrar por tipo o diseño de huerto | `/rankings` (Visitante) | Aplica al menos un filtro y comprende el promedio por voluntarios activos |
| **T4** | Revisar el aviso educativo del foro y publicar una consulta o respuesta | `/foro/registro` o `/foro` (`USUARIO_FORO`) | Lee el aviso médico/reglas y logra publicar un hilo o respuesta |
| **T5** | Registrar una actividad ancestral con checklist MSP o actualizar el estado de una siembra | Panel privado (`RESPONSABLE_COMUNIDAD`) | Completa el registro o actualización recibiendo confirmación del sistema |

---

## 3. Beneficio: Efectividad y Eficiencia (ISO/IEC 25019)

> **Convención de efectividad:** `100 %` = Completada sin ayuda · `50 %` = Completada con ayuda mínima · `0 %` = No completada.  
> **Tiempo:** registrado en segundos (`s`) y su equivalente en minutos (`m:ss`).

### 3.1 Efectividad por participante y tarea

| Participante | T1 (Mapa/Galería) | T2 (Catálogo/Fuentes) | T3 (Ranking) | T4 (Foro) | T5 (Actividad/Siembra) | Efectividad individual |
|---|---|---|---|---|---|---|
| **P1 (Emily Perez)** | 100 % | 100 % | 100 % | 100 % | 50 % | **90.0 %** |
| **P2 (Andres Tapia)** | 100 % | 100 % | 100 % | 100 % | 100 % | **100.0 %** |
| **P3 (Alisson Tipantuña)** | 50 % | 100 % | 100 % | 100 % | 50 % | **80.0 %** |
| **P4 (Elizabeth Albán)** | 50 % | 100 % | 100 % | 50 % | 50 % | **70.0 %** |
| **Promedio por tarea** | **75.0 %** | **100.0 %** | **100.0 %** | **87.5 %** | **62.5 %** | **85.0 % global** |

### 3.2 Eficiencia (tiempo empleado por tarea)

| Participante | T1 (Mapa/Galería) | T2 (Catálogo/Fuentes) | T3 (Ranking) | T4 (Foro) | T5 (Actividad/Siembra) | Tiempo total |
|---|---|---|---|---|---|---|
| **P1 (Emily Perez)** | 120 s | 60 s | 120 s | 50 s | 180 s | **530 s (8m 50s)** |
| **P2 (Andres Tapia)** | 60 s | 50 s | 50 s | 120 s | 120 s | **400 s (6m 40s)** |
| **P3 (Alisson Tipantuña)** | 100 s | 120 s | 80 s | 100 s | 120 s | **520 s (8m 40s)** |
| **P4 (Elizabeth Albán)** | 120 s | 120 s | 120 s | 240 s | 240 s | **840 s (14m 00s)** |
| **Promedio por tarea** | **100.0 s (1m 40s)** | **87.5 s (1m 28s)** | **92.5 s (1m 33s)** | **127.5 s (2m 08s)** | **165.0 s (2m 45s)** | **572.5 s (9m 33s)** |

---

## 4. Satisfacción: Escala SUS (*System Usability Scale*)

Cada ítem se responde de **1** (*Totalmente en desacuerdo*) a **5** (*Totalmente de acuerdo*).

**Fórmula oficial SUS por participante:**
- Ítems impares (`Q1, Q3, Q5, Q7, Q9`): `puntaje - 1`
- Ítems pares (`Q2, Q4, Q6, Q8, Q10`): `5 - puntaje`
- **Puntaje SUS (0–100):** `(Suma de los 10 valores ajustados) × 2.5` *(Meta de referencia: ≥ 68)*.

| # | Afirmación SUS | P1 | P2 | P3 | P4 |
|---|---|---|---|---|---|
| **Q1** | Creo que me gustaría usar este sistema con frecuencia. | 4 | 4 | 4 | 5 |
| **Q2** | Encontré el sistema innecesariamente complejo. | 1 | 1 | 2 | 3 |
| **Q3** | Pensé que el sistema era fácil de usar. | 5 | 5 | 4 | 3 |
| **Q4** | Creo que necesitaría el apoyo de una persona técnica para poder usar este sistema. | 1 | 2 | 2 | 4 |
| **Q5** | Encontré que las distintas funciones del sistema estaban bien integradas. | 5 | 5 | 5 | 5 |
| **Q6** | Pensé que había demasiada inconsistencia en el sistema. | 1 | 1 | 2 | 1 |
| **Q7** | Imagino que la mayoría de las personas aprenderían a usar este sistema muy rápidamente. | 4 | 3 | 3 | 2 |
| **Q8** | Encontré el sistema muy incómodo o difícil de usar. | 1 | 1 | 1 | 2 |
| **Q9** | Me sentí muy seguro usando el sistema. | 5 | 4 | 4 | 3 |
| **Q10** | Necesité aprender muchas cosas antes de poder empezar a usar el sistema. | 1 | 4 | 2 | 4 |
| **Total SUS** | **Puntaje calculado (0–100)** | **95.0** | **80.0** | **77.5** | **60.0** |

- **Puntaje SUS promedio del piloto:** **78.13 / 100** *(Rango aceptable / bueno; supera el umbral estándar de `≥ 68`)*.

---

## 5. Ausencia de Riesgos y Aceptabilidad (ISO/IEC 25019)

Preguntas complementarias aplicadas al finalizar las tareas (escala **1** = *Nada claro / Nada confiable* a **5** = *Totalmente claro / Totalmente confiable*):

| Indicador evaluado | P1 | P2 | P3 | P4 | Promedio |
|---|---|---|---|---|---|
| **Ausencia de riesgos (Salud / LOPDP):** ¿Comprendió con claridad que la plataforma y el foro son educativos y no reemplazan la consulta médica, así como el uso de sus datos? | 5 | 5 | 5 | 3 | **4.50 / 5** |
| **Aceptabilidad (Confianza):** ¿Las fuentes bibliográficas y la insignia *Nota Oficial MSP* le generan confianza en la información presentada? | 5 | 5 | 3 | 3 | **4.00 / 5** |

### Incidentes de riesgo o confusión observados
- No se registraron incidentes de riesgo médico ni de privacidad: 3 de 4 participantes calificaron con `5/5` la claridad de los avisos educativos y LOPDP (promedio `4.50/5`).
- Las principales dificultades operativas se concentraron en **T5** (actividad ancestral con checklist MSP / siembra: `62.5 %` de efectividad y `165.0 s` promedio) y en **T1** (mapa y galería: `75.0 %` de efectividad).
- **P4 (Elizabeth Albán)** presentó tiempos más altos (`840 s` totales), menor efectividad (`70.0 %`) y puntaje SUS de `60.0` debido a menor costumbre con herramientas digitales por su edad, mientras que los participantes más jóvenes (`P1–P3`) obtuvieron puntajes SUS entre `77.5` y `95.0`.

---

## 6. Hallazgos de usabilidad y conclusiones

### Mejoras sugeridas por los participantes
1. En **Saberes Ancestrales**, incorporar imágenes de ejemplo de las actividades para que el proceso sea más comprensible y motive a crear comunidades.
2. En la **página principal**, mostrar más imágenes reales de cómo se ven los huertos para captar mayor atención visual.
3. Incluir un **video corto de presentación o un asistente guiado paso a paso** dentro del sistema para que personas adultas o con poca experiencia tecnológica puedan utilizar la plataforma sin barreras.

### Conclusión general (ISO/IEC 25019)
La Versión 2 de **Hampi Muyu** cumple satisfactoriamente con los criterios de Calidad en Uso de **ISO/IEC 25019:2023** sobre los 4 participantes evaluados: alcanza una **efectividad global del 85.0 %** (`100 %` en catálogo/fuentes **T2** y ranking **T3**), un **tiempo promedio total de 9 min 33 s (`572.5 s`)**, un **puntaje SUS promedio de 78.13 / 100** (superior al umbral aceptable de `68`), **`4.50 / 5`** en ausencia de riesgos y **`4.00 / 5`** en aceptabilidad/confianza. Como mejora prioritaria para la Versión 3 se recomienda incorporar acompañamiento guiado paso a paso para usuarios adultos mayores y mayor apoyo visual en portada y saberes ancestrales.
