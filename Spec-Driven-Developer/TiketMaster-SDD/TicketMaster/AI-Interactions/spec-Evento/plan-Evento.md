# Plan de implementación — Evento (TicketMaster)

> Fecha: 2026-11-27 · Actualizado: 2026-11-29
> Spec relacionada: `AI-Interactions/spec-Evento/spec-Evento.md`
> Destino: `AI-Interactions/spec-Evento/plan-Evento.md`
> Contenido técnico. Las reglas de negocio están en la spec; este plano solo dice cómo se implementan.
> Estado: documentación y código actualizados con el estado Cancelado. La migración V1 incluye `CANCELADO` y el módulo compila; ver §8.

## 1. Decisiones técnicas

- Stack existente: Java 21, Spring Boot 4.0.2, spring-webmvc, spring-data-jpa, Flyway + flyway-mysql, Lombok, MySQL. `pom.xml` ya contiene `spring-boot-starter-validation`; no se modifica en esta fase.
- Base de datos: tabla **`eventos`**, migración Flyway **`V1__create_table_eventos.sql`** en `src/main/resources/db/migration/`. No se edita una migración una vez aplicada.
- Módulo: `src/main/java/JMR/SDD/TicketMaster/evento/` con subpaquetes `entity`, `service`, `controller`, `controller/DTOs` y `exception`.
- Identificador: `Long` en Java / `BIGINT AUTO_INCREMENT` en MySQL, generado por la BD.
- Estado: enum Java `EventoEstado` (`BORRADOR`, `PUBLICADO`, `FINALIZADO`, `CANCELADO`) persistido como `VARCHAR(20)`.
- `FINALIZADO` y `CANCELADO` son estados declarados y se asignan manualmente. **No hay estados calculados** y las fechas no cambian el estado por sí solas.
- `FINALIZADO` y `CANCELADO` son terminales y mutuamente excluyentes: no se finaliza un Evento cancelado ni se cancela un Evento finalizado.
- No existe `ELIMINADO` en el Evento. No hay baja lógica, no hay consulta de eliminados y no se elimina físicamente un Evento.
- **Publicar**: solo desde `BORRADOR`, con inicio futuro; cambia únicamente el estado.
- **Finalizar**: desde `BORRADOR` o `PUBLICADO`; cambia únicamente el estado. Si ya está `FINALIZADO`, no cambia nada y se informa. Si está `CANCELADO`, se rechaza.
- **Cancelar**: desde `BORRADOR` o `PUBLICADO`; cambia únicamente el estado. Si ya está `CANCELADO`, no cambia nada y se informa. Si está `FINALIZADO`, se rechaza.
- **Tickets** (según `spec-Tickets.md`): un Evento `BORRADOR` crea tickets `BORRADOR`; un Evento `PUBLICADO` crea tickets `DISPONIBLE`; un Evento `FINALIZADO` o `CANCELADO` rechaza tickets nuevos. Al publicar, los tickets `BORRADOR` pasan a `DISPONIBLE`. Al finalizar, los tickets no `ELIMINADO` pasan a `FINALIZADO`. Al cancelar no hay cascada: los tickets conservan su estado y no se pueden comprar ni usar.
- **Reloj**: el `EventoService` obtiene `LocalDateTime.now()` una sola vez por operación **solo para validar fechas de creación y publicación**. El repositorio y el mapper no reciben `ahora`.
- **Validación**: `spring-boot-starter-validation` + anotaciones `jakarta.validation` en `EventoDTORequest` (`@NotBlank`, `@NotNull`, `@Min(1)`) y `@Valid` en el controller. Las reglas de fechas y de estados se validan en el `EventoService`.
- El filtrado por estado se resuelve en SQL con igualdad directa; no hay estado efectivo.
- No se implementa validación de duplicados ni operación de edición.
- Errores de negocio: excepciones propias + `@RestControllerAdvice`. El controller no contiene lógica.
- `POST /eventos/finalizar/{id}` y `POST /eventos/cancelar/{id}` devuelven **`200 OK` con `{ mensaje, evento }`** tanto al cambiar el estado como si ya estaba en el estado destino.
- Las rutas con ID usan `@PathVariable Long id`. Las rutas literales (`/eventos/publicar/{id}`, `/eventos/finalizar/{id}` y `/eventos/cancelar/{id}`) tienen dos segmentos y no colisionan con `/eventos/{id}`.
- Tests: fuera de alcance de este plan.
- **Estado de esta iteración (2026-11-29)**: documentación y código actualizados. `EventoEstado`, `EventoService`, `EventoController`, `EventoDTOMapper` y `V1__create_table_eventos.sql` incluyen `CANCELADO`; `mvnw.cmd compile` terminó sin errores.

