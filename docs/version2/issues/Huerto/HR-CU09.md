---
name: Caso de Uso
about: Especificación de caso de uso 1:1 con el análisis (PUDS) y diseño técnico exacto para el Agente de IA.
title: "HR-CU09: Gestionar galería multimedia del huerto (0 a 10 fotos locales o videos de YouTube)"
labels: ["caso-de-uso", "back", "front", "db", "imprescindible"]
---

## 1. Información General (PUDS)

* **Código:** `HR-CU09`
* **Iteración:** `Iteración C2`
* **Actor Principal:** `Responsable de Comunidad (gestiona la multimedia de su huerto)` y `Visitante / Técnico MSP (consulta públicamente la galería desde el Mapa del Ecuador en CM-CU09)`
* **Descripción:** `Permite al Responsable de Comunidad subir, visualizar y eliminar entre 0 y 10 elementos multimedia de su huerto real: fotografías locales (JPG, PNG o WEBP de hasta 5 MB) o videos de YouTube mediante su enlace. La gestión se hace dentro de la pantalla de configuración del huerto (/huerto/configuracion), organizada con dos pestañas accesibles: "Configuración del huerto" y "Multimedia del huerto". Los elementos quedan asociados al huerto de la comunidad y se exponen públicamente para el visor del Mapa Interactivo del Ecuador (CM-CU09).`
* **Dependencias:** `Extiende HR-CU03 (ConfiguracionHuertoPage.tsx). Reutiliza AlmacenamientoServiceImpl (agregando la subcarpeta "huertos"), FotoPublicoController (/api/publico/fotos/{subcarpeta}/{archivo}) y CargadorImagen.tsx. Provee el componente compartido VisorGaleriaHuerto.tsx en frontend/src/components/, que consume CM-CU09 (#196).`

### Precondiciones
1. `El usuario inició sesión con el rol RESPONSABLE_COMUNIDAD y tiene una comunidad con su huerto asociado (comunidades y huertos).`
2. `El volumen persistente fotos-data, configurado en app.fotos.directorio, está disponible para guardar la subcarpeta huertos/.`

### Postcondiciones
1. `Cada fotografía o video registrado queda en la tabla huerto_multimedia (máximo 10 elementos por huerto) con orden correlativo ascendente (max(orden) + 1). La tabla no tiene columna activo: el borrado es físico.`
2. `Las fotografías quedan guardadas en huertos/<uuid>.<ext>, con la extensión determinada por la firma de bytes. De los videos solo se guarda su youtube_video_id de 11 caracteres, nunca una URL arbitraria.`
3. `La galería queda disponible públicamente, ordenada por orden ASC, en GET /api/publico/comunidades/{comunidadId}/galeria.`

---

## 2. Escenario Básico (Flujo Principal Actor - Sistema)

### 2.1. Arquitectura de interfaz y accesibilidad (WCAG 2.1 AA)
En `ConfiguracionHuertoPage.tsx` (`/huerto/configuracion`) el espacio del huerto se organiza con **pestañas accesibles WAI-ARIA**: `role="tablist"`, `role="tab"` y `role="tabpanel"`; navegación con `ArrowLeft`, `ArrowRight`, `Home` y `End`; área táctil mínima de 44px; el mismo patrón de `PestanasBodega.tsx`. La pestaña activa se sincroniza con el parámetro `?seccion=multimedia`.
- **Pestaña 1 — "`Configuración del huerto`"** (activa por defecto): mantiene intacto `<ConfiguracionHuertoView />` (HR-CU03).
- **Pestaña 2 — "`Multimedia del huerto`"**: renderiza `<GaleriaHuertoView />`, que muestra el contador *"X de 10 elementos multimedia"* y dos bloques responsivos desde 360px:
  1. **Formulario de carga**, con un selector segmentado entre **"`Subir fotografía`"** y **"`Agregar video de YouTube`"**.
  2. **Galería del huerto**: cuadrícula de elementos cargados, vista en carrusel (`VisorGaleriaHuerto`) y eliminación con confirmación.
- La ruta `/huerto/galeria` redirige a `/huerto/configuracion?seccion=multimedia`.

