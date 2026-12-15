# Tasks — DocumentsKeywords (DocumentsAnalizer)

> Borrador para validación · 2026-12-15
> Ubicación: `AI-Interactions/documents-keywords/tasks.md`
> Spec de origen: `AI-Interactions/documents-keywords/spec.md` (aprobada)
> Plan de origen: `AI-Interactions/documents-keywords/plan.md` (aprobado; revisado para eliminar DTOs y mapper)
> Gate de entrada confirmado: spec.md y plan.md aprobados por el usuario. No se escribe código fuente hasta aprobar este tasks.md.

## Tareas bloqueadas (no ejecutables hasta autorización explícita)

- [ ] **[BLOQUEADO — requiere autorización explícita sobre `src/main/resources/application.properties`]** **B1 — Configurar datasource PostgreSQL, JPA y Flyway**
  - Archivo(s): `src/main/resources/application.properties`
  - Qué implementar: agregar datasource PostgreSQL mediante marcadores de entorno, JPA y Flyway habilitado, según la Sección 9 del plan. No incluir credenciales ni valores secretos directamente y no modificar ninguna otra clave.
  - Cómo verificar: tras la autorización, listar solo los nombres de las claves agregadas (sin imprimir valores) y ejecutar `.\mvnw.cmd test-compile` comprobando que el proyecto compila. Sin esta autorización, la migración, las claves foráneas y las consultas `@Query` no se verifican contra PostgreSQL y se declaran no ejecutadas.

## Tareas ejecutables hoy

### Fase 0 — Línea base

- [ ] **T1 — Verificar la línea base del proyecto**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; confirmar que el esqueleto actual compila antes de crear archivos del módulo.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores. Si falla por una causa preexistente, declararla y detener la ejecución antes de modificar código.

### Fase 1 — Migración, entidad y repositorio

- [ ] **T2 — Crear la migración V3 de la tabla de asociación**
  - Archivo(s): `src/main/resources/db/migration/V3__create_documents_keywords_table.sql`
  - Qué implementar: el esquema exacto de la Sección 5 del plan: tabla `documents_keywords` con tres columnas (`id BIGINT IDENTITY`, `document_id BIGINT NOT NULL`, `keyword_id BIGINT NOT NULL`), dos claves foráneas a `documents.id` y `keywords.id`, sin `UNIQUE` sobre la pareja, sin `fecha_alta`, sin estado, y los dos índices no únicos. No crear ni modificar ninguna otra migración.
  - Cómo verificar: inspección del archivo contra la Sección 5 del plan (nombres, tipos, restricciones e índices). Su ejecución contra PostgreSQL no se verifica: depende de B1 y de que `V1` y `V2` existan y se apliquen antes (ver Sección 12 del plan); se declara expresamente como no ejecutada.

- [ ] **T3 — Crear la entidad JPA interna**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/entity/DocumentKeywordEntity.java`
  - Qué implementar: `DocumentKeywordEntity` con los campos `Long id` (generado por identidad), `Long documentId` y `Long keywordId`, mapeada a la tabla y columnas de V3, sin relaciones `@ManyToOne` y sin lógica de negocio, según las Secciones 4 y 6 del plan.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que la entidad permanece en el paquete interno `entity` y no aparece en firmas públicas.

- [ ] **T4 — Crear el repositorio con las consultas de identificadores**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/repository/DocumentKeywordRepository.java`
  - Qué implementar: `DocumentKeywordRepository extends JpaRepository<DocumentKeywordEntity, Long>` con los dos `@Query` JPQL de la Sección 6 del plan — `findKeywordIdsByDocumentId` y `findDocumentIdsByKeywordId`, ambos devolviendo `List<Long>` — y los métodos derivados `findAllByDocumentIdOrderByIdAsc` y `findAllByKeywordIdOrderByIdAsc`, reutilizando las operaciones heredadas necesarias.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que las consultas devuelven solo `Long`. La validación física contra PostgreSQL queda declarada como no ejecutada (B1 y ausencia de V1/V2).

### Fase 2 — Excepciones de dominio

- [ ] **T5 — Crear las excepciones de dominio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/service/InvalidAssociationException.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/service/AssociatedEntityNotFoundException.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/service/AssociationNotFoundException.java`
  - Qué implementar: las tres excepciones de la Sección 6 del plan para entrada nula o identificadores nulos, documento o keyword inexistente detectado por clave foránea, y asociación inexistente al desvincular. Mensajes genéricos, sin SQL, nombres internos ni contenido de documentos.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de los mensajes definidos.

### Fase 3 — Servicio

- [ ] **T6 — Definir el contrato público del servicio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/service/DocumentKeywordService.java`
  - Qué implementar: las siete firmas de la Sección 6 del plan revisado — `Long create(Long documentId, Long keywordId)`, `List<Long> list()`, `List<Long> listByDocumentId(Long documentId)`, `List<Long> listByKeywordId(Long keywordId)`, `List<Long> findKeywordIdsByDocumentId(Long documentId)`, `List<Long> findDocumentIdsByKeywordId(Long keywordId)` y `void unlink(Long id)`. Sin DTOs, sin mapper y sin `DocumentKeywordEntity` en ninguna firma.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que todas las firmas usan solo `Long`, `List<Long>` o `void`.