## 2. Orden de implementación de la iteración de tres estados

> Esta sección registra la iteración anterior, ya ejecutada y compilada. Los pasos de Cancelado están en §8.

- [x] Actualizar `AI-Interactions/spec-Evento/spec-Evento.md` con los tres estados y la finalización manual.
- [x] Actualizar `AI-Interactions/spec-Tickets/spec-Tickets.md` con el estado Finalizado del Ticket y la cascada al finalizar el Evento.
- [x] Actualizar `AI-Interactions/spec-Evento/plan-Evento.md` con este plano.
- [x] Agregar la Fase 7 a `AI-Interactions/spec-Evento/task-Evento.md`.
- [x] Editar `src/main/resources/db/migration/V1__create_table_eventos.sql` para el `CHECK` de tres estados.
- [x] Crear/actualizar `evento/entity/EventoEstado.java` con `BORRADOR`, `PUBLICADO`, `FINALIZADO`.
- [x] Actualizar `evento/entity/EventoRepository.java` con la query simplificada.
- [x] Actualizar `evento/service/EventoDTOMapper.java` sin cálculo de estado efectivo.
- [x] Actualizar `evento/service/EventoService.java` con `finalizar` y sin `darDeBaja`/`listarEliminados`/`listarTodos`.
- [x] Actualizar `evento/controller/EventoController.java` con `POST /eventos/finalizar/{id}` y sin las rutas de baja/eliminados/todos.
- [x] Ejecutar `mvnw.cmd compile`.
- [x] Revisar referencias a estados eliminados.

## 3. Migración

```sql
CREATE TABLE eventos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    inicio DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    ubicacion VARCHAR(255) NOT NULL,
    aforo INT NOT NULL,
    registrador VARCHAR(100) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_eventos_aforo CHECK (aforo >= 1),
    CONSTRAINT chk_eventos_fin CHECK (fin > inicio),
    CONSTRAINT chk_eventos_estado CHECK (estado IN ('BORRADOR', 'PUBLICADO', 'FINALIZADO', 'CANCELADO'))
);
```

- `V1__create_table_eventos.sql` ya tiene el `CHECK` de cuatro estados.
- La edición de `V1__create_table_eventos.sql` para agregar `CANCELADO` está autorizada explícitamente por el usuario el 2026-11-29. Solo es válida si la migración nunca se aplicó.
- Si la migración ya estuviera aplicada en MySQL, hay que revertir la edición y crear `V2__add_estado_cancelado.sql` con `ALTER TABLE eventos DROP CHECK chk_eventos_estado` + `ADD CONSTRAINT chk_eventos_estado CHECK (...)`, además de reparar el checksum de Flyway. La constraint existente en la base no se actualiza sola.

## 4. Consultas y estados

- Listado sin filtros: devuelve todos los Eventos, sin excluir ningún estado.
- Filtro por estado: comparación directa `e.estado = :estado` con `BORRADOR`, `PUBLICADO`, `FINALIZADO` o `CANCELADO`.
- Rango de fechas por solapamiento: `desde` → `e.fin >= :desde`; `hasta` → `e.inicio <= :hasta`.
- Búsqueda por título: coincidencia parcial, sin distinguir mayúsculas.
- No se usa `:ahora`, no se usa `estadoEfectivo` y no se usa `NOW()` de MySQL.
- Orden: `e.inicio ASC`.
- No existe consulta explícita de eliminados.
- El estado devuelto en `EventoDTOResponse` es el estado declarado del Evento.

## 5. EventoService

