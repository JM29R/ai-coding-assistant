# Plan de implementación — Ticket (TicketMaster)

> Fecha: 2026-11-29
> Spec: `AI-Interactions/spec-Tickets/spec-Tickets.md`
> Destino: `AI-Interactions/spec-Tickets/plan-Tickets.md`
> Estado: plan para implementación. Este documento no crea código ni migraciones; define cómo hacerlo.
> Contenido técnico. Las reglas de negocio están en la spec; este plan solo dice cómo se implementan.

## 1. Decisiones confirmadas

- Se incluye la **compra** de ticket para asignar el poseedor: `POST /tickets/comprar/{id}`.
- `GET /tickets/evento/{eventoId}` devuelve **solo tickets comprables**: ticket `DISPONIBLE` y Evento `PUBLICADO`.
- La herencia del estado incluye **cascada completa** al publicar y finalizar el Evento.
- Los tickets `ELIMINADO` se ocultan de las consultas normales y se consultan aparte en `GET /tickets/eliminados`.
- El **alta individual y el alta por cantidad** validan el aforo.
- Rutas acordadas: `POST /tickets/lote/{cantidad}` y `POST /tickets/usar/{id}`.
- La API acepta las clases `Popular`, `VIP` y `M&T`; la base guarda `POPULAR`, `VIP` y `MYT`.
- Entregable de esta fase: solo este plan, sin código ni task.

## 2. Decisiones técnicas

- Stack existente: Java 21, Spring Boot 4.0.2, Spring Web MVC, Spring Data JPA, Flyway + flyway-mysql, Lombok, MySQL y `spring-boot-starter-validation`.
- No se modifica `pom.xml` ni `application.properties`.
- Migración nueva: `src/main/resources/db/migration/V2__create_table_tickets.sql`.
- No se modifica ni se renombra `V1__create_table_eventos.sql`.
- `spring.jpa.hibernate.ddl-auto=validate`: la entidad `Ticket` debe coincidir exactamente con la tabla `tickets`.
- Módulo nuevo: `src/main/java/JMR/SDD/TicketMaster/ticket/` con subpaquetes `entity`, `service`, `controller`, `controller/DTOs` y `exception`.
- Identificador: `Long` en Java / `BIGINT AUTO_INCREMENT` en MySQL.
- La entidad `Ticket` usa `eventoId` escalar (`Long`) con FK en la base. No se agrega `@ManyToOne` ni una colección de tickets en `Evento`; el Service obtiene el Evento con `EventoRepository`.
- El estado del Ticket se persiste; no se calcula por fecha.
- El Ticket no tiene estado `CANCELADO`. Al cancelar el Evento, los tickets conservan su estado y solo se bloquean compra y uso.
- No hay edición de tickets, eliminación física, reembolsos ni autenticación.
- Tests y verificación funcional con MySQL quedan fuera de esta fase.

## 3. Migración V2

```sql
CREATE TABLE tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    clase VARCHAR(20) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    poseedor VARCHAR(100) NULL,
    estado VARCHAR(20) NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_alta DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tickets_evento
        FOREIGN KEY (evento_id) REFERENCES eventos(id) ON DELETE RESTRICT,
    CONSTRAINT chk_tickets_clase
        CHECK (clase IN ('POPULAR', 'VIP', 'MYT')),
    CONSTRAINT chk_tickets_precio
        CHECK (precio > 0),
    CONSTRAINT chk_tickets_estado
        CHECK (estado IN ('BORRADOR', 'DISPONIBLE', 'NO_DISPONIBLE', 'FINALIZADO', 'ELIMINADO')),
    INDEX idx_tickets_evento_estado (evento_id, estado),
    INDEX idx_tickets_poseedor (poseedor),
    INDEX idx_tickets_clase_estado (clase, estado)
);
```

- `fecha_alta` la setea el Service al crear; no se usa `DEFAULT CURRENT_TIMESTAMP`.
- `usado` nace en `FALSE`.
- `poseedor` es nullable: se completa al comprar.
- La FK impide tickets con Evento inexistente.
- Los índices cubren la consulta por Evento/estado, la búsqueda por poseedor y el filtro por clase.