- [ ] **T7 — Implementar el servicio de asociaciones**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/documentskeywords/service/DocumentKeywordServiceImpl.java`
  - Qué implementar: los flujos de las Secciones 6 y 8 del plan revisado. Creación: validar ambos identificadores, construir la entidad internamente, persistir con `saveAndFlush`, devolver solo su `Long` generado, traducir violación de clave foránea a `AssociatedEntityNotFoundException`, sin comprobar duplicados. Listados y consultas: extraer los identificadores de las entidades dentro del propio servicio y devolver `List<Long>`, con lista vacía cuando no hay coincidencias. Las dos consultas de identificadores delegan a los `@Query` del repositorio. Desvincular: `existsById`, excepción si no existe, `deleteById` si existe. Logs solo con metadatos, nunca contenido de documentos, SQL ni mensajes propagados. Sin mapper ni DTOs.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección del orden de los flujos, de que no se devuelve la entidad y de que los logs no contienen datos sensibles. El comportamiento se comprueba estáticamente en V2.

## Verificación final de integración

- [ ] **V1 — Compilación completa del módulo**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; verificar que todo el código de producción compila.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores.

- [ ] **V2 — Verificación estática de los catorce criterios (sin tests automáticos)**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; revisar que el código implementa los catorce criterios de la Sección 10 del plan. No se crean archivos bajo `src/test` porque la spec aprobada excluye verificaciones automáticas.
  - Cómo verificar: inspección dirigida de `create`, `list`, `listByDocumentId`, `listByKeywordId`, las dos consultas `@Query`, `unlink`, la migración V3 y los mensajes de error; cada criterio queda cubierto por la tabla de trazabilidad de V5.

- [ ] **V3 — Revisión de bloqueos y dependencias**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; declarar lo no ejecutable.
  - Cómo verificar: B1 permanece sin marcar por falta de autorización sobre `application.properties`; la ejecución de V3 contra PostgreSQL y de las consultas `@Query` se declara no verificada; `V1` y `V2` no existen hoy, por lo que Flyway no puede aplicar V3. Ninguna de estas ausencias se subsana en este módulo.

- [ ] **V4 — Auditoría de aislamiento y zonas protegidas**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; auditar el diff final.
  - Cómo verificar: `git status --short` muestra solo archivos del módulo `documentskeywords` y de la migración V3 dentro del proyecto; búsqueda en `service` sin `DocumentKeywordEntity` en firmas públicas y sin referencias a DTOs o mapper; `pom.xml`, `application.properties` y migraciones previas intactos salvo autorización registrada.

- [ ] **V5 — Revisión de trazabilidad contra spec.md**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; contrastar cada criterio de la Sección 5 de `spec.md` con su tarea y verificación.

  | Criterio de la spec | Tarea de implementación | Verificación |
  |---|---|---|
  | Crear con identificador, vínculos y sin estados | T2, T3, T5, T7 | V1, V2 |
  | Documento inexistente al crear | T5, T7 | V2 |
  | Keyword inexistente al crear | T5, T7 | V2 |
  | Documento en cualquier estado se vincula | T2, T7 | V2 |
  | Pareja repetida crea otra asociación | T2, T7 | V2 |
  | Listar todas con id, documento y keyword | T7 | V1, V2 |
  | Listar sin asociaciones devuelve lista vacía | T7 | V2 |
  | Consultar por documento | T4, T7 | V2 |
  | Consultar por keyword | T4, T7 | V2 |
  | Consulta sin coincidencias informa sin resultados | T7 | V2 |
  | Desvincular por identificador | T4, T7 | V2 |
  | Desvincular repetido no cambia nada y se informa | T5, T7 | V2 |
  | Baja lógica de documento no altera vínculos | T2, T7 | V2 |
  | Errores sin contenido de documentos | T5, T7 | V2 |

## Regla de marcado

- [ ] El modelo marca `- [x]` únicamente después de ejecutar y comprobar ese paso. Nunca marcar ítems por adelantado ni dar acciones por hechas. Lo bloqueado en B1 permanece sin marcar hasta su autorización y verificación reales. Lo no verificable por ausencia de V1/V2 o de configuración se declara expresamente y queda sin marcar.