### 2.2. Flujo A: Subir fotografía del huerto
1. El **Responsable de Comunidad** ingresa a **"`Configurar Huerto`"** (`/huerto/configuracion`) y selecciona la pestaña **"`Multimedia del huerto`"**.
2. El **Sistema** consulta `GET /api/comunidad/huerto/galeria` y muestra el contador (*"X de 10 elementos multimedia"*), el formulario de carga y la galería actual.
3. En **"`Subir fotografía`"**, el **Responsable** selecciona o arrastra una imagen con `CargadorImagen` (JPG, PNG o WEBP, máx. 5 MB) y puede escribir una `Descripción` (`descripcion`: texto, opcional, máx. 200 caracteres). Luego pulsa **"`Subir fotografía`"**.
4. El **Sistema** envía `POST /api/comunidad/huerto/galeria/fotos` (`multipart/form-data` con `archivo` y `descripcion` opcional).
5. El **Sistema** (backend):
   - obtiene el huerto de la comunidad del usuario autenticado desde el token, con bloqueo pesimista (`PESSIMISTIC_WRITE`);
   - verifica que tenga menos de 10 elementos, **antes** de guardar el archivo;
   - guarda la imagen con `AlmacenamientoService.guardar(archivo, "huertos")`, que valida tamaño y firma de bytes;
   - calcula `orden = max(orden) + 1` y registra la fila con `tipo = FOTO`, `ruta_foto = "huertos/<uuid>.<ext>"`, `youtube_video_id = null` y la fecha actual con `Clock`. Si el registro en la base falla después de guardar el archivo, el archivo se borra cuando la transacción se revierte (no quedan archivos huérfanos);
   - responde `201 Created` con `MedioHuertoResponse`.
6. El **Sistema** limpia el formulario, actualiza la galería y el contador, y muestra *"Fotografía agregada a la galería del huerto"*.

### 2.3. Flujo B: Agregar video de YouTube del huerto
1. En la pestaña **"`Multimedia del huerto`"**, el **Responsable** elige **"`Agregar video de YouTube`"**.
2. Escribe el `Enlace de YouTube` (`url`: obligatorio, máx. 500 caracteres) y puede escribir una `Descripción` (`descripcion`: opcional, máx. 200 caracteres). Luego pulsa **"`Agregar video`"**. Formatos admitidos:
   - `https://www.youtube.com/watch?v=<ID>`
   - `https://youtu.be/<ID>`
   - `https://www.youtube.com/shorts/<ID>`
3. El **Sistema** envía `POST /api/comunidad/huerto/galeria/videos` con `RegistrarVideoHuertoRequest`.
4. El **Sistema** (backend):
   - extrae y valida el identificador de 11 caracteres (`^[A-Za-z0-9_-]{11}$`);
   - adquiere bloqueo pesimista sobre el huerto, verifica el límite de 10 y que ese video no esté ya en la galería;
   - calcula `orden = max(orden) + 1` y guarda `tipo = YOUTUBE`, `ruta_foto = null`, `youtube_video_id = <ID>`;
   - responde `201 Created` con `MedioHuertoResponse`.
5. El **Sistema** agrega la tarjeta del video a la galería, actualiza el contador y muestra *"Video de YouTube agregado a la galería del huerto"*.

### 2.4. Flujo C: Visualizar y eliminar un elemento multimedia
1. En la cuadrícula, el **Responsable** pulsa **"`Ver en carrusel`"** sobre un elemento y se abre `VisorGaleriaHuerto` dentro de un `Modal`. El visor tiene flechas **"Anterior"** y **"Siguiente"**, navegación con teclado y el video embebido desde `https://www.youtube-nocookie.com/embed/{youtubeVideoId}`.
2. Para quitar un elemento, pulsa **"`Eliminar`"**. El **Sistema** abre un `Modal` de confirmación: *"¿Eliminar este elemento multimedia de la galería del huerto? Esta acción no se puede deshacer."*, con los botones **"`Confirmar`"** y **"`Cancelar`"**.
3. Al confirmar, el **Sistema** envía `DELETE /api/comunidad/huerto/galeria/{id}`. El backend:
   - valida que el elemento pertenezca a la comunidad del token;
   - borra físicamente el registro de `huerto_multimedia`;
   - si era `FOTO`, borra el archivo de disco **después de confirmar la transacción** (`afterCommit`). Si ese borrado falla, solo registra una advertencia en el log, sin revertir;
   - responde `204 No Content`.