## 4. Modelo de estados

| Operación | Estado origen | Estado destino | Condición |
| --- | --- | --- | --- |
| Alta individual o lote en Evento `BORRADOR` | — | `BORRADOR` | Evento `BORRADOR` y cupo |
| Alta individual o lote en Evento `PUBLICADO` | — | `DISPONIBLE` | Evento `PUBLICADO` y cupo |
| Publicar Evento | `BORRADOR` | `DISPONIBLE` | Cascada |
| Finalizar Evento | `BORRADOR`, `DISPONIBLE`, `NO_DISPONIBLE` | `FINALIZADO` | No `ELIMINADO` |
| Cancelar Evento | — | Sin cambio | No hay cascada |
| Comprar | `DISPONIBLE` | `NO_DISPONIBLE` | Evento `PUBLICADO`, sin poseedor |
| Usar | `NO_DISPONIBLE` | `NO_DISPONIBLE` + `usado=true` | Evento `PUBLICADO`, no usado |
| Baja lógica | Cualquiera menos `ELIMINADO` | `ELIMINADO` | — |

> “Heredar el estado del Evento” no significa copiar `CANCELADO`: el Ticket no tiene ese estado. Al cancelar, los tickets conservan su estado y se rechazan compra y uso.

## 5. Entidad y enums

### `Ticket`

`@Entity`, `@Table(name = "tickets")`, `@Getter`, `@Setter`, `@NoArgsConstructor`.

| Campo Java | Columna SQL | Tipo | Nulo |
| --- | --- | --- | --- |
| `id` | `id` | `Long` | No |
| `eventId` | `evento_id` | `Long` | No |
| `type` | `clase` | `TicketType` | No |
| `price` | `precio` | `BigDecimal` | No |
| `holder` | `poseedor` | `String` | Sí |
| `status` | `estado` | `TicketStatus` | No |
| `used` | `usado` | `boolean` | No |
| `createdAt` | `fecha_alta` | `LocalDateTime` | No |

- `@Enumerated(EnumType.STRING)` en `type` y `status`.
- `@Column(precision = 12, scale = 2)` en `price`.
- `@Column(length = 100)` en `holder`.
- `@Column(length = 20)` en `type` y `status`.

### `TicketType`

```java
public enum TicketType {
    POPULAR("Popular"),
    VIP("VIP"),
    MYT("M&T");
}
```

- La API acepta `Popular`, `VIP` y `M&T` sin distinguir mayúsculas/minúsculas.
- También acepta `MYT` como alias técnico.
- Un valor inválido lanza `TicketBusinessException` con el mensaje:
  `Clase inválida: '...'. Valores permitidos: Popular, VIP, M&T`.

### `TicketStatus`

```java
public enum TicketStatus {
    BORRADOR("Borrador"),
    DISPONIBLE("Disponible"),
    NO_DISPONIBLE("No disponible"),
    FINALIZADO("Finalizado"),
    ELIMINADO("Eliminado");
}
```

- El texto de respuesta es el de la spec.
- No existe `CANCELADO`.

## 6. DTOs

### `TicketDTORequest`

```java
public record TicketDTORequest(
        @NotNull(message = "El evento es obligatorio")
        @Positive(message = "El evento debe ser válido")
        Long eventoId,

        @NotBlank(message = "La clase es obligatoria")
        String clase,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal precio
) {
}
```

- No incluye `poseedor`, `estado`, `usado` ni `fechaAlta`: esos valores los asigna el Service.
- `@Digits(10,2)` coincide con `DECIMAL(12,2)` y evita que MySQL redondee un precio a 0.

### `TicketDTOResponse`

```java
public record TicketDTOResponse(
        Long id,
        Long eventoId,
        String clase,
        BigDecimal precio,
        String poseedor,
        String estado,
        boolean usado,
        LocalDateTime fechaAlta
) {
}
```

### `CompraTicketDTORequest`

