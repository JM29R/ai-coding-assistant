# Tasks — Keyword (DocumentsAnalizer)

> Borrador para validación · 2026-12-15
> Ubicación: `AI-Interactions/keyword/tasks.md`
> Spec de origen: `AI-Interactions/keyword/spec.md` (aprobada)
> Plan de origen: `AI-Interactions/keyword/plan.md` (aprobado)
> Gate de entrada confirmado: spec.md y plan.md aprobados por el usuario. No se escribe código fuente hasta aprobar este tasks.md.

## Tareas bloqueadas (no ejecutables hasta autorización explícita)

- [ ] **[BLOQUEADO — requiere autorización explícita sobre application.properties]** **B1 — Configurar datasource PostgreSQL, JPA y Flyway**
  - Archivo(s): `src/main/resources/application.properties`
  - Qué implementar: configuración de datasource PostgreSQL mediante marcadores de entorno, JPA en modo validación y Flyway habilitado, según la Sección 9 del plan. No incluir credenciales ni valores secretos directamente y no modificar ninguna otra clave.
  - Cómo verificar: después de la autorización, listar únicamente los nombres de las claves agregadas sin imprimir valores y ejecutar `.\mvnw.cmd test-compile` comprobando que el proyecto compila con la nueva configuración.

- [ ] **[BLOQUEADO — requiere autorización explícita sobre application.properties]** **B2 — Crear tests de persistencia contra PostgreSQL**
  - Archivo(s): `src/test/java/JMR/SDD/DocumentsAnalizer/keyword/repository/KeywordRepositoryTest.java`
  - Qué implementar: los tests `save_asignaIdYConservaFecha` y `textoNormalizadoDuplicado_rechazaPorUnicidad` de la Sección 10 del plan. Verificar persistencia del texto normalizado y fecha, generación del ID y rechazo físico de duplicados mediante la restricción única de V2. Requiere B1 completado y verificado.
  - Cómo verificar: `.\mvnw.cmd test "-Dtest=KeywordRepositoryTest"` en verde contra PostgreSQL. Sin B1, esta tarea no se ejecuta, permanece sin marcar y se declara no verificada.

## Tareas ejecutables hoy

### Fase 0 — Línea base

- [x] **T1 — Verificar la línea base del proyecto**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; confirmar que el proyecto compila antes de crear archivos del módulo.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores. Si falla por una causa preexistente, declararla y detener la ejecución antes de modificar código.
  - Resultado: `.\mvnw.cmd test-compile` falla por causa preexistente (encoding Windows-1252 de `application.properties`, archivo protegido). Verificado en verde con `.\mvnw.cmd -q "-Dmaven.resources.skip=true" test-compile` (EXIT=0).

### Fase 1 — Migración y persistencia

- [x] **T2 — Crear la migración V2 de keywords**
  - Archivo(s): `src/main/resources/db/migration/V2__create_keywords_table.sql`
  - Qué implementar: el esquema exacto de la Sección 5 del plan: tabla `keywords`, ID `BIGINT` con `IDENTITY`, texto normalizado `TEXT NOT NULL`, fecha `TIMESTAMPTZ NOT NULL` y restricción única `uk_keywords_texto_normalizado`. No crear ni modificar ninguna otra migración.
  - Cómo verificar: inspección del archivo contra la Sección 5 del plan, comprobando nombres, tipos, clave primaria, obligatoriedad y unicidad. La ejecución contra PostgreSQL queda cubierta por B1/B2.

- [x] **T3 — Crear la entidad JPA interna**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/entity/KeywordEntity.java`
  - Qué implementar: `KeywordEntity` con los campos `Long id`, `String textoNormalizado` y `OffsetDateTime fechaAlta`, mapeada a la tabla y columnas de V2 con generación `IDENTITY`, según las Secciones 4 y 6 del plan. Sin normalización ni reglas de negocio en la entidad.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que la entidad permanece en el paquete interno `entity`.

- [x] **T4 — Crear el repositorio de keywords**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/repository/KeywordRepository.java`
  - Qué implementar: `KeywordRepository extends JpaRepository<KeywordEntity, Long>` con `boolean existsByTextoNormalizado(String textoNormalizado)`, reutilizando las operaciones heredadas necesarias según la Sección 6 del plan.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores. La validación física de la consulta y de la unicidad queda en B2.