4. El **Sistema** actualiza la galería y el contador, y muestra *"Elemento multimedia eliminado de la galería"*.

*(Nota de alcance V2: la galería siempre se ordena por `orden ASC`, según el orden de carga. En V2 no hay reordenamiento manual.)*

---

## 3. Escenarios Alternativos (Excepciones y Reglas de Negocio)

* **A-2a. Galería vacía (0 elementos):**
  - **Condición:** El huerto todavía no tiene fotos ni videos (`GET` devuelve `[]`).
  - **Comportamiento:** Se muestra `<KintiGuia variante="vacio" tamano="md" />` con el mensaje exacto *"Aún no hay fotos ni videos de este huerto."*. El contador indica *"0 de 10 elementos multimedia"*.
* **A-2b. Falla la carga de la galería (error de red o del servidor):**
  - **Comportamiento:** La pestaña muestra *"No se pudo cargar la multimedia del huerto. Intenta de nuevo."* con el botón **"`Reintentar`"**. La pestaña "Configuración del huerto" sigue funcionando.
* **A-3a / B-2a. Descripción de más de 200 caracteres (HTTP 400 Bad Request):**
  - **Comportamiento:** El campo no permite escribir más de 200 caracteres. Si la petición llega igual al backend, responde `400` con el mensaje exacto *"La descripción admite hasta 200 caracteres"*, que se muestra junto al campo sin borrar los demás datos. Aplica tanto a fotos como a videos.
* **A-5a / B-4a. Límite de 10 elementos alcanzado (HTTP 400 Bad Request):**
  - **Condición:** El huerto ya tiene 10 elementos en `huerto_multimedia`, también cuando llegan dos peticiones simultáneas (lo controla el `PESSIMISTIC_WRITE` sobre el huerto).
  - **Comportamiento:** El backend lanza `ReglaNegocioException` con el mensaje exacto *"La galería del huerto alcanzó el límite máximo de 10 elementos multimedia"*. En el frontend, con el contador en *"10 de 10 elementos multimedia"*, los botones de carga quedan deshabilitados y se muestra el aviso *"La galería está completa. Elimina un elemento para agregar otro."*
* **A-5b. El archivo no es una imagen JPG, PNG o WEBP real (HTTP 415 Unsupported Media Type):**
  - **Condición:** El archivo está vacío o su firma de bytes no corresponde a JPEG, PNG ni WEBP (por ejemplo, un `.txt` renombrado a `.jpg`).
  - **Comportamiento:** `AlmacenamientoServiceImpl` lanza `FormatoImagenNoAdmitidoException` y `GlobalExceptionHandler` responde `415` con el mensaje existente *"Formato no admitido. Seleccione una imagen JPG, PNG o WEBP"*.
* **A-5c. El archivo supera 5 MB (HTTP 413 Payload Too Large):**
  - **Comportamiento:** Se lanza `ImagenDemasiadoGrandeException` o `MaxUploadSizeExceededException` y `GlobalExceptionHandler` responde `413` con el mensaje existente *"La imagen supera el límite de 5 MB. Intente reducir la resolución"*.
* **B-4b. Enlace de YouTube vacío, demasiado largo o inválido (HTTP 400 Bad Request):**
  - **Comportamiento:** Error junto al campo, sin borrar los demás datos. Mensajes exactos:
    - `url` vacía: *"El enlace de YouTube es obligatorio"*
    - `url` de más de 500 caracteres: *"El enlace de YouTube admite hasta 500 caracteres"*
    - `url` de otro dominio, o sin un identificador de 11 caracteres válido: *"El enlace debe ser un video válido de YouTube (youtube.com o youtu.be)"*
* **B-4c. El video ya está en la galería (HTTP 400 Bad Request):**
  - **Condición:** El `youtube_video_id` extraído ya existe en la galería del mismo huerto, aunque se haya escrito con otro formato de enlace (por ejemplo, `youtu.be/<ID>` y `watch?v=<ID>`).
  - **Comportamiento:** El backend lanza `ReglaNegocioException` con el mensaje exacto *"Este video ya está en la galería del huerto"*.