```java
public record CompraTicketDTORequest(
        @NotBlank(message = "El poseedor es obligatorio")
        @Size(max = 100, message = "El poseedor no puede superar los 100 caracteres")
        String poseedor
) {
}
```

### `MensajeTicketResponse`

```java
public record MensajeTicketResponse(String mensaje, TicketDTOResponse ticket) {
}
```

### `TicketDTOMapper`

```java
Ticket toDomain(TicketDTORequest request, Evento evento,
                TicketType type, TicketStatus status, LocalDateTime ahora);

TicketDTOResponse toResponse(Ticket ticket);
```

- `toDomain` copia `eventoId`, `type`, `price`, deja `holder=null`, `used=false`, setea `createdAt=ahora` y el `status` recibido.
- `toResponse` traduce `type` y `status` a su texto legible.

## 7. Repositorio

`TicketRepository extends JpaRepository<Ticket, Long>`.

### Bloqueo para mutaciones

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT t FROM Ticket t WHERE t.id = :id")
Optional<Ticket> findByIdForUpdate(@Param("id") Long id);
```

### Aforo

```java
long countByEventId(Long eventId);
```

Cuenta **todos** los tickets del Evento, incluidos `FINALIZADO` y `ELIMINADO`.

### Comprables por Evento

```java
@Query("""
        SELECT t FROM Ticket t, Evento e
        WHERE t.eventId = e.id
          AND t.eventId = :eventoId
          AND t.status = :disponible
          AND e.estado = :publicado
        ORDER BY t.id ASC
        """)
List<Ticket> listarComprablesPorEvento(@Param("eventoId") Long eventoId,
                                       @Param("disponible") TicketStatus disponible,
                                       @Param("publicado") EventoEstado publicado);
```

Devuelve solo tickets `DISPONIBLE` de Eventos `PUBLICADO`. Si el Evento está `BORRADOR`, `FINALIZADO` o `CANCELADO`, la lista queda vacía.

### Listado normal

```java
@Query("""
        SELECT t FROM Ticket t
        WHERE t.status <> :eliminado
        ORDER BY t.id ASC
        """)
List<Ticket> listarNoEliminados(@Param("eliminado") TicketStatus eliminado);
```

### Búsqueda por poseedor

```java
@Query("""
        SELECT t FROM Ticket t
        WHERE t.status <> :eliminado
          AND LOWER(t.holder) LIKE LOWER(CONCAT('%', :holder, '%'))
        ORDER BY t.id ASC
        """)
List<Ticket> buscarPorPoseedor(@Param("holder") String holder,
                               @Param("eliminado") TicketStatus eliminado);
```

- Parcial y sin distinguir mayúsculas.
- Excluye `ELIMINADO`.

### Filtro por clase

```java
@Query("""
        SELECT t FROM Ticket t
        WHERE t.status <> :eliminado
          AND t.type = :type
        ORDER BY t.id ASC
        """)
List<Ticket> listarPorClase(@Param("type") TicketType type,
                            @Param("eliminado") TicketStatus eliminado);
```

### Eliminados

```java
List<Ticket> findByStatusOrderByIdAsc(TicketStatus status);
```

Se invoca con `TicketStatus.ELIMINADO`.

### Actualizaciones masivas para la cascada

```java
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("""
        UPDATE Ticket t
        SET t.status = :nuevo
        WHERE t.eventId = :eventoId
          AND t.status = :anterior
        """)
int actualizarEstadoDeTickets(@Param("eventoId") Long eventoId,
                              @Param("anterior") TicketStatus anterior,
                              @Param("nuevo") TicketStatus nuevo);

@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("""
        UPDATE Ticket t
        SET t.status = :nuevo
        WHERE t.eventId = :eventoId
          AND t.status <> :excluido
        """)
int finalizarTicketsDeEvento(@Param("eventoId") Long eventoId,
                             @Param("nuevo") TicketStatus nuevo,
                             @Param("excluido") TicketStatus excluido);
```

## 8. Servicio

`TicketService` depende de `TicketRepository`, `EventoRepository` y `TicketDTOMapper`.

```java
TicketDTOResponse crear(TicketDTORequest request);