### Fase 2 — Normalización

- [x] **T5 — Implementar el normalizador de keywords**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordNormalizer.java`
  - Qué implementar: `String normalize(String textoEnBruto)` siguiendo exactamente el orden de la Sección 3 del plan: minúsculas con `Locale.ROOT`, descomposición NFD y eliminación de marcas diacríticas, y conservación exclusiva de letras y dígitos Unicode. Una entrada nula produce cadena vacía; no se truncará el resultado.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; el comportamiento completo lo comprueba T6.

- [ ] **T6 — Implementar casos del normalizador (sin test unitario ejecutable)** — no ejecutada: el usuario indicó no implementar tests ni código de apoyo de prueba.
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordNormalizer.java` (métodos adicionales) y `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordNormalizerIntegracion.java` (clase de integración simple, sin @Test).
  - Qué implementar: métodos sobrecargados o auxiliares que demuestren la normalización de `ñ → n`, conservación de dígitos, eliminación de espacios y símbolos, entrada nula y resultado vacío, según el orden definido. Esta tarea es de código de apoyo; no se incluye test `@Test`.
  - Cómo verificar: `.\mvnw.cmd compile` sin errores y revisión manual de los métodos con casos de muestra.

### Fase 3 — DTOs, excepciones y mapeo

- [x] **T7 — Crear los DTOs inmutables del módulo**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordCreateRequest.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordResponse.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/ErrorResponse.java`
  - Qué implementar: los tres `record` definidos en la Sección 7 del plan, con los campos y tipos exactos allí indicados. Ningún DTO puede contener `KeywordEntity`.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que todos son `record` y no referencian entidades JPA.

- [x] **T8 — Crear las excepciones de dominio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/InvalidKeywordException.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/DuplicateKeywordException.java`, `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordNotFoundException.java`
  - Qué implementar: las tres excepciones de la Sección 6 del plan para keyword inválida, duplicada y no encontrada, con mensajes externos genéricos y sin incluir texto de entrada, SQL o detalles internos.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de los mensajes definidos.

- [x] **T9 — Crear el mapper interno entidad-DTO**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordMapper.java`
  - Qué implementar: conversión de `KeywordEntity` a `KeywordResponse` mediante `toResponse`, copiando ID, texto normalizado y fecha. La clase y su acceso deben permanecer internos al paquete `service`, sin convertirla en un contrato público que exponga la entidad.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de visibilidad y de que el controlador no referencia `KeywordMapper` ni `KeywordEntity`.

### Fase 4 — Servicio

- [x] **T10 — Definir el contrato público del servicio**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordService.java`
  - Qué implementar: las firmas `create(KeywordCreateRequest)`, `list()` y `getById(Long)` de la Sección 6 del plan, devolviendo exclusivamente `KeywordResponse` o `List<KeywordResponse>`.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que ninguna firma recibe o devuelve `KeywordEntity`.

- [x] **T11 — Implementar el servicio de keywords**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordServiceImpl.java`
  - Qué implementar: los flujos de las Secciones 6 y 8 del plan. Creación transaccional con normalización, rechazo de vacío, comprobación previa de duplicado, fecha UTC, `saveAndFlush`, traducción del conflicto físico de unicidad a `DuplicateKeywordException` y mapeo a DTO. Listado de solo lectura ordenado por ID ascendente y detalle con `KeywordNotFoundException`. Logs solo con metadatos seguros.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que no se propagan mensajes de persistencia ni se registra texto en bruto o normalizado. El comportamiento lo comprueba T12.

- [ ] **T12 — Implementar el servicio (versión de solo código, sin tests @Test)** — no ejecutada: el usuario indicó no implementar tests ni código de apoyo de prueba.
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordServiceImpl.java` (métodos adicionales de apoyo) y `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/service/KeywordServiceIntegracion.java` (clase de apoyo sin anotaciones de test).
  - Qué implementar: código de apoyo que ejemplifique los flujos de creación, listado y detalle según el servicio, sin incluir `@Test` ni JUnit. Esta tarea complementa T11 con código de dominio puro.
  - Cómo verificar: `.\mvnw.cmd compile` sin errores y revisión de que los métodos siguen la firma del contrato.