* **C-3a. Eliminar un elemento inexistente o de otra comunidad (HTTP 404 Not Found):**
  - **Condición:** El `id` de `DELETE /api/comunidad/huerto/galeria/{id}` no existe o pertenece al huerto de otra comunidad.
  - **Comportamiento:** El backend lanza `RecursoNoEncontradoException` con el mensaje exacto *"El elemento multimedia no existe en la galería de tu comunidad"*. No revela si el elemento existe en otra comunidad.
* **G-1. Usuario sin rol RESPONSABLE_COMUNIDAD o sin sesión (HTTP 403 Forbidden):**
  - **Condición:** Un `TECNICO_MSP`, un `TECNICO_SIS` o un visitante sin token llama a `/api/comunidad/huerto/galeria/**`.
  - **Comportamiento:** `SecurityConfig` / `@PreAuthorize` responde `403`. La consulta pública de la galería se hace desde el mapa (CM-CU09).
* **G-2. Consulta pública de una comunidad inexistente o inactiva (HTTP 404 Not Found):**
  - **Condición:** `GET /api/publico/comunidades/{comunidadId}/galeria` recibe un `comunidadId` que no existe o tiene `activa = false`.
  - **Comportamiento:** Lanza `RecursoNoEncontradoException` con el mensaje exacto *"La comunidad solicitada no existe"*.
* **Regla de negocio:** Cada huerto admite de 0 a 10 elementos entre fotos y videos. El borrado es físico y libera un cupo de inmediato. No se repite un mismo video de YouTube en la galería de un huerto. No hay reordenamiento manual en V2.

---

## 4. Análisis de Robustez y Diseño Técnico (Contrato Estricto para IA)

### 4.1. Objetos Boundary (Frontend React - `frontend/src/`)
- [x] **Componente compartido (`frontend/src/components/`):**
  - `VisorGaleriaHuerto.tsx` + `VisorGaleriaHuerto.css`: componente reutilizable en `#195` y `#196`. **Define sus propios tipos de props** (`MedioGaleriaItem`: `{ id: number; tipo: 'FOTO' | 'YOUTUBE'; rutaFoto: string | null; youtubeVideoId: string | null; descripcion: string | null; orden: number }`, `indiceInicial?: number`, `alCerrar?: () => void`) sin importar `types.ts` de ninguna feature (cumpliendo `AGENTS.md`).
  - Renderiza un carrusel accesible con flechas izquierda (`Anterior`) y derecha (`Siguiente`), contador (`1 / N`), soporte de teclado (`ArrowLeft`, `ArrowRight`), imagen vía `urlFoto(item.rutaFoto)` con `alt` descriptivo (`descripcion` o *"Fotografía del huerto {n} de {total}"*) o vista previa embebida `https://www.youtube-nocookie.com/embed/{youtubeVideoId}` con `title` (`descripcion` o *"Video del huerto en YouTube"*) + enlace externo `"Ver en YouTube"` (`https://www.youtube.com/watch?v={youtubeVideoId}`, `rel="noopener noreferrer"`).
  - Si una foto falla al cargar (`onError`) o un video no puede cargarse/reproducirse, muestra `<KintiGuia variante="alerta" tamano="md" />` con el texto exacto: *"Este contenido no está disponible en este momento :("*.
- [x] **Feature Galería del Huerto (`frontend/src/features/huerto-galeria/`):**
  - `types.ts`: `TipoMedioHuerto = 'FOTO' | 'YOUTUBE'`, `MedioHuertoResponse`, `RegistrarVideoHuertoRequest`.
  - `huertoGaleriaApi.ts`: `listarMiGaleriaHuerto()`, `subirFotoHuerto(archivo, descripcion?)` (vía `apiPostFormData`), `registrarVideoHuerto(datos)` (vía `apiPost`), `eliminarMedioHuerto(id)` (vía `apiDelete`), usando `frontend/src/api/client.ts`.
  - `GaleriaHuertoView.tsx` + `.css`: contador único *"X de 10 elementos multimedia"*, selector segmentado *"Subir fotografía"* (reutilizando `CargadorImagen`, `CampoTexto`, `Boton`) / *"Agregar video de YouTube"*, botones de carga deshabilitados y aviso *"La galería está completa. Elimina un elemento para agregar otro."* al llegar a `10 de 10`, cuadrícula de medios (`alt` en fotos y `title` en `iframe` con sus textos por defecto) con botón **"Ver en carrusel"** (abre `Modal` con `VisorGaleriaHuerto`) y botón **"Eliminar"** (abre `Modal` de confirmación), estado de carga, estado vacío (`<KintiGuia variante="vacio" tamano="md" />` + *"Aún no hay fotos ni videos de este huerto."*) y estado de error (*"No se pudo cargar la multimedia del huerto. Intenta de nuevo."* + botón `"Reintentar"`).
  - `huertoGaleriaMockHandlers.ts`: handlers MSW registrados en `frontend/src/test/mocks/handlers.ts` para `GET/POST/DELETE /api/comunidad/huerto/galeria/**` y `GET /api/publico/comunidades/:comunidadId/galeria`.