List<TicketDTOResponse> crearLote(int cantidad, TicketDTORequest request);

List<TicketDTOResponse> listarTodos();

TicketDTOResponse buscarPorId(Long id);

List<TicketDTOResponse> buscarPorPoseedor(String nombre);

List<TicketDTOResponse> listarComprablesPorEvento(Long eventoId);

List<TicketDTOResponse> listarEliminados();

List<TicketDTOResponse> listarPorClase(String clase);

MensajeTicketResponse darDeBaja(Long id);

MensajeTicketResponse usar(Long id);

MensajeTicketResponse comprar(Long id, CompraTicketDTORequest request);
```

### Reglas de `crear`

1. `@Transactional`.
2. `ahora = LocalDateTime.now()`.
3. Normalizar la clase a `TicketType`.
4. Buscar el Evento con `EventoRepository.findByIdForUpdate`.
5. Si no existe → `EventoNotFoundException` (404).
6. Si está `FINALIZADO` → `TicketBusinessException("No se pueden crear tickets para un evento finalizado")`.
7. Si está `CANCELADO` → `TicketBusinessException("No se pueden crear tickets para un evento cancelado")`.
8. Si está `BORRADOR` → estado `BORRADOR`; si está `PUBLICADO` → estado `DISPONIBLE`.
9. Contar todos los tickets del Evento con `countByEventId`.
10. Si `ocupados >= aforo` → `TicketBusinessException("No hay cupo disponible para el evento")`.
11. Crear, guardar y devolver `TicketDTOResponse`.

### Reglas de `crearLote`

1. `@Transactional`.
2. Si `cantidad <= 0` → `TicketBusinessException("La cantidad debe ser mayor que 0")`.
3. Bloquear el Evento y validar estado igual que en `crear`.
4. Calcular `cuposDisponibles = aforo - countByEventId(eventoId)`.
5. Si `cantidad > cuposDisponibles` → `TicketBusinessException("Cupo insuficiente. Cupos disponibles: " + cuposDisponibles)`.
6. Crear todos los tickets con el mismo Evento, clase, precio, estado y `ahora`.
7. `saveAll` y devolver la lista.
8. Si falla cualquier alta, no se guarda ninguna: la transacción revierte el lote completo.

### Reglas de consulta

- `listarTodos`: todos menos `ELIMINADO`.
- `buscarPorId`: si no existe o está `ELIMINADO` → `TicketNotFoundException` (404).
- `buscarPorPoseedor`: trim; si queda vacío → `TicketBusinessException("El nombre del poseedor es obligatorio")`; búsqueda parcial e insensible a mayúsculas; excluye `ELIMINADO`.
- `listarComprablesPorEvento`: si el Evento no existe → `EventoNotFoundException` (404); si existe pero no está `PUBLICADO` → lista vacía; si está `PUBLICADO` → tickets `DISPONIBLE`.
- `listarEliminados`: solo `ELIMINADO`.
- `listarPorClase`: normaliza la clase; inválida → `TicketBusinessException`; excluye `ELIMINADO`.
- Sin coincidencias → `200 OK` con lista vacía.

### Reglas de `comprar`

1. `@Transactional`.
2. Buscar el ticket con `findByIdForUpdate`; si no existe → 404.
3. Si está `ELIMINADO` → `TicketBusinessException("No se puede comprar un ticket eliminado")`.
4. Si ya tiene poseedor → `TicketBusinessException("El ticket ya tiene poseedor")`.
5. Si no está `DISPONIBLE` → `TicketBusinessException("Solo se puede comprar un ticket disponible")`.
6. Buscar el Evento; si no está `PUBLICADO` → `TicketBusinessException("No se puede comprar un ticket de un evento que no está publicado")`.
7. Asignar `poseedor` (trim), pasar a `NO_DISPONIBLE`, guardar y devolver `MensajeTicketResponse("Ticket comprado", dto)`.

### Reglas de `usar`

1. `@Transactional`.
2. Buscar el ticket con `findByIdForUpdate`; si no existe → 404.
3. Si está `ELIMINADO` → `TicketBusinessException("No se puede usar un ticket eliminado")`.
4. Si `usado == true` → `200` con `MensajeTicketResponse("El ticket ya estaba usado", dto)`.
5. Si no está `NO_DISPONIBLE` o no tiene poseedor → `TicketBusinessException("Solo se puede usar un ticket comprado")`.
6. Si el Evento no está `PUBLICADO` → `TicketBusinessException("No se puede usar un ticket de un evento que no está publicado")`.
7. Setear `usado=true`, guardar y devolver `MensajeTicketResponse("Ticket usado", dto)`.

### Reglas de `darDeBaja`

1. `@Transactional`.
2. Buscar el ticket con `findByIdForUpdate`; si no existe → 404.
3. Si ya está `ELIMINADO` → `200` con `MensajeTicketResponse("El ticket ya estaba eliminado", dto)`.
4. En cualquier otro estado, pasar a `ELIMINADO`, guardar y devolver `MensajeTicketResponse("Ticket eliminado", dto)`.

## 9. Cascada con Evento

La cascada requiere tocar el módulo Evento, porque hoy `EventoService` no conoce tickets.

### `EventoRepository`

Agregar:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT e FROM Evento e WHERE e.id = :id")
Optional<Evento> findByIdForUpdate(@Param("id") Long id);
```