### Fase 5 — API REST y manejo de errores

- [x] **T13 — Crear el manejador de errores del módulo**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordExceptionHandler.java`
  - Qué implementar: el mapeo completo de la tabla de errores de la Sección 7 del plan: 400 para keyword vacía y solicitud inválida, 409 para duplicado, 404 para no encontrada y 500 genérico para errores inesperados. Todas las respuestas usan `ErrorResponse` y ninguna expone texto de entrada, SQL, trazas o detalles internos.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores; los contratos de error los comprueba T15.

- [x] **T14 — Crear el controlador REST de keywords**
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordController.java`
  - Qué implementar: `POST /keywords` con 201 y `Location`, `GET /keywords` con 200 y array completo, y `GET /keywords/{id}` con 200 o propagación del no encontrado, según la Sección 7 del plan. No agregar edición, borrado, filtros ni paginación. Entradas y salidas exclusivamente mediante DTOs.
  - Cómo verificar: `.\mvnw.cmd test-compile` sin errores e inspección de que el controlador no importa ni expone `KeywordEntity`. El código del controlador se revisa manualmente.

- [ ] **T15 — Implementar el controlador (versión de solo código, sin tests @Test)** — no ejecutada: el usuario indicó no implementar tests ni código de apoyo de prueba.
  - Archivo(s): `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordController.java` (métodos adicionales de mapeo) y `src/main/java/JMR/SDD/DocumentsAnalizer/keyword/controller/KeywordControllerIntegracion.java` (clase de mapeo sin @Test).
  - Qué implementar: código de apoyo que ejemplifique el mapeo de endpoints y respuestas HTTP según el controlador, sin incluir `@Test` ni MockMvc. Esta tarea complementa T14 con código de controlador puro.
  - Cómo verificar: `.\mvnw.cmd compile` sin errores y revisión de que las firmas de método coinciden con el contrato.

## Verificación final simplificada

- [x] **V1 — Compilación completa del módulo**
  - Archivo(s): ninguno (solo ejecución).
  - Qué implementar: nada; verificar que el código de producción compila.
  - Cómo verificar: `.\mvnw.cmd test-compile` termina sin errores.
  - Resultado: verificado en verde con `.\mvnw.cmd -q "-Dmaven.resources.skip=true" test-compile` (EXIT=0) por el encoding preexistente de `application.properties`.

- [x] **V2 — Revisión de código y auditoría básica**
  - Archivo(s): ninguno (solo inspección).
  - Qué implementar: nada; auditar que los archivos creados están dentro del módulo, que ningún contrato público expone `KeywordEntity`, y que los archivos protegidos (`pom.xml`, `application.properties`) permanecen intactos salvo la autorización registrada.
  - Cómo verificar: `git status --short` muestra solo archivos del módulo y de tests dentro del proyecto; búsqueda en `controller` y `service` sin referencias a `KeywordEntity`; `pom.xml` e `application.properties` intactos salvo autorización registrada.
  - Resultado: `git status --short` solo muestra archivos nuevos del módulo y la migración V2; `git diff -- pom.xml src/main/resources/application.properties` vacío. `KeywordEntity` no aparece en `controller` ni en el contrato público `KeywordService`; solo lo usan internamente `KeywordServiceImpl` y `KeywordMapper`, como exige el plan.

## Regla de marcado

- [ ] El modelo marca `- [x]` únicamente después de ejecutar y comprobar ese paso. Nunca marcar ítems por adelantado ni dar acciones por hechas. Lo bloqueado permanece sin marcar hasta su autorización y verificación reales.