- [x] **Página y Ruteo (`frontend/src/pages/` y `App.tsx`):**
  - `ConfiguracionHuertoPage.tsx`: integra pestañas accesibles WAI-ARIA (`"Configuración del huerto"` y `"Multimedia del huerto"`) sincronizadas con `?seccion=multimedia`, componiendo `<ConfiguracionHuertoView />` y `<GaleriaHuertoView />` sin acoplar features entre sí.
  - `App.tsx`: agrega `<Route path="/huerto/galeria" element={<Navigate to="/huerto/configuracion?seccion=multimedia" replace />} />`. Sin agregar ruido extra al menú lateral de `Layout.tsx`.

### 4.2. Objetos Control (Backend Spring Boot - `backend/src/main/java/com/huertos/`)
- [x] **Controllers:**
  - `HuertoGaleriaController.java` (`/api/comunidad/huerto/galeria`, `@Tag(name = "Galería del Huerto")`, `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")`):
    - `GET /api/comunidad/huerto/galeria` → `200 OK` `List<MedioHuertoResponse>`
    - `POST /api/comunidad/huerto/galeria/fotos` (`MediaType.MULTIPART_FORM_DATA_VALUE`) → recibe `@RequestParam("archivo") MultipartFile archivo` y `@RequestParam(value = "descripcion", required = false) @Size(max = 200, message = "La descripción admite hasta 200 caracteres") String descripcion`; retorna `201 Created` `MedioHuertoResponse`.
    - `POST /api/comunidad/huerto/galeria/videos` → recibe `@Valid @RequestBody RegistrarVideoHuertoRequest request`; retorna `201 Created` `MedioHuertoResponse`.
    - `DELETE /api/comunidad/huerto/galeria/{id}` → retorna `204 No Content`.
  - `ComunidadPublicoController.java` (existente, `/api/publico/comunidades`):
    - Agregar `GET /api/publico/comunidades/{comunidadId}/galeria` (`@Operation`) → retorna `200 OK` `List<MedioHuertoResponse>` (público en `SecurityConfig` vía `/api/publico/**`).
- [x] **DTOs (`com.huertos.dto`, todos `record`):**
  - `RegistrarVideoHuertoRequest(String url, String descripcion)` con `@NotBlank(message = "El enlace de YouTube es obligatorio") @Size(max = 500, message = "El enlace de YouTube admite hasta 500 caracteres")` en `url` y `@Size(max = 200, message = "La descripción admite hasta 200 caracteres")` en `descripcion`.
  - `MedioHuertoResponse(Long id, TipoMedioHuerto tipo, String rutaFoto, String youtubeVideoId, String descripcion, Integer orden, LocalDateTime creadoEn)`.