### `EventoService`

- Inyectar `TicketRepository`.
- Anotar `publicar`, `finalizar` y `cancelar` con `@Transactional`.
- Usar `findByIdForUpdate` en esas operaciones para serializar con el alta de tickets.

| Operación | Cambio en Evento | Cambio en tickets |
| --- | --- | --- |
| `publicar` | `BORRADOR` → `PUBLICADO` | `BORRADOR` → `DISPONIBLE`; el resto no cambia |
| `finalizar` | `BORRADOR` o `PUBLICADO` → `FINALIZADO` | Todos menos `ELIMINADO` → `FINALIZADO`; los `ELIMINADO` quedan igual |
| `cancelar` | `BORRADOR` o `PUBLICADO` → `CANCELADO` | Sin cambios |

- Si el Evento ya está `FINALIZADO`, `finalizar` sigue siendo idempotente y no vuelve a tocar tickets.
- Si el Evento ya está `CANCELADO`, `cancelar` sigue siendo idempotente y no toca tickets.
- No se modifica `Evento`, `EventoDTOMapper` ni `EventoController`.
- No hay dependencia circular: `EventoService → TicketRepository` y `TicketService → EventoRepository`.

## 10. Endpoints

| Método | Ruta | Body | Respuesta |
| --- | --- | --- | --- |
| `POST` | `/tickets` | `TicketDTORequest` | `201` con `TicketDTOResponse` |
| `POST` | `/tickets/lote/{cantidad}` | `TicketDTORequest` | `201` con `List<TicketDTOResponse>` |
| `GET` | `/tickets` | — | `200` con no eliminados |
| `GET` | `/tickets/{id}` | — | `200` con `TicketDTOResponse` / `404` |
| `GET` | `/tickets/poseedor?nombre=...` | — | `200` con coincidencias parciales |
| `GET` | `/tickets/evento/{eventoId}` | — | `200` con comprables / `404` si el Evento no existe |
| `GET` | `/tickets/eliminados` | — | `200` con eliminados |
| `GET` | `/tickets/clase/{clase}` | — | `200` con tickets de esa clase, sin eliminados |
| `DELETE` | `/tickets/{id}` | — | `200` con `MensajeTicketResponse` |
| `POST` | `/tickets/usar/{id}` | — | `200` con `MensajeTicketResponse` |
| `POST` | `/tickets/comprar/{id}` | `CompraTicketDTORequest` | `200` con `MensajeTicketResponse` |

Detalles:

- `POST /tickets/lote/{cantidad}` usa `@PathVariable @Positive int cantidad` y `@Valid @RequestBody TicketDTORequest`.
- `GET /tickets/{id}` y `DELETE /tickets/{id}` usan `@GetMapping("/{id:\\d+}")` y `@DeleteMapping("/{id:\\d+}")` para no chocar con `/eliminados`, `/poseedor`, `/evento/{eventoId}` ni `/clase/{clase}`.
- `GET /tickets/clase/M&T` debe enviarse como `GET /tickets/clase/M%26T`.
- El controller usa `@Validated` para validar `@Positive` en el path variable.
- El controller solo recibe DTOs, valida y delega en el Service. No contiene reglas de negocio.

## 11. Errores

`TicketExceptionHandler` con `@RestControllerAdvice`:

- `TicketNotFoundException` → `404` con `{ "mensaje": "..." }`.
- `TicketBusinessException` → `400` con `{ "mensaje": "..." }`.
- `ConstraintViolationException` → `400` con el mensaje de la restricción.
- `MethodArgumentNotValidException` sigue siendo manejada por `EventoExceptionHandler` para no duplicar advice.
- Opcional: `HttpMessageNotReadableException` → `400` con `"JSON inválido"`.

Mensajes principales:

| Caso | HTTP | Mensaje |
| --- | --- | --- |
| Evento inexistente | 404 | `Evento no encontrado con id X` |
| Ticket inexistente o eliminado en consulta normal | 404 | `Ticket no encontrado con id X` |
| Evento finalizado | 400 | `No se pueden crear tickets para un evento finalizado` |
| Evento cancelado | 400 | `No se pueden crear tickets para un evento cancelado` |
| Cantidad <= 0 | 400 | `La cantidad debe ser mayor que 0` |
| Cupo insuficiente | 400 | `Cupo insuficiente. Cupos disponibles: X` |
| Clase inválida | 400 | `Clase inválida: '...'. Valores permitidos: Popular, VIP, M&T` |
| Precio <= 0 | 400 | `El precio debe ser mayor que 0` |
| Compra no disponible | 400 | `Solo se puede comprar un ticket disponible` |
| Ticket ya comprado | 400 | `El ticket ya tiene poseedor` |
| Compra/uso con Evento no publicado | 400 | `No se puede comprar/usar un ticket de un evento que no está publicado` |
| Uso sin compra | 400 | `Solo se puede usar un ticket comprado` |
| Ticket ya usado | 200 | `El ticket ya estaba usado` |
| Baja de ticket ya eliminado | 200 | `El ticket ya estaba eliminado` |
| Búsqueda por poseedor vacía | 400 | `El nombre del poseedor es obligatorio` |
| Sin coincidencias | 200 | Lista vacía |

## 12. Orden de implementación

### Fase 0 — Precondiciones

- [ ] Confirmar que `V2__create_table_tickets.sql` no existe.
- [ ] Confirmar que no hay código de Ticket.
- [ ] Confirmar que `V1` no se modifica.

### Fase 1 — Migración

- [ ] Crear `V2__create_table_tickets.sql` con el DDL de §3.
- [ ] Verificar FK, checks e índices.

### Fase 2 — Entidad

- [ ] Crear `TicketType`.
- [ ] Crear `TicketStatus`.
- [ ] Crear `Ticket` con el mapeo de §5.

### Fase 3 — Repositorio

- [ ] Crear `TicketRepository` con `findByIdForUpdate`, `countByEventId`, `listarComprablesPorEvento`, `listarNoEliminados`, `buscarPorPoseedor`, `listarPorClase`, `findByStatusOrderByIdAsc` y las actualizaciones masivas.

### Fase 4 — Contratos y soporte

- [ ] Crear `TicketDTORequest`.
- [ ] Crear `TicketDTOResponse`.
- [ ] Crear `CompraTicketDTORequest`.
- [ ] Crear `MensajeTicketResponse`.
- [ ] Crear `TicketDTOMapper`.
- [ ] Crear `TicketNotFoundException`.
- [ ] Crear `TicketBusinessException`.

### Fase 5 — Lógica de negocio