- `crear(EventoDTORequest)` → la validación Bean Validation ya se aplicó en el controller; después valida `fin > inicio` e `inicio` futuro con el `ahora` de la operación; vía mapper setea `BORRADOR`; guarda y devuelve `EventoDTOResponse`.
- `publicar(Long id)` → valida existencia, estado `BORRADOR` e `inicio` futuro con el mismo `ahora`; cambia a `PUBLICADO`. Si no existe o no cumple, lanza excepción de negocio.
- `finalizar(Long id)` → valida existencia. Si ya está `FINALIZADO`, devuelve `MensajeEventoResponse` con `"El evento ya estaba finalizado"` y el DTO sin cambios. Si está `CANCELADO`, lanza `EventoBusinessException("No se puede finalizar un evento cancelado")`. Si está `BORRADOR` o `PUBLICADO`, cambia a `FINALIZADO` y devuelve `"Evento finalizado"`.
- `cancelar(Long id)` → valida existencia. Si ya está `CANCELADO`, devuelve `MensajeEventoResponse` con `"El evento ya estaba cancelado"` y el DTO sin cambios. Si está `FINALIZADO`, lanza `EventoBusinessException("No se puede cancelar un evento finalizado")`. Si está `BORRADOR` o `PUBLICADO`, cambia a `CANCELADO` y devuelve `"Evento cancelado"`.
- `listar(String estado, LocalDateTime desde, LocalDateTime hasta, String titulo)` → única operación de consulta con filtros opcionales; null se ignora.
- `buscarPorId(Long id)` → si no existe, lanza `EventoNotFoundException`.
- `normalizarEstado`: acepta `Borrador`, `Publicado`, `Finalizado` y `Cancelado` (también en mayúsculas, sin espacios ni guiones). Un valor inválido se rechaza con error 400 y el mensaje `"Estado inválido: '...'. Valores permitidos: Borrador, Publicado, Finalizado, Cancelado"`.
- No existe `darDeBaja`, `listarEliminados`, `listarTodos`, `buscarPorTitulo` ni `editar`.
- No hay validación de duplicados.

## 6. Endpoints del controller

| Método | Ruta | Respuesta |
| --- | --- | --- |
| `POST` | `/eventos` | `ResponseEntity.status(HttpStatus.CREATED).body(...)`. **Sin `ServletUriComponentsBuilder`**. |
| `POST` | `/eventos/publicar/{id}` | 200 con `EventoDTOResponse` actualizado; `@PathVariable Long id` |
| `POST` | `/eventos/finalizar/{id}` | 200 con `{ mensaje, evento }`; `@PathVariable Long id` |
| `POST` | `/eventos/cancelar/{id}` | 200 con `{ mensaje, evento }`; `@PathVariable Long id` |
| `GET` | `/eventos` | 200 con listado; parámetros `estado`, `desde`, `hasta` y `titulo`; normalización en el Service |
| `GET` | `/eventos/{id}` | 200 con `EventoDTOResponse` / 404 si no existe; `@PathVariable Long id` |

Rutas eliminadas:
- `DELETE /eventos/{id}` (baja lógica).
- `GET /eventos/eliminados`.
- `GET /eventos/todos` (redundante: `GET /eventos` sin filtros ya devuelve todo).

El controller solo recibe DTOs, valida con `@Valid`, llama al Service y devuelve la respuesta indicada.

## 7. Fuera de alcance

- Edición de eventos.
- Validación de duplicados por título + inicio + ubicación.
- Entidad Ticket y registro de tickets (se especifican en `spec-Tickets.md`, pero no se implementan acá).
- Cascada de estados de Ticket al cancelar un Evento.
- Autenticación, roles o control de acceso.
- Tests.
- Modificación de `application.properties` o de cualquier otro archivo protegido.
- Estados `Eliminado`, `En curso` y cualquier estado calculado.
- Baja lógica o eliminación física de Eventos.

## 8. Iteración Cancelado (2026-11-29, implementada)

> Esta sección describe el trabajo técnico ejecutado. El código y la migración ya incluyen `CANCELADO`.

### Alcance técnico