- [x] **Services:**
  - `AlmacenamientoService.java` y `AlmacenamientoServiceImpl.java`: agregar `"huertos"` a `SUBCARPETAS_PERMITIDAS` y agregar el método `void eliminar(String ruta)` (valida subcarpeta permitida, nombre válido y contención dentro de `directorioBase` antes de `Files.deleteIfExists`).
  - `HuertoGaleriaService.java` (con Javadoc completo) y `HuertoGaleriaServiceImpl.java` (`@Transactional`, `@RequiredArgsConstructor`, `Clock` inyectado):
    - Validador estricto de URLs de YouTube que extrae el ID de 11 caracteres (`watch?v=`, `youtu.be/`, `shorts/`) y valida con `existsByHuertoIdAndYoutubeVideoId` que no esté repetido en ese huerto (`ReglaNegocioException` 400: *"Este video ya está en la galería del huerto"*).
    - Bloqueo pesimista sobre `Huerto` (`findByComunidadIdParaActualizar`) **antes** de verificar el límite de 10 y de guardar el archivo en disco, calculando `orden = obtenerOrdenMaximo(huertoId) + 1`.
    - Al subir foto, registra limpieza de rollback vía `TransactionSynchronizationManager.registerSynchronization` (`afterCompletion` con `STATUS_ROLLED_BACK`) para borrar el archivo guardado si la transacción falla (sin archivos huérfanos).
    - Al eliminar, borra el registro físico y programa la eliminación del archivo en disco en `afterCommit()` de `TransactionSynchronizationManager` (sin revertir si falla el borrado en disco).
- [x] **Mapper (`com.huertos.mapper.HuertoMultimediaMapper.java`):**
  - MapStruct `@Mapper(componentModel = "spring")` convirtiendo `HuertoMultimedia` → `MedioHuertoResponse`.

### 4.3. Objetos Entity y Base de Datos (`backend/src/main/resources/db/migration/` y `com.huertos`)
- [x] **Migración Flyway (`backend/src/main/resources/db/migration/V18__crear_galeria_multimedia_huerto.sql`):**
  ```sql
  CREATE TABLE huerto_multimedia (
      id               BIGINT       AUTO_INCREMENT PRIMARY KEY,
      huerto_id        BIGINT       NOT NULL,
      tipo             VARCHAR(20)  NOT NULL,
      ruta_foto        VARCHAR(255) NULL,
      youtube_video_id VARCHAR(11)  NULL,
      descripcion      VARCHAR(200) NULL,
      orden            INT          NOT NULL,
      creado_en        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
      CONSTRAINT fk_huerto_multimedia_huerto FOREIGN KEY (huerto_id) REFERENCES huertos (id),
      CONSTRAINT ck_huerto_multimedia_tipo CHECK (tipo IN ('FOTO', 'YOUTUBE')),
      CONSTRAINT ck_huerto_multimedia_contenido CHECK (
          (tipo = 'FOTO' AND ruta_foto IS NOT NULL AND youtube_video_id IS NULL)
          OR (tipo = 'YOUTUBE' AND youtube_video_id IS NOT NULL AND ruta_foto IS NULL)
      ),
      INDEX idx_huerto_multimedia_huerto_orden (huerto_id, orden)
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
  ```
- [x] **Entidad JPA y Enum (`com.huertos.model`):**
  - `TipoMedioHuerto.java`: `FOTO`, `YOUTUBE`.
  - `HuertoMultimedia.java`: `@Entity`, `@Table(name = "huerto_multimedia")`, `@Getter`, `@Setter`, `@NoArgsConstructor` (sin `@Data`), `@ManyToOne(fetch = FetchType.LAZY, optional = false) private Huerto huerto`.
- [x] **Repositories (`com.huertos.repository`):**
  - `HuertoRepository.java`: agregar `@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("SELECT h FROM Huerto h WHERE h.comunidad.id = :comunidadId") Optional<Huerto> findByComunidadIdParaActualizar(@Param("comunidadId") Long comunidadId);`.
  - `HuertoMultimediaRepository.java`:
    - `List<HuertoMultimedia> findByHuertoIdOrderByOrdenAsc(Long huertoId);`
    - `long countByHuertoId(Long huertoId);`
    - `boolean existsByHuertoIdAndYoutubeVideoId(Long huertoId, String youtubeVideoId);`
    - `@Query("SELECT COALESCE(MAX(m.orden), 0) FROM HuertoMultimedia m WHERE m.huerto.id = :huertoId") int obtenerOrdenMaximo(@Param("huertoId") Long huertoId);`
    - `Optional<HuertoMultimedia> findByIdAndHuertoComunidadId(Long id, Long comunidadId);`

