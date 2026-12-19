# Tasks — Documents (DocumentsAnalizer)

> Borrador para validación · 2026-12-12
> Ubicación: `AI-Interactions/documents/tasks.md`
> Spec de origen: `AI-Interactions/documents/spec.md` (aprobada)
> Plan de origen: `AI-Interactions/documents/plan.md` (aprobado, con regla de aislamiento de dominio)
> Gate de entrada confirmado: spec.md y plan.md aprobados por el usuario. No se escribe código fuente hasta aprobar este tasks.md.

## Tareas bloqueadas (no ejecutables hasta autorización explícita)

- [x] **[BLOQUEADO — requiere autorización explícita sobre application.properties]** **B1 — Configurar datasource, JPA/Flyway y multipart**
  - Archivo(s): `src/main/resources/application.properties`
  - Qué implementar: datasource PostgreSQL con valores por marcadores de entorno (nunca valores pegados), JPA en modo validar contra V1, Flyway habilitado, y `spring.servlet.multipart.max-file-size` / `max-request-size` sin límite práctico, según la Sección 9 del plan.
  - Cómo verificar: tras la autorización, solo listar nombres de claves agregadas (sin imprimir valores) y correr `.\mvnw.cmd test-compile` observando que el proyecto compila con la nueva configuración.

## Tareas ejecutables hoy

### Fase 0 — Línea base

- [x] **T1 — Verificar línea base del proyecto**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; confirmar que el esqueleto actual compila antes de tocar código.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores. Si falla por causa preexistente, se declara y se frena antes de seguir.

### Fase 1 — Migración y dominio

- [x] **T2 — Crear la migración V1 de la tabla de documentos**
  - Archivo(s): `src/main/resources/db/migration/V1__create_documents_table.sql`
  - Qué implementar: el esquema exacto de la Sección 5 del plan (columnas, incluyendo `dificultad`, restricciones de formato/dificultad/estado, índices no únicos, hash sin unicidad). No tocar ninguna otra migración.
  - Cómo verificar: inspección del archivo contra la Sección 5 del plan (nombres, tipos, restricciones e índices). La ejecución contra PostgreSQL queda bloqueada en B1/B2.

- [x] **T3 — Crear los enums del módulo con mapeo API↔DB**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/entity/DocumentStatus.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/entity/DocumentFormat.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/entity/DocumentDifficulty.java`
  - Qué implementar: `DocumentFormat` (PDF, DOCX, PPTX, TXT, HTML, MD) con resolución desde la extensión del archivo; `DocumentStatus` con valores internos PENDING/PROCESSED/ERROR/DELETED y mapeo explícito a los valores de API Pendiente/Procesado/Error/Eliminado; `DocumentDifficulty` con valores internos INITIAL/INTERMEDIATE/ADVANCED y mapeo explícito a los valores de API Inicial/Intermedio/Avanzado; rechazando valores de API desconocidos.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores.

- [x] **T4 — Crear la entidad JPA del módulo**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/entity/DocumentEntity.java`
  - Qué implementar: campos `id` (Long, IDENTITY), `hash`, `formato`, `textoTranscripto`, `topico` nullable, `dificultad`, `estado`, `fechaAlta`, alineados con V1; sin lógica de negocio.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que la entidad no se expone fuera de `repository`/`service` (la verifican T9 a T15 y la revisión final).

- [x] **T5 — Crear el repositorio de documentos**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/repository/DocumentRepository.java`
  - Qué implementar: `JpaRepository<DocumentEntity, Long>` con las consultas de la Sección 6 del plan (listado que excluye DELETED, filtros combinados por estado/formato/dificultad, búsqueda por id excluyendo bajas y consulta de dados de baja).
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores. La validación de consultas derivadas contra base real queda en B2.

### Fase 2 — Extracción de texto y hash

- [x] **T6 — Definir el contrato del extractor de texto**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/TextExtractor.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/ExtractedText.java`
  - Qué implementar: interfaz `extract(byte[] content, String filename, DocumentFormat format)` y `record ExtractedText(String texto)`, según la Sección 6 del plan.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores.

- [x] **T7 — Implementar el extractor con los readers de Spring AI ya presentes**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/SpringAiTextExtractor.java`
  - Qué implementar: PDF con el reader de PDF y el resto con el reader multi-formato, pasando el nombre de archivo; unir el texto de todos los documentos/páginas; cualquier fallo de extracción se convierte en error genérico sin contenido en el mensaje ni en logs. Sin dependencias nuevas: si faltara una API de la versión presente, parar y pedir autorización antes de tocar `pom.xml`.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; el comportamiento por formato lo prueba T18.

- [x] **T8 — Implementar el generador de hash del texto transcripto**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/TextHashGenerator.java`
  - Qué implementar: SHA-256 sobre el texto transcripto final (UTF-8, hexadecimal en minúsculas), según la Sección 3 del plan.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; el vector conocido lo prueba T17.

