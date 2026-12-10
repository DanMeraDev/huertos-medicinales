---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "CM-CU09: Mapa interactivo del Ecuador con huertos (Leaflet), ficha comunitaria, visor de galería y cierre de DEF-31"
labels: ["caso-de-uso", "back", "front", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `CM-CU09`
* **Iteración:** `Iteración C2`
* **Actor Principal:** `Visitante / Voluntario (Modo Libre, sin cuenta)`. También lo usan, con la misma vista pública, el `Responsable de Comunidad` y el `Técnico MSP` con sesión iniciada.
* **Descripción:** `Transforma la consulta pública de comunidades (/comunidades) en un Mapa Interactivo del Ecuador hecho con Leaflet (sin WebGL), con Kinti como guía y un marcador ("bombita") por cada huerto comunitario activo. Al pulsar una "bombita" se abre una ventana emergente con 1 elemento multimedia destacado del huerto a la izquierda (o Kinti si todavía no tiene multimedia), la ficha informativa de la comunidad a la derecha y, abajo, el botón "Ver galería completa" para recorrer en carrusel todas sus fotos y videos (VisorGaleriaHuerto). Además reemplaza el <iframe> de OpenStreetMap de MapaComunidadModal.tsx por Leaflet, con lo que se cierra el defecto DEF-31 de la V1.`
* **Dependencias:** `Evoluciona CM-CU02 (DirectorioComunidadesPage.tsx, ComunidadPublicoController.java). Consume HR-CU09 (#195): GET /api/publico/comunidades/{comunidadId}/galeria y el componente compartido VisorGaleriaHuerto.tsx de frontend/src/components/. Reutiliza leaflet y MapaUbicacion.tsx, que ya existen en el repositorio.`

### Precondiciones
1. `El visitante accede a /comunidades sin iniciar sesión (rutas /api/publico/** con permitAll() en SecurityConfig.java).`
2. `Existen comunidades activas (activa = true) con su huerto asociado (comunidades, huertos, comunidad_miembros y huerto_multimedia de la V18). Las coordenadas del mapa son las del huerto (huertos.latitud y huertos.longitud, NOT NULL en la V4).`

### Postcondiciones
1. `Operación de solo lectura: no modifica la base de datos.`
2. `El visitante explora las comunidades activas en el mapa del Ecuador desde cualquier navegador, aunque no tenga aceleración por hardware ni WebGL (DEF-31 cerrado).`
3. `Al pulsar una comunidad en el mapa o en el listado, el visitante ve su ficha informativa y su multimedia destacada, y puede recorrer la galería completa en carrusel.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

1. El **Visitante** entra a **"`Comunidades`"** (`/comunidades`) desde la barra de navegación (`Layout.tsx`) o desde la página de inicio.
2. El **Sistema** consulta `GET /api/publico/comunidades` y muestra la vista (sin buscador por nombre), en este orden:
   - **Cabecera con Kinti:** tarjeta de bienvenida con `<KintiGuia variante="dia" tamano="md" />`, el mensaje exacto *"Todos estos huertos están sembrando sus plantas, mira sus cultivos, enamórate y decide comenzar tu comunidad."* y el botón **"`Solicitar crear mi comunidad`"**, que lleva a `/solicitar-comunidad`.
   - **Filtros del mapa:**
     - **Provincia:** "Todas las provincias" más las provincias presentes en los datos.
     - **Tipo de huerto:** "Todos", "Básico" (`BASICO`) e "Integral" (`INTEGRAL`).
     - Contador exacto: *"Mostrando {n} de {total} huertos"*.
   - **Mapa interactivo del Ecuador en grande (`MapaComunidadesEcuador.tsx`):** mapa Leaflet centrado en Ecuador (`[-1.5, -78.5]`, `zoom: 6`, `minZoom: 5`, límites `[-5.2, -92.4]` a `[2, -75]`), con la atribución *"© OpenStreetMap"* visible.
     - Hay una **"bombita"** (`L.divIcon`) por cada comunidad activa con coordenadas válidas.
     - Cada bombita tiene un tooltip con el nombre de la comunidad, puede alcanzarse con el teclado y su nombre accesible es el de la comunidad.
   - **Listado accesible (debajo del mapa):** todas las comunidades filtradas, incluidas las que no aparecen en el mapa, con dos botones por comunidad:
     - **"`Ver ficha`"**: abre `FichaComunidadMapaModal`.
     - **"`Ver en el mapa`"**: abre `MapaComunidadModal` con Leaflet.
3. El **Visitante** elige un filtro. El **Sistema** actualiza a la vez los marcadores del mapa, el listado y el contador.
4. El **Visitante** pulsa una **"bombita"** del mapa, o **"`Ver ficha`"** en el listado.
5. El **Sistema** abre la ventana emergente `FichaComunidadMapaModal.tsx` (sobre `Modal.tsx`). Mientras consulta `GET /api/publico/comunidades/{id}/galeria`, el panel izquierdo muestra *"Cargando multimedia…"* y el botón "Ver galería completa" queda deshabilitado. La ventana tiene 2 columnas en escritorio y se apila en móvil desde 360px:
   - **Izquierda (multimedia destacada, 1 elemento):**
     - Si la galería tiene al menos 1 elemento, muestra el **primero** según `orden ASC`:
       - si es `FOTO`, la imagen vía `urlFoto(rutaFoto)` con `alt` (la `descripcion` o *"Fotografía del huerto de {nombre}"*);
       - si es `YOUTUBE`, la vista previa embebida `https://www.youtube-nocookie.com/embed/{youtubeVideoId}`, reproducible al pulsarla y con `title` en el `iframe`.
     - Si la galería tiene **0** elementos, muestra `<KintiGuia variante="vacio" tamano="md" />` con el mensaje exacto *"Esta comunidad aún no ha subido multimedia"*.
   - **Derecha (ficha informativa de la comunidad):**
     - Nombre de la comunidad (`nombre`)
     - Responsable (`nombreResponsable`)
     - Miembros activos (`totalMiembros`, con `Insignia`)
     - Ubicación: `provincia`, `parroquia`, `direccion` y `altitudMsnm` (mostrada como "{n} msnm")
     - Características del huerto, con etiquetas legibles:
       - `tipoHuerto`: "Básico" / "Integral";
       - `disenoPrincipal`: "En tierra" / "Vertical" / "Colgante" / "En piso";
       - `tipoCerca`: "Cerca viva" / "Material natural" / "Material reciclado" / "Material metálico" / "Convencional". Si `tipoCerca` es `null`, esa línea no se muestra.
     - Contacto público de la comunidad: `telefonoContacto` como enlace `tel:` y `correoContacto` como enlace `mailto:`.
   - **Abajo (acciones):** botón **"`Ver galería completa`"** (`Boton variante="primario"`, habilitado solo si la galería cargó y tiene al menos 1 elemento) y botón **"`Cerrar`"**.
6. El **Visitante** pulsa **"`Ver galería completa`"**.
7. El **Sistema** muestra el carrusel con el componente compartido **`VisorGaleriaHuerto`** (`frontend/src/components/VisorGaleriaHuerto.tsx`, creado en #195):
   - flechas **"Anterior"** (izquierda) y **"Siguiente"** (derecha), también con `ArrowLeft` y `ArrowRight`;
   - indicador de posición (`1 / N`) y la descripción, si existe;
   - en el centro, la fotografía o la vista previa del video de YouTube, reproducible al pulsarla;
   - el botón **"`Volver a la ficha`"**, que regresa a la ficha de la comunidad.
8. El **Visitante** pulsa **"`Cerrar`"** o la tecla `Esc`. El **Sistema** cierra la ventana y devuelve el foco a la "bombita" o al botón que la abrió.

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **2a. No hay comunidades activas registradas (`GET` devuelve `[]`):**
  - **Comportamiento:** Se muestra `<KintiGuia variante="vacio" tamano="lg" />` con el mensaje exacto *"Aún no se han registrado comunidades en la red. ¡Sé el primero en sembrar la tuya!"* y el botón hacia `/solicitar-comunidad`.
* **2b. Falla la carga del directorio (error de red o del servidor):**
  - **Comportamiento:** En lugar del mapa y el listado se muestra *"No se pudieron cargar las comunidades. Intenta de nuevo."* con el botón **"`Reintentar`"**. La cabecera con Kinti y el botón "Solicitar crear mi comunidad" siguen visibles.
* **2c. No cargan las teselas del mapa (sin conexión a internet o servicio de OpenStreetMap caído):**
  - **Comportamiento:** Ante el evento `tileerror` de Leaflet, se muestra sobre el mapa el aviso *"No se pudo cargar el mapa. Puedes ver las comunidades en el listado."*. El listado accesible y las fichas siguen funcionando.
* **2d. Comunidad sin huerto asociado o con coordenadas fuera de los límites del mapa:**
  - **Condición:** El directorio devuelve `latitud` o `longitud` en `null` (comunidad sin huerto) o un punto fuera de los límites del Ecuador definidos para el mapa (por ejemplo, `0, 0`).
  - **Comportamiento:** No se dibuja su "bombita" y el mapa no se rompe. La comunidad sigue en el listado accesible con su botón "Ver ficha". Su botón "Ver en el mapa" abre `MapaComunidadModal` con el mensaje exacto *"Ubicación en mapa en proceso de georreferenciación"*.
* **3a. Los filtros no tienen coincidencias:**
  - **Comportamiento:** El mapa se queda sin marcadores, centrado en Ecuador. El contador indica *"Mostrando 0 de {total} huertos"* y se muestra el aviso *"No se encontraron comunidades con los filtros seleccionados"* junto al botón **"`Limpiar filtros`"**, que vuelve a "Todas las provincias" y "Todos".
* **5a. La comunidad no tiene multimedia (la galería devuelve `[]`):**
  - **Comportamiento:** El panel izquierdo muestra `<KintiGuia variante="vacio" tamano="md" />` con *"Esta comunidad aún no ha subido multimedia"*, y el botón "Ver galería completa" queda deshabilitado.
* **5b. Falla la petición de la galería (error de red o del servidor):**
  - **Comportamiento:** El panel izquierdo muestra `<KintiGuia variante="alerta" tamano="md" />` con el mensaje exacto *"Este contenido no está disponible en este momento :("*. El botón "Ver galería completa" queda deshabilitado y la ficha de la derecha se muestra igual.
* **5c / 7a. Una foto no carga o un video no está disponible:**
  - **Comportamiento:** Tanto en la multimedia destacada de la ficha como en el carrusel (`VisorGaleriaHuerto`), si una imagen falla (`onError`) o un video no puede cargarse, en lugar de ese elemento se muestra `<KintiGuia variante="alerta" tamano="md" />` con *"Este contenido no está disponible en este momento :("*. En el carrusel se puede seguir pasando a los demás elementos.
* **Regla de negocio:**
  - Ni el mapa principal (`MapaComunidadesEcuador.tsx`) ni `MapaComunidadModal.tsx` usan `<iframe>` ni WebGL: los dos usan Leaflet con teselas 2D (`https://tile.openstreetmap.org/{z}/{x}/{y}.png`) y la atribución *"© OpenStreetMap"*. Así funcionan en Chrome, Edge, Firefox y Safari sin aceleración por hardware (cierre de DEF-31).
  - Solo aparecen las comunidades activas.
  - El teléfono y el correo mostrados son el contacto público de la comunidad, ya visible en el directorio de la V1 (CM-CU02).

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Componente compartido reutilizado (`frontend/src/components/`):**
  - `VisorGaleriaHuerto.tsx` (de `#195`): conectado en `FichaComunidadMapaModal.tsx` al pulsar `"Ver galería completa"`.
  - `MapaUbicacion.tsx` (existente, props `latitud`, `longitud`, `etiqueta`, `limites`): reutilizado en modo solo lectura dentro de `MapaComunidadModal.tsx` para eliminar el `<iframe>` (cierre de **DEF-31**).
  - `KintiGuia.tsx`, `Modal.tsx`, `Boton.tsx`, `Selector.tsx`, `Insignia.tsx`.
- [x] **Feature Comunidades Público (`frontend/src/features/comunidades-publico/`):**
  - `comunidadesPublicoApi.ts`:
    - Extender `DirectorioComunidadResponse` agregando:
      - `tipoHuerto: 'BASICO' | 'INTEGRAL' | null`
      - `disenoPrincipal: 'EN_TIERRA' | 'VERTICAL' | 'COLGANTE' | 'EN_PISO' | null`
      - `tipoCerca: string | null`
      - `totalMediosGaleria: number`
    - Agregar `MedioGaleriaPublica` (misma estructura de `MedioHuertoResponse`) y `obtenerGaleriaPublicaComunidad(comunidadId: number): Promise<MedioGaleriaPublica[]>` → `apiGet('/publico/comunidades/' + comunidadId + '/galeria')`.
  - `MapaComunidadesEcuador.tsx` + `.css`: mapa Leaflet 2D centrado en Ecuador (`[-1.5, -78.5]`, `zoom: 6`, `minZoom: 5`, límites `[-5.2, -92.4]` a `[2, -75]`), atribución visible `"© OpenStreetMap"`, escucha del evento `tileerror` para mostrar sobre el mapa *"No se pudo cargar el mapa. Puedes ver las comunidades en el listado."*, marcadores estilizados (`L.divIcon`) con tooltip y nombre accesible de cada comunidad alcanzables por teclado, filtros por provincia y tipo de huerto (`BASICO` → `"Básico"`, `INTEGRAL` → `"Integral"`), contador *"Mostrando {n} de {total} huertos"* y estado sin coincidencias con `"Limpiar filtros"`.
  - `FichaComunidadMapaModal.tsx` + `.css`: ventana emergente (`Modal`) de 2 columnas responsivas desde 360px con cierre por `Esc` y devolución de foco al elemento origen; estado `"Cargando multimedia…"` mientras consulta la galería (`"Ver galería completa"` deshabilitado); izquierda: primer medio (`alt` en foto / `title` en `iframe` de `youtube-nocookie.com`) o `<KintiGuia variante="vacio" />` (*"Esta comunidad aún no ha subido multimedia"*) o `<KintiGuia variante="alerta" />` (*"Este contenido no está disponible en este momento :("*) si falla; derecha: ficha con etiquetas legibles de `tipoHuerto`, `disenoPrincipal` (`"En tierra"`, `"Vertical"`, `"Colgante"`, `"En piso"`) y `tipoCerca` (`"Cerca viva"`, `"Material natural"`, `"Material reciclado"`, `"Material metálico"`, `"Convencional"`, omitiendo la línea si es `null`), contacto público con `tel:` y `mailto:`; abajo: `"Ver galería completa"` que abre `VisorGaleriaHuerto` (con botón `"Volver a la ficha"`) y `"Cerrar"`.
  - `MapaComunidadModal.tsx`: reemplazar el `<iframe src={osmEmbedUrl} />` por `<MapaUbicacion latitud={String(comunidad.latitud)} longitud={String(comunidad.longitud)} etiqueta={...} />`, cerrando **DEF-31**, y mostrar *"Ubicación en mapa en proceso de georreferenciación"* si no tiene huerto o sus coordenadas están fuera de los límites del mapa (paso 2d).
  - `DirectorioComunidadesTabla.tsx`: actualizar para mostrar la cabecera con Kinti, el `MapaComunidadesEcuador` como protagonista superior, estados de vacío (*"Aún no se han registrado comunidades en la red. ¡Sé el primero en sembrar la tuya!"*) y error del directorio (*"No se pudieron cargar las comunidades. Intenta de nuevo."* + `"Reintentar"`), y el listado accesible inferior con los botones `"Ver ficha"` (`FichaComunidadMapaModal`) y `"Ver en el mapa"` (`MapaComunidadModal`), conservando CTA a `/solicitar-comunidad`.
- [x] **Mocks MSW (`frontend/src/test/mocks/handlers.ts`):**
  - Actualizar `mockDirectorioComunidades` con `tipoHuerto`, `disenoPrincipal`, `tipoCerca`, `totalMediosGaleria` y asegurar handler de `GET */api/publico/comunidades/:comunidadId/galeria`.
- [x] **Página (`frontend/src/pages/DirectorioComunidadesPage.tsx`):**
  - Mantiene ruta pública `/comunidades` en `App.tsx`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controller (`com.huertos.controller.ComunidadPublicoController.java`):**
  - Mantiene `GET /api/publico/comunidades` → `200 OK` `List<DirectorioComunidadResponse>` (con los 4 campos nuevos del huerto y conteo de galería).
  - *(El endpoint `GET /api/publico/comunidades/{comunidadId}/galeria` se define en `HR-CU09` `#195` sobre este mismo controller).*
- [x] **DTO (`com.huertos.dto.DirectorioComunidadResponse.java`):**
  - Extender el `record` existente conservando todos los campos previos:
    ```java
    public record DirectorioComunidadResponse(
            Long id,
            String nombre,
            String nombreResponsable,
            String telefonoContacto,
            String correoContacto,
            Integer totalMiembros,
            String provincia,
            String parroquia,
            String direccion,
            BigDecimal latitud,
            BigDecimal longitud,
            Integer altitudMsnm,
            TipoHuerto tipoHuerto,
            DisenoPrincipal disenoPrincipal,
            TipoCerca tipoCerca,
            int totalMediosGaleria
    ) {}
    ```
- [x] **Service (`com.huertos.service.impl.ComunidadServiceImpl.java`):**
  - Inyectar `HuertoMultimediaRepository` (de `#195`); en `obtenerDirectorioPublico()` calcular `int totalMediosGaleria = huerto != null ? (int) huertoMultimediaRepository.countByHuertoId(huerto.getId()) : 0;` y pasarlo al mapper.
- [x] **Mapper (`com.huertos.mapper.ComunidadMapper.java`):**
  - Actualizar `toDirectorioResponse(Comunidad comunidad, String nombreResponsable, int totalMiembros, Huerto huerto, int totalMediosGaleria)` mapeando `huerto.tipoHuerto`, `huerto.disenoPrincipal`, `huerto.tipoCerca` y `totalMediosGaleria`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [ ] **Migración Flyway:** No requiere migración nueva. Consume `comunidades`, `huertos`, `comunidad_miembros` (`V2`, `V4`) y `huerto_multimedia` (`V18` de `#195`).
- [x] **Entidades JPA existentes:** `Comunidad.java`, `Huerto.java`, `TipoHuerto.java`, `DisenoPrincipal.java`, `TipoCerca.java`, `HuertoMultimedia.java`.

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Cabecera clara con Kinti y mensajes exactos de la Sec. 3 para cada estado: vacío, error con "Reintentar", sin resultados con "Limpiar filtros", mapa sin teselas y galería sin multimedia.
  - "Bombitas" alcanzables con teclado y con el nombre de la comunidad como nombre accesible.
  - Listado accesible debajo del mapa como alternativa completa para teclado y lector de pantalla.
  - Ventana emergente con foco atrapado, cierre con `Esc` y devolución del foco al elemento que la abrió.
  - `alt` en las fotos y `title` en los `iframe` de YouTube.
  - Enums mostrados con etiquetas legibles y filtros con `<label>`.
  - Contraste WCAG AA y vista responsive desde 360px.
- [x] **Seguridad (Confidencialidad / Integridad):**
  - Endpoints públicos de solo lectura (`permitAll`), sin exponer cédulas, fechas de nacimiento ni entidades JPA (la API devuelve `record` Response).
  - Solo se muestra el contacto público de la comunidad, el mismo del directorio de la V1.
  - Los videos se embeben solo vía `youtube-nocookie.com/embed/{youtubeVideoId}`, y las descripciones se muestran como texto plano (anti-XSS).
- [x] **Fiabilidad (Tolerancia a fallos):**
  - `@Transactional(readOnly = true)`.
  - Las comunidades sin huerto o con coordenadas fuera de los límites no rompen el mapa.
  - Si fallan las teselas, el listado sigue operativo; si falla el directorio, "Reintentar"; si falla la galería, se muestra la ficha igual.
  - Si falla una imagen o un video, Kinti muestra *"Este contenido no está disponible en este momento :("*.
- [x] **Flexibilidad / Adaptabilidad (cierre de DEF-31):**
  - Se elimina por completo el `<iframe>` de OpenStreetMap: el mapa Leaflet 2D funciona en Chrome, Edge, Firefox y Safari sin WebGL ni aceleración por hardware, con la atribución *"© OpenStreetMap"* que exige la licencia de las teselas.
- [x] **Mantenibilidad:**
  - Reutiliza `MapaUbicacion` y `VisorGaleriaHuerto` de `components/` sin duplicar la inicialización de Leaflet ni el carrusel.
  - Las etiquetas legibles de los enums se definen una sola vez dentro de `features/comunidades-publico/`, sin importar tipos de otras features (regla de `AGENTS.md`).
  - Sin código muerto ni comentarios obvios.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Cabecera con Kinti y Mapa protagonista:** Al abrir `/comunidades` sin sesión, se muestra a Kinti con *"Todos estos huertos están sembrando sus plantas, mira sus cultivos, enamórate y decide comenzar tu comunidad."* y justo debajo el mapa del Ecuador en grande con una "bombita" por cada huerto georreferenciado.
- [ ] **CA-02 Filtros del mapa:** Filtrar por provincia o por tipo de huerto (`Básico` / `Integral`) actualiza los marcadores y el contador (*"Mostrando {n} de {total} huertos"*); cuando no hay coincidencias muestra *"Mostrando 0 de {total} huertos"*, *"No se encontraron comunidades con los filtros seleccionados"* y **"Limpiar filtros"**.
- [ ] **CA-03 Ventana emergente al hacer clic en una "bombita" (con multimedia):** Muestra *"Cargando multimedia…"* mientras consulta la galería; luego muestra a la izquierda el primer medio (foto o previa embebida de YouTube), a la derecha la ficha (comunidad, responsable, miembros activos, ubicación, datos del huerto con etiquetas legibles y contacto `tel:`/`mailto:`) y abajo el botón **"Ver galería completa"**.
- [ ] **CA-04 Ventana emergente sin multimedia:** Si la comunidad tiene 0 medios, a la izquierda aparece Kinti diciendo *"Esta comunidad aún no ha subido multimedia"* y no se habilita el botón de galería completa.
- [ ] **CA-05 Carrusel de galería completa:** Al pulsar **"Ver galería completa"** se abre `VisorGaleriaHuerto` con botón **"Volver a la ficha"**, flechas izquierda/derecha, fotos y vista previa reproducible de videos de YouTube; si un contenido falla, Kinti dice *"Este contenido no está disponible en este momento :("*.
- [ ] **CA-06 Cierre de DEF-31:** `MapaComunidadModal.tsx` renderiza Leaflet sin `<iframe>`; tanto el mapa principal como el modal muestran atribución *"© OpenStreetMap"* y funcionan con aceleración por hardware desactivada en Chrome/Firefox/Edge.
- [ ] **CA-07 Comunidad sin huerto o fuera de límites:** Si una comunidad no tiene huerto o tiene coordenadas fuera de los límites del Ecuador (por ejemplo, `0, 0`), no rompe el mapa principal, sigue en el listado accesible inferior con **"Ver ficha"** y su botón **"Ver en el mapa"** abre `MapaComunidadModal` con el mensaje *"Ubicación en mapa en proceso de georreferenciación"*.
- [ ] **CA-08 Error del directorio:** Si falla la carga del directorio, muestra *"No se pudieron cargar las comunidades. Intenta de nuevo."* con el botón **"Reintentar"**, manteniendo visibles la cabecera de Kinti y el botón hacia `/solicitar-comunidad`.
- [ ] **CA-09 Teselas del mapa caídas (`tileerror`):** Si no cargan las teselas de OpenStreetMap (`tileerror`), se muestra sobre el mapa *"No se pudo cargar el mapa. Puedes ver las comunidades en el listado."* y el listado accesible junto con las fichas siguen operativos.
- [ ] **CA-10 Fallo de galería en la ficha:** Si falla la petición `GET /api/publico/comunidades/{id}/galeria`, el panel izquierdo muestra *"Este contenido no está disponible en este momento :("*, **"Ver galería completa"** queda deshabilitado y la ficha derecha se muestra igual.
- [ ] **CA-11 Accesibilidad y foco:** Las "bombitas" son accesibles por teclado, el modal cierra con `Esc` devolviendo el foco al marcador origen, las fotos tienen `alt` y los `iframe` tienen `title`.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/ComunidadServiceImplTest.java`):** Actualizada para verificar que `obtenerDirectorioPublico()` devuelve `tipoHuerto`, `disenoPrincipal`, `tipoCerca` y `totalMediosGaleria` (y `0` cuando no hay huerto o medios).
- [ ] **Prueba de Controlador (`backend/src/test/java/com/huertos/controller/ComunidadPublicoControllerTest.java`):** Verifica `200 OK` público con los nuevos campos JSON en `GET /api/publico/comunidades`.
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `MapaComunidadesEcuador.test.tsx`: renderizado con cabecera Kinti, atribución `"© OpenStreetMap"`, contador *"Mostrando {n} de {total} huertos"*, filtros provincia/tipo de huerto, estado sin resultados con `"Limpiar filtros"`, error del directorio con `"Reintentar"`, manejo de `tileerror` con listado operativo y selección de comunidad.
  - `FichaComunidadMapaModal.test.tsx`: estado `"Cargando multimedia…"`, vista con 1 multimedia + ficha + botón `"Ver galería completa"` que abre `VisorGaleriaHuerto` (con `"Volver a la ficha"`), vista sin multimedia con Kinti *"Esta comunidad aún no ha subido multimedia"*, fallo de carga de galería con ficha visible y fallback *"Este contenido no está disponible en este momento :("*, cierre con `Esc` y retorno de foco.
  - `MapaComunidadModal.test.tsx`: verifica que renderiza `MapaUbicacion` (Leaflet), muestra fallback para comunidad sin huerto/fuera de límites y NO contiene ningún `<iframe>` (regresión de DEF-31).
  - `DirectorioComunidadesTabla.test.tsx`: actualizado para verificar el nuevo mensaje de Kinti, el mapa protagonista y el listado accesible inferior con acciones `"Ver ficha"` / `"Ver en el mapa"` y CTA a `/solicitar-comunidad`.