### 4.4. Requisitos de Calidad ISO/IEC 25010:2023 Aplicables (Contrato Estricto para IA)
- [x] **Capacidad de interacción (Operabilidad / Protección contra errores / Inclusividad):**
  - Pestañas WAI-ARIA (`tablist` / `tab` / `tabpanel`) operables con teclado y área táctil de al menos 44px.
  - Contador visible *"X de 10 elementos multimedia"* y botones de carga deshabilitados al llegar al límite.
  - Confirmación antes de eliminar y mensajes exactos de la Sec. 3 junto a cada campo.
  - Cada campo con `<label>`.
  - Cada foto con `alt` descriptivo: la `descripcion` o, si no tiene, *"Fotografía del huerto {n} de {total}"*. Cada `iframe` de YouTube con `title`: la `descripcion` o, si no tiene, *"Video del huerto en YouTube"*.
  - `VisorGaleriaHuerto` navegable con teclado; responsive desde 360px hasta escritorio con contraste WCAG AA.
- [x] **Seguridad (Confidencialidad / Integridad / Autenticidad):**
  - Validación de fotos por firma de bytes.
  - No se guardan URLs arbitrarias: solo el `youtube_video_id` de 11 caracteres validado con regex, y el embed se arma siempre con `youtube-nocookie.com`.
  - `@PreAuthorize("hasRole('RESPONSABLE_COMUNIDAD')")` en la gestión, y pertenencia verificada con la comunidad del token (nunca con un id enviado en el cuerpo).
  - Protección contra path traversal en `AlmacenamientoServiceImpl.eliminar`.
  - Las descripciones se muestran como texto plano (anti-XSS) y la API devuelve `record` Response, nunca la entidad JPA.
- [x] **Fiabilidad (Ausencia de fallos / Tolerancia a fallos):**
  - `@Transactional` en el service.
  - Bloqueo pesimista `PESSIMISTIC_WRITE` sobre el huerto para que el límite de 10 se respete aunque haya peticiones simultáneas; el límite se verifica antes de guardar el archivo.
  - Archivo borrado si la transacción se revierte (sin huérfanos) y borrado de fotos en `afterCommit`, tolerante a fallos de disco.
  - Errores vía `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`).
  - Fallback con Kinti en `VisorGaleriaHuerto` si una foto o un video no cargan, y "Reintentar" si falla la carga de la galería.
- [x] **Mantenibilidad:**
  - `VisorGaleriaHuerto` en `components/`, desacoplado de las features (define sus propios tipos de props).
  - Reutiliza `AlmacenamientoService`, `CargadorImagen` y el patrón de pestañas de bodega.
  - Javadoc en `HuertoGaleriaService` y `AlmacenamientoService` (reglas del límite, del video repetido y del borrado).
  - Sin código muerto ni comentarios obvios.
- [ ] **Safety / Fuentes (si aplica a plantas, saberes o IA):**
  - No aplica: este caso de uso no muestra información de plantas, saberes ni IA.

---

## 5. Criterios de Aceptación y Pruebas Requeridas (CI/CD)