- [ ] Crear `TicketService` con `crear`, `crearLote`, consultas, `darDeBaja`, `usar` y `comprar`.
- [ ] Implementar validación de Evento, clase, precio, aforo y estados.
- [ ] Implementar transacciones y bloqueos.

### Fase 6 — Cascada con Evento

- [ ] Agregar `findByIdForUpdate` a `EventoRepository`.
- [ ] Inyectar `TicketRepository` en `EventoService`.
- [ ] Anotar `publicar`, `finalizar` y `cancelar` con `@Transactional`.
- [ ] Publicar: `BORRADOR` → `DISPONIBLE`.
- [ ] Finalizar: no eliminados → `FINALIZADO`.
- [ ] Cancelar: sin cambios en tickets.

### Fase 7 — HTTP

- [ ] Crear `TicketController` con los 11 endpoints de §10.
- [ ] Crear `TicketExceptionHandler`.
- [ ] Verificar que no se duplique el manejo de `MethodArgumentNotValidException`.

### Fase 8 — Verificación

- [ ] Ejecutar `mvnw.cmd compile`.
- [ ] Revisar que la entidad coincida con el DDL.
- [ ] Revisar que no queden referencias a estados inexistentes.
- [ ] Verificar funcionalmente con MySQL (fuera de esta fase).

## 13. Fuera de alcance

- Edición de tickets.
- Eliminación física.
- Cancelación de tickets o reembolsos.
- Fecha de uso: se usa solo el booleano `usado`.
- Autenticación, roles o control de acceso.
- Tests automatizados.
- Modificación de `pom.xml`, `application.properties`, `V1` o zonas protegidas.
- Cambios en `Evento`, `EventoDTOMapper` o `EventoController`.
- Frontend.

## 14. Decisiones que requieren validación

- `GET /tickets/evento/{eventoId}` devuelve solo comprables. Si el Evento está `BORRADOR`, `FINALIZADO` o `CANCELADO`, devuelve lista vacía; si no existe, 404.
- `GET /tickets/{id}` devuelve 404 para tickets `ELIMINADO`; el detalle de eliminados solo se ve en `GET /tickets/eliminados`.
- `GET /tickets` y `GET /tickets/poseedor` excluyen `ELIMINADO`.
- La búsqueda por poseedor vacía devuelve 400.
- Se incluye `GET /tickets/clase/{clase}` porque la spec pide consulta por clase. Si no se quiere, se quita.
- `M&T` se guarda como `MYT` en la base y se muestra como `M&T` en la API.
- `eventoId` es escalar; no se agrega relación JPA `@ManyToOne` ni colección en `Evento`.
- `fechaAlta` la setea el Service, no la base.
- `DELETE` y `POST /usar` son idempotentes y responden 200 con mensaje.
- `POST /comprar` no es idempotente: la segunda compra se rechaza.
- Los listados sin resultados responden 200 con lista vacía.
- La compra y el uso se bloquean si el Evento no está `PUBLICADO`.

## Checklist

- [x] Leí `AGENTS.md` y `spec-Tickets.md`.
- [x] Revisé `V1__create_table_eventos.sql` y el módulo Evento.
- [x] Confirmé que no existe `V2` ni código de Ticket.
- [x] Registré las decisiones confirmadas por el usuario.
- [x] Creé `AI-Interactions/spec-Tickets/plan-Tickets.md`.
- [ ] Crear `V2__create_table_tickets.sql`.
- [ ] Crear `TicketType` y `TicketStatus`.
- [ ] Crear la entidad `Ticket`.
- [ ] Crear `TicketRepository` con la query de comprables por Evento.
- [ ] Crear DTOs, mapper y excepciones.
- [ ] Crear `TicketService`.
- [ ] Modificar `EventoRepository` y `EventoService` para la cascada.
- [ ] Crear `TicketController` y `TicketExceptionHandler`.
- [ ] Ejecutar `mvnw.cmd compile`.
- [ ] Verificar funcionalmente con MySQL.
- [x] No leí ni expuse variables de entorno.
- [x] No modifiqué `pom.xml`, `application.properties`, `V1` ni zonas protegidas.
- [x] No creé código en esta fase.