| Pieza | Cambio |
| --- | --- |
| `V1__create_table_eventos.sql` | `CHECK (estado IN ('BORRADOR', 'PUBLICADO', 'FINALIZADO', 'CANCELADO'))` |
| `EventoEstado` | Agregar `CANCELADO` |
| `EventoDTOMapper` | Agregar `case CANCELADO -> "Cancelado"` |
| `EventoService` | Agregar `cancelar(Long id)`, rechazar `FINALIZADO` en `finalizar` y sumar `Cancelado` en `normalizarEstado` |
| `EventoController` | Agregar `POST /eventos/cancelar/{id}` |

### Pasos

- [x] Editar `V1__create_table_eventos.sql` para agregar `CANCELADO` al `CHECK`. Autorización explícita registrada el 2026-11-29. Requisito: V1 no debe estar aplicada en MySQL.
- [x] Agregar `CANCELADO` a `EventoEstado`.
- [x] Agregar el caso `CANCELADO` en `EventoDTOMapper.estadoTexto`.
- [x] Agregar `cancelar(Long id)` en `EventoService`.
- [x] Agregar en `finalizar` el rechazo cuando el Evento está `CANCELADO`.
- [x] Agregar `CANCELADO` en `normalizarEstado` y actualizar el mensaje de valores permitidos.
- [x] Agregar `POST /eventos/cancelar/{id}` en `EventoController`.
- [x] Ejecutar `mvnw.cmd compile`.
- [x] Verificar que no queden afirmaciones de "solo tres estados" fuera de las secciones históricas.

### Definition of Done

- [x] El enum, el `CHECK` y la normalización coinciden en cuatro estados.
- [x] `POST /eventos/cancelar/{id}` responde `200 { mensaje, evento }` y es idempotente.
- [x] Cancelar un Evento `FINALIZADO` y finalizar un Evento `CANCELADO` devuelven 400.
- [x] No hay cascada de estados de Ticket al cancelar.
- [x] La compilación termina sin errores.

## Checklist

### Iteración de tres estados (2026-11-27)

- [x] Leí la spec y este plan antes de implementar.
- [x] `spec-Evento.md` quedó con tres estados y finalización manual en esa iteración.
- [x] `spec-Tickets.md` quedó alineada con el Evento y con el Ticket Finalizado en esa iteración.
- [x] `task-Evento.md` tiene la Fase 7 con la tabla de supersesión.
- [x] `V1__create_table_eventos.sql` quedó con el `CHECK` de tres estados.
- [x] `EventoEstado` quedó con `BORRADOR`, `PUBLICADO`, `FINALIZADO`.
- [x] `EventoRepository` simplificado sin `estadoEfectivo` ni `ahora`.
- [x] `EventoDTOMapper` simplificado sin cálculo de estado efectivo.
- [x] `EventoService` con `finalizar` y sin `darDeBaja`/`listarEliminados`/`listarTodos`.
- [x] `EventoController` con `POST /eventos/finalizar/{id}` y sin las rutas eliminadas.
- [x] `mvnw.cmd compile` ejecutado sin errores en esa iteración.
- [x] No se tocaron `pom.xml`, `application.properties` ni otras zonas protegidas.
- [x] No se implementó la entidad Ticket ni autenticación.
- [x] Se dejó constancia de que la verificación funcional con MySQL queda fuera de alcance.

### Iteración Cancelado (2026-11-29)

- [x] `spec-Evento.md` actualizada con el cuarto estado y la operación Cancelar.
- [x] `plan-Evento.md` actualizado con decisiones, DDL, Service y endpoints de Cancelado.
- [x] `spec-Tickets.md` actualizada con el impacto del Evento Cancelado.
- [x] `task-Evento.md` actualizado con la Fase 8.
- [x] `V1__create_table_eventos.sql` con `CANCELADO` en el `CHECK`.
- [x] `EventoEstado` con `CANCELADO`.
- [x] `EventoDTOMapper` con el texto `Cancelado`.
- [x] `EventoService` con `cancelar` y los rechazos cruzados.
- [x] `EventoController` con `POST /eventos/cancelar/{id}`.
- [x] `mvnw.cmd compile` ejecutado sin errores.
- [ ] Verificación funcional con MySQL. Motivo: fuera de alcance; además V1 no debe estar aplicada o el `CHECK` nuevo no llegará a la base.