### 5.1. Criterios de aceptación (QA los verifica en Docker local)
- [ ] **CA-01 Pestañas en Configuración del Huerto:** Al entrar a `/huerto/configuracion`, el Responsable ve las pestañas accesibles **"Configuración del huerto"** y **"Multimedia del huerto"** (y `/huerto/galeria` abre directo la pestaña multimedia).
- [ ] **CA-02 Galería vacía (0 medios):** Un huerto sin medios muestra `<KintiGuia variante="vacio" />` y *"Aún no hay fotos ni videos de este huerto."*, el contador indica *"0 de 10 elementos multimedia"* y `GET /api/publico/comunidades/{id}/galeria` responde `200 []`.
- [ ] **CA-03 Subida de fotografía válida:** Subir JPG/PNG/WEBP ≤ 5 MB responde `201`, guarda en `huertos/<uuid>.<ext>`, aparece en la galería y es visible en `/api/publico/fotos/huertos/<uuid>.<ext>`.
- [ ] **CA-04 Validación de fotos (415 / 413):** Un archivo renombrado (`.txt` como `.jpg`) responde `415` y una imagen > 5 MB responde `413` con los mensajes existentes de `GlobalExceptionHandler`.
- [ ] **CA-05 Registro y unicidad de video YouTube:** Enlaces válidos (`youtube.com/watch?v=...`, `youtu.be/...`, `youtube.com/shorts/...`) guardan únicamente `youtube_video_id` de 11 caracteres; enlaces de otros dominios o malformados responden `400`; intentar agregar un `youtube_video_id` repetido en el mismo huerto (incluso con otro formato de enlace) responde `400` con *"Este video ya está en la galería del huerto"*.
- [ ] **CA-06 Límite máximo de 10 medios:** Al llegar a *"10 de 10 elementos multimedia"*, los botones de carga quedan deshabilitados y se muestra *"La galería está completa. Elimina un elemento para agregar otro."*; si el backend recibe un elemento #11 responde `400` con *"La galería del huerto alcanzó el límite máximo de 10 elementos multimedia"*.
- [ ] **CA-07 Visualización en carrusel y eliminación:** El Responsable puede abrir cualquier medio en `VisorGaleriaHuerto` y eliminar un elemento tras confirmar en el modal (`204 No Content`, desaparece del listado y del disco).
- [ ] **CA-08 Permisos y propiedad:** `TECNICO_MSP` y usuarios sin sesión reciben `403` en `/api/comunidad/huerto/galeria/**`; intentar eliminar un medio de otra comunidad responde `404` con *"El elemento multimedia no existe en la galería de tu comunidad"*.
- [ ] **CA-09 Fallback en visor:** Si una foto falla al cargar o un video no está disponible en `VisorGaleriaHuerto`, se muestra Kinti con *"Este contenido no está disponible en este momento :("*.
- [ ] **CA-10 Validación de descripción (> 200 caracteres):** Enviar una descripción de más de 200 caracteres (en foto o video) responde `400` con *"La descripción admite hasta 200 caracteres"* junto al campo sin borrar los demás datos.
- [ ] **CA-11 Error de carga de galería:** Si falla la consulta de la galería, muestra *"No se pudo cargar la multimedia del huerto. Intenta de nuevo."* con **"Reintentar"** y la pestaña "Configuración del huerto" sigue operativa.

### 5.2. Pruebas automatizadas requeridas
- [ ] **Prueba unitaria de Servicio (`backend/src/test/java/com/huertos/service/HuertoGaleriaServiceImplTest.java`):** Subida de foto, extracción de `youtube_video_id` (watch, youtu.be, shorts), rechazo de video repetido (`400`), descripción > 200 caracteres (`400`), orden correlativo `max(orden) + 1`, límite de 10 con bloqueo pesimista, URL inválida (`400`), limpieza del archivo si falla la transacción, borrado con verificación de propiedad (`404`) y borrado de archivo `afterCommit`.
- [ ] **Prueba de Almacenamiento (`backend/src/test/java/com/huertos/service/AlmacenamientoServiceImplTest.java`):** Extender pruebas existentes para subcarpeta `"huertos"` y método `eliminar(ruta)` (incluyendo protección contra path traversal).
- [ ] **Prueba de Controladores (`backend/src/test/java/com/huertos/controller/HuertoGaleriaControllerTest.java` y `ComunidadPublicoControllerTest.java`):** `@WebMvcTest` verificando `201`, `200`, `204`, `400`, `403`, `404`, `413`, `415` y acceso público a `GET /api/publico/comunidades/{id}/galeria`.
- [ ] **Prueba de Integración (Testcontainers, MariaDB real):** Valida la migración `V18__crear_galeria_multimedia_huerto.sql` y sus constraints `CHECK` y `FK`.
- [ ] **Pruebas Frontend (Vitest + Testing Library + MSW en `src/test/mocks/handlers.ts`):**
  - `VisorGaleriaHuerto.test.tsx`: navegación izquierda/derecha, teclado, embed `youtube-nocookie.com` y fallback con Kinti (*"Este contenido no está disponible en este momento :("*).
  - `GaleriaHuertoView.test.tsx`: estado vacío, error de carga con `"Reintentar"`, subida de foto, registro de video, contador `"10 de 10 elementos multimedia"` con botones deshabilitados y aviso de galería completa, apertura de carrusel y eliminación con modal.
  - `ConfiguracionHuertoPage.test.tsx`: cambio de pestañas accesible por clic y teclado, y apertura directa vía `?seccion=multimedia`.