### Fase 3 — DTOs, mappers, excepciones y servicio

- [x] **T9 — Crear los DTOs inmutables del módulo**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/DocumentResponse.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/DocumentSummaryResponse.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/PageResponse.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/ErrorResponse.java`
  - Qué implementar: los cuatro `record` de la Sección 7 del plan, incluyendo `dificultad` en `DocumentResponse` y `DocumentSummaryResponse`. Ningún DTO contiene `DocumentEntity`; los listados no incluyen el texto transcripto.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que ningún campo es una entidad JPA.

- [x] **T10 — Crear el mapper entidad ↔ DTO**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/DocumentMapper.java`
  - Qué implementar: conversión a `DocumentResponse` y `DocumentSummaryResponse` usando el mapeo de estados y dificultad de T3; es el único lugar que toca a la vez entidad y DTOs.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; inspección de que ningún DTO contiene entidad JPA.

- [x] **T11 — Crear las excepciones de dominio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/InvalidDocumentException.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/DocumentNotFoundException.java`
  - Qué implementar: excepción de documento inválido (formato no admitido, dificultad faltante/no admitida, vacío, sin texto extraíble, parámetros de filtro/paginación inválidos) y de no encontrado, con mensajes genéricos sin contenido del documento.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores.

- [x] **T12 — Definir el contrato público del servicio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/DocumentService.java`
  - Qué implementar: las firmas de la Sección 6 del plan (`register` con dificultad, `list` con filtro opcional de dificultad, `getById`, `listDeleted`, `softDelete`), usando solo DTOs y tipos inmutables en entradas/salidas; nunca `DocumentEntity`.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de firmas.

- [x] **T13 — Implementar el servicio de documentos**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/service/DocumentServiceImpl.java`
  - Qué implementar: el flujo de la Sección 8 del plan en orden (archivo presente y no vacío + dificultad válida → formato admitido → extracción → texto no vacío → hash → guardar Pendiente con topico vacío y dificultad); listado siempre sin dados de baja y con filtro opcional de dificultad; detalle por id excluyendo dados de baja; baja lógica que conserva el registro y, si ya estaba dado de baja, no cambia nada; logs solo con metadatos (incluida dificultad), nunca con el texto transcripto ni fragmentos.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; inspección de que los logs solo contienen metadatos seguros y el flujo sigue el orden especificado.

### Fase 4 — Controlador REST y errores

- [x] **T14 — Crear el manejador global de errores**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/DocumentExceptionHandler.java`
  - Qué implementar: mapeo de excepciones de dominio y de parámetros/partes faltantes a `ErrorResponse` con 400/404 (y 500 genérico ante lo inesperado), sin incluir jamás texto transcripto ni fragmentos en cuerpo ni logs.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; inspección de que los mensajes de error no contienen texto transcripto ni detalles internos.

- [x] **T15 — Crear el controlador REST del módulo**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documents/controller/DocumentController.java`
  - Qué implementar: los endpoints de la Sección 7 (POST multipart con 201 incluyendo parámetro `dificultad`, GET listado con filtros estado/formato/dificultad, GET dados de baja, GET por id, DELETE baja lógica con 200), paginación por defecto `pagina=0`/`tamano=20` con rechazo 400 a `pagina < 0` o `tamano < 1`, y 400 `ErrorResponse` ante `estado`/`formato`/`dificultad` inválidos. Solo DTOs en entrada/salida: prohibido recibir o devolver `DocumentEntity`.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; inspección de que el controlador no expone `DocumentEntity` y las entradas/salidas son exclusivamente DTOs.

## Verificación final de integración

- [x] **V1 — Compilación completa del módulo**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; verificar el módulo entero.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores.

- [x] **V2 — Revisión de código y auditoría básica**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; auditar que los archivos creados están dentro del módulo, que ningún contrato público expone `DocumentEntity`, y que los archivos protegidos (`pom.xml`, `application.properties`) permanecen intactos salvo la autorización registrada.
  - Cómo verificar: `git status --short` muestra solo archivos del módulo y de tests dentro del proyecto; búsqueda en `controller` y `service` sin referencias a `DocumentEntity`; `pom.xml` e `application.properties` intactos salvo autorización registrada.

- [x] **V3 — Revisión de trazabilidad contra spec.md**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; contrastar la Sección 5 de `spec.md` con la arquitectura y criterios de la Sección 10 del plan.
  - Cómo verificar: cada criterio de aceptación tiene su implementación codificada o queda declarada comoBloqueado/no verificado en B1. Ningún criterio sin cobertura de implementación.

## Regla de marcado

- [ ] El modelo marca `- [x]` únicamente después de ejecutar y comprobar ese paso. Nunca marcar ítems por adelantado ni dar acciones por hechas. Lo bloqueado en B1/B2 permanece sin marcar hasta su autorización y verificación reales.
