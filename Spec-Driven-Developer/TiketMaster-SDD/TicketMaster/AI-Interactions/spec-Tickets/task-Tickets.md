# Tasks — Ticket (TicketMaster)

> Fecha: 2026-11-29
> Spec: `AI-Interactions/spec-Tickets/spec-Tickets.md`
> Plan: `AI-Interactions/spec-Tickets/plan-Tickets.md`
> Regla de marcado: marcar `- [x]` SOLO después de ejecutar y verificar. Si no se pudo, dejar `- [x]` y explicar el motivo.
> Fuera de alcance: tests automatizados, verificación funcional con MySQL, autenticación, edición de tickets, eliminación física, cambios en `pom.xml`, `application.properties`, `V1` o zonas protegidas.

## Decisiones fijas

Estas decisiones ya fueron validadas. El agente implementador no debe cambiarlas sin autorización explícita.

- Se incluye `POST /tickets/comprar/{id}` para asignar el poseedor.
- `GET /tickets/evento/{eventoId}` devuelve solo tickets comprables: `DISPONIBLE` + Evento `PUBLICADO`.
- La cascada del Evento es completa: publicar pasa tickets `BORRADOR` a `DISPONIBLE`; finalizar pasa todos los no `ELIMINADO` a `FINALIZADO`; cancelar no cambia tickets.
- Los tickets `ELIMINADO` se ocultan de `GET /tickets`, `GET /tickets/{id}`, búsqueda por poseedor y filtro por clase. Se consultan en `GET /tickets/eliminados`.
- El alta individual y `POST /tickets/lote/{cantidad}` validan el aforo.
- Rutas: `POST /tickets/lote/{cantidad}` y `POST /tickets/usar/{id}`.
- La API acepta `Popular`, `VIP` y `M&T`; la base guarda `POPULAR`, `VIP` y `MYT`.
- `eventoId` es un `Long` escalar; no se agrega `@ManyToOne` ni colección de tickets en `Evento`.
- No se modifica `V1__create_table_eventos.sql`.

## Contrato de endpoints

| Método | Ruta | Body | Respuesta |
| --- | --- | --- | --- |
| `POST` | `/tickets` | `TicketDTORequest` | `201` con `TicketDTOResponse` |
| `POST` | `/tickets/lote/{cantidad}` | `TicketDTORequest` | `201` con `List<TicketDTOResponse>` |
| `GET` | `/tickets` | — | `200` con no eliminados |
| `GET` | `/tickets/{id}` | — | `200` / `404` |
| `GET` | `/tickets/poseedor?nombre=...` | — | `200` con coincidencias |
| `GET` | `/tickets/evento/{eventoId}` | — | `200` con comprables / `404` si el Evento no existe |
| `GET` | `/tickets/eliminados` | — | `200` con eliminados |
| `GET` | `/tickets/clase/{clase}` | — | `200` con tickets de esa clase, sin eliminados |
| `DELETE` | `/tickets/{id}` | — | `200` con `MensajeTicketResponse` |
| `POST` | `/tickets/usar/{id}` | — | `200` con `MensajeTicketResponse` |
| `POST` | `/tickets/comprar/{id}` | `CompraTicketDTORequest` | `200` con `MensajeTicketResponse` |

## Árbol de ejecución

```text
Fase 0 — Precondiciones
└── T00   Verificar base del proyecto

Fase 1 — Migración
└── T01   V2__create_table_tickets.sql

Fase 2 — Modelo
├── T02   TicketType.java
├── T03   TicketStatus.java
└── T04   Ticket.java

Fase 3 — Persistencia
└── T05   TicketRepository.java

Fase 4 — Contratos y soporte
├── T06   TicketDTORequest.java
├── T07   TicketDTOResponse.java
├── T08   CompraTicketDTORequest.java
├── T09   MensajeTicketResponse.java
├── T10   TicketDTOMapper.java
└── T11   Excepciones de Ticket

Fase 5 — Cascada con Evento
├── T12   EventoRepository.findByIdForUpdate
└── T13   EventoService: publicar/finalizar/cancelar

Fase 6 — Lógica de Ticket
├── T14   TicketService: alta individual y lote
└── T15   TicketService: consultas, compra, uso y baja

Fase 7 — HTTP
├── T16   TicketController.java
└── T17   TicketExceptionHandler.java

Fase 8 — Verificación
├── T18   Compilación
└── T19   Revisión final
```

---

## Fase 0 — Precondiciones

### T00 — Verificar base del proyecto

- **Objetivo**: confirmar que el proyecto está listo y que no se pisa trabajo existente.
- **Depende de**: ninguna.
- **Archivos de lectura**: `pom.xml`, `src/main/resources/application.properties`, `src/main/resources/db/migration/`, `src/main/java/JMR/SDD/TicketMaster/evento/`.
- **Pasos**:
  - [x] Confirmar que existe `V1__create_table_eventos.sql` y que no se va a modificar.
  - [x] Confirmar que no existe `V2__create_table_tickets.sql`.
  - [x] Confirmar que no existe el paquete `JMR.SDD.TicketMaster.ticket`.
  - [x] Confirmar que `spring.jpa.hibernate.ddl-auto=validate`.
  - [x] Confirmar que `pom.xml` ya tiene `spring-boot-starter-validation`.
  - [x] Confirmar que `EventoService` no conoce tickets todavía.
- **Definition of Done**:
  - [x] No se encontró una implementación previa de Ticket.
  - [x] No se modificó ningún archivo en esta fase.
- **Cubre**: precondiciones del plan.

---

## Fase 1 — Migración

### T01 — Crear `V2__create_table_tickets.sql`

- **Objetivo**: crear la tabla `tickets` con sus restricciones e índices.
- **Depende de**: T00.
- **Archivo**: `src/main/resources/db/migration/V2__create_table_tickets.sql`.
- **Pasos**:
  - [x] Crear el archivo con esta DDL:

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

  - [x] Verificar que la FK apunta a `eventos(id)`.
  - [x] Verificar que los checks usan exactamente los valores de los enums.
  - [x] No modificar `V1__create_table_eventos.sql`.
- **Definition of Done**:
  - [x] La migración existe y es la única migración nueva.
  - [x] La tabla tiene 8 columnas, PK, FK, 3 checks y 3 índices.
- **Cubre**: plan §3.

---

## Fase 2 — Modelo

### T02 — Crear `TicketType`

- **Objetivo**: representar la clase de entrada.
- **Depende de**: T00.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/entity/TicketType.java`.
- **Pasos**:
  - [x] Declarar `POPULAR("Popular")`, `VIP("VIP")` y `MYT("M&T")`.
  - [x] Agregar un método para normalizar texto: aceptar `Popular`, `VIP`, `M&T` y `MYT` sin distinguir mayúsculas/minúsculas.
  - [x] Un valor inválido debe lanzar `TicketBusinessException` con:
    `Clase inválida: '...'. Valores permitidos: Popular, VIP, M&T`.
- **Definition of Done**:
  - [x] El enum coincide con el check `chk_tickets_clase`.
  - [x] `M&T` se muestra como `M&T` y se persiste como `MYT`.
- **Cubre**: spec §2 y plan §5.

### T03 — Crear `TicketStatus`

- **Objetivo**: representar los estados del ticket.
- **Depende de**: T00.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/entity/TicketStatus.java`.
- **Pasos**:
  - [x] Declarar `BORRADOR("Borrador")`.
  - [x] Declarar `DISPONIBLE("Disponible")`.
  - [x] Declarar `NO_DISPONIBLE("No disponible")`.
  - [x] Declarar `FINALIZADO("Finalizado")`.
  - [x] Declarar `ELIMINADO("Eliminado")`.
  - [x] No agregar `CANCELADO`.
- **Definition of Done**:
  - [x] El enum coincide con el check `chk_tickets_estado`.
  - [x] Cada constante tiene su texto legible.
- **Cubre**: spec §2 y plan §4.

### T04 — Crear la entidad `Ticket`

- **Objetivo**: mapear la tabla `tickets`.
- **Depende de**: T01, T02, T03.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/entity/Ticket.java`.
- **Pasos**:
  - [x] Anotar con `@Entity`, `@Table(name = "tickets")`, `@Getter`, `@Setter` y `@NoArgsConstructor`.
  - [x] Declarar `id Long` con `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
  - [x] Declarar `eventId Long` con `@Column(name = "evento_id", nullable = false)`.
  - [x] Declarar `type TicketType` con `@Enumerated(EnumType.STRING)` y `@Column(name = "clase", nullable = false, length = 20)`.
  - [x] Declarar `price BigDecimal` con `@Column(name = "precio", nullable = false, precision = 12, scale = 2)`.
  - [x] Declarar `holder String` con `@Column(name = "poseedor", length = 100)`.
  - [x] Declarar `status TicketStatus` con `@Enumerated(EnumType.STRING)` y `@Column(name = "estado", nullable = false, length = 20)`.
  - [x] Declarar `used boolean` con `@Column(name = "usado", nullable = false)`.
  - [x] Declarar `createdAt LocalDateTime` con `@Column(name = "fecha_alta", nullable = false)`.
  - [x] No agregar `@ManyToOne`.
- **Definition of Done**:
  - [x] La entidad coincide exactamente con la tabla de T01.
  - [x] Compila sin errores.
- **Cubre**: plan §5.

---

## Fase 3 — Persistencia

### T05 — Crear `TicketRepository`

- **Objetivo**: encapsular consultas, conteo y actualizaciones masivas.
- **Depende de**: T04.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/entity/TicketRepository.java`.
- **Pasos**:
  - [x] Extender `JpaRepository<Ticket, Long>`.
  - [x] Agregar `findByIdForUpdate` con `@Lock(LockModeType.PESSIMISTIC_WRITE)` y `@Query("SELECT t FROM Ticket t WHERE t.id = :id")`.
  - [x] Agregar `long countByEventId(Long eventId)` para contar todos los tickets del Evento.
  - [x] Agregar `listarComprablesPorEvento` con JPQL que una `Ticket` y `Evento` por `eventId`, filtre `ticket.status = DISPONIBLE` y `evento.estado = PUBLICADO`, y ordene por `t.id ASC`.
  - [x] Agregar `listarNoEliminados` con JPQL que filtre `status <> ELIMINADO` y ordene por `t.id ASC`.
  - [x] Agregar `buscarPorPoseedor` con JPQL que use `LOWER(t.holder) LIKE LOWER(CONCAT('%', :holder, '%'))`, excluya `ELIMINADO` y ordene por `t.id ASC`.
  - [x] Agregar `listarPorClase` con JPQL que filtre por `type`, excluya `ELIMINADO` y ordene por `t.id ASC`.
  - [x] Agregar `findByStatusOrderByIdAsc(TicketStatus status)` para la consulta de eliminados.
  - [x] Agregar `actualizarEstadoDeTickets(eventoId, anterior, nuevo)` con `@Modifying`.
  - [x] Agregar `finalizarTicketsDeEvento(eventoId, nuevo, excluido)` con `@Modifying`.
- **Definition of Done**:
  - [x] Todas las consultas usan parámetros, no concatenación de SQL.
  - [x] `countByEventId` cuenta todos los estados.
  - [x] La query de comprables exige Evento `PUBLICADO`.
- **Cubre**: plan §7.

---

## Fase 4 — Contratos y soporte

### T06 — Crear `TicketDTORequest`

- **Objetivo**: definir el contrato de alta individual y por lote.
- **Depende de**: T04.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/DTOs/TicketDTORequest.java`.
- **Pasos**:
  - [x] Crear un `record` con `eventoId`, `clase` y `precio`.
  - [x] En `eventoId`: `@NotNull` y `@Positive`.
  - [x] En `clase`: `@NotBlank`.
  - [x] En `precio`: `@NotNull`, `@DecimalMin(value = "0.01")` y `@Digits(integer = 10, fraction = 2)`.
  - [x] No incluir `poseedor`, `estado`, `usado` ni `fechaAlta`.
- **Definition of Done**:
  - [x] El record compila con las anotaciones `jakarta.validation`.
  - [x] Los mensajes están en español.
- **Cubre**: plan §6.

### T07 — Crear `TicketDTOResponse`

- **Objetivo**: definir el contrato de salida.
- **Depende de**: T02, T03.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/DTOs/TicketDTOResponse.java`.
- **Pasos**:
  - [x] Crear un `record` con `id`, `eventoId`, `clase`, `precio`, `poseedor`, `estado`, `usado` y `fechaAlta`.
  - [x] `clase` y `estado` son `String` legibles.
  - [x] `usado` es `boolean`.
- **Definition of Done**:
  - [x] El record compila.
  - [x] Puede representar los cinco estados del ticket.
- **Cubre**: plan §6.

### T08 — Crear `CompraTicketDTORequest`

- **Objetivo**: recibir el poseedor al comprar.
- **Depende de**: T00.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/DTOs/CompraTicketDTORequest.java`.
- **Pasos**:
  - [x] Crear un `record` con `poseedor`.
  - [x] Aplicar `@NotBlank` y `@Size(max = 100)`.
- **Definition of Done**:
  - [x] El record compila.
- **Cubre**: plan §6.

### T09 — Crear `MensajeTicketResponse`

- **Objetivo**: responder operaciones con mensaje y ticket actualizado.
- **Depende de**: T07.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/DTOs/MensajeTicketResponse.java`.
- **Pasos**:
  - [x] Crear un `record` con `mensaje` y `ticket`.
  - [x] `ticket` es `TicketDTOResponse`.
- **Definition of Done**:
  - [x] El record compila.
- **Cubre**: plan §6.

### T10 — Crear `TicketDTOMapper`

- **Objetivo**: convertir entre DTO y entidad.
- **Depende de**: T04, T06, T07.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/service/TicketDTOMapper.java`.
- **Pasos**:
  - [x] Anotar con `@Component`.
  - [x] Implementar `toDomain(TicketDTORequest request, Evento evento, TicketType type, TicketStatus status, LocalDateTime ahora)`.
  - [x] `toDomain` debe setear `eventId`, `type`, `price`, `holder=null`, `used=false`, `createdAt=ahora` y `status`.
  - [x] Implementar `toResponse(Ticket ticket)`.
  - [x] `toResponse` debe traducir `TicketType` y `TicketStatus` a su texto legible.
- **Definition of Done**:
  - [x] No se usa `LocalDateTime.now()` dentro del mapper.
  - [x] El mapper no accede a repositorios.
- **Cubre**: plan §6.

### T11 — Crear excepciones de Ticket

- **Objetivo**: distinguir ticket inexistente de regla de negocio.
- **Depende de**: T00.
- **Archivos**:
  - `src/main/java/JMR/SDD/TicketMaster/ticket/exception/TicketNotFoundException.java`
  - `src/main/java/JMR/SDD/TicketMaster/ticket/exception/TicketBusinessException.java`
- **Pasos**:
  - [x] Crear `TicketNotFoundException` como `RuntimeException`.
  - [x] Crear `TicketBusinessException` como `RuntimeException`.
  - [x] Usar mensajes descriptivos en español.
- **Definition of Done**:
  - [x] Ambas excepciones compilan.
- **Cubre**: plan §11.

---

## Fase 5 — Cascada con Evento

### T12 — Agregar bloqueo a `EventoRepository`

- **Objetivo**: serializar la cascada con el alta de tickets.
- **Depende de**: T00.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/evento/entity/EventoRepository.java`.
- **Pasos**:
  - [x] Agregar `findByIdForUpdate` con `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
  - [x] Usar `@Query("SELECT e FROM Evento e WHERE e.id = :id")`.
  - [x] No cambiar las consultas existentes.
- **Definition of Done**:
  - [x] El método compila y devuelve `Optional<Evento>`.
- **Cubre**: plan §9.

### T13 — Implementar la cascada en `EventoService`

- **Objetivo**: actualizar tickets al publicar y finalizar un Evento.
- **Depende de**: T05, T12.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/evento/service/EventoService.java`.
- **Pasos**:
  - [x] Inyectar `TicketRepository` en el constructor.
  - [x] Anotar `publicar`, `finalizar` y `cancelar` con `@Transactional`.
  - [x] Usar `findByIdForUpdate` en esas tres operaciones.
  - [x] En `publicar`, después de guardar el Evento, llamar a `actualizarEstadoDeTickets(id, BORRADOR, DISPONIBLE)`.
  - [x] En `finalizar`, después de guardar el Evento, llamar a `finalizarTicketsDeEvento(id, FINALIZADO, ELIMINADO)`.
  - [x] En `cancelar`, no tocar tickets.
  - [x] Mantener la idempotencia actual de `finalizar` y `cancelar`.
  - [x] No modificar `Evento`, `EventoDTOMapper` ni `EventoController`.
- **Definition of Done**:
  - [ ] Publicar un Evento `BORRADOR` deja sus tickets `BORRADOR` en `DISPONIBLE`.
  - [ ] Finalizar un Evento deja todos los tickets no `ELIMINADO` en `FINALIZADO`.
  - [ ] Cancelar un Evento no cambia estados de tickets.
  - [x] No hay dependencia circular.
- **Cubre**: plan §9 y spec §3.

---

## Fase 6 — Lógica de Ticket

### T14 — `TicketService`: alta individual y por lote

- **Objetivo**: crear tickets aplicando estado del Evento y aforo.
- **Depende de**: T05, T06, T07, T10, T11, T12.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/service/TicketService.java`.
- **Pasos**:
  - [x] Anotar la clase con `@Service`.
  - [x] Inyectar `TicketRepository`, `EventoRepository` y `TicketDTOMapper`.
  - [x] Implementar `crear(TicketDTORequest request)` con `@Transactional`.
  - [x] Implementar `crearLote(int cantidad, TicketDTORequest request)` con `@Transactional`.
  - [x] En ambos métodos, obtener `LocalDateTime.now()` una sola vez.
  - [x] Normalizar la clase con `TicketType`.
  - [x] Buscar el Evento con `findByIdForUpdate`; si no existe, lanzar `EventoNotFoundException`.
  - [x] Rechazar Evento `FINALIZADO` con `TicketBusinessException`.
  - [x] Rechazar Evento `CANCELADO` con `TicketBusinessException`.
  - [x] Asignar `BORRADOR` si el Evento está `BORRADOR`; `DISPONIBLE` si está `PUBLICADO`.
  - [x] Calcular ocupados con `countByEventId`.
  - [x] En `crear`, rechazar si `ocupados >= aforo`.
  - [x] En `crearLote`, rechazar si `cantidad <= 0`.
  - [x] En `crearLote`, rechazar si `cantidad > aforo - ocupados` con el mensaje de cupos disponibles.
  - [x] En `crearLote`, crear todos los tickets con los mismos datos y `saveAll`.
  - [x] Devolver `TicketDTOResponse` o `List<TicketDTOResponse>` según corresponda.
- **Definition of Done**:
  - [ ] No se crea ningún ticket si el Evento está finalizado o cancelado.
  - [ ] No se supera el aforo en ningún alta.
  - [ ] El lote es atómico.
  - [x] `countByEventId` cuenta también finalizados y eliminados.
- **Cubre**: spec §3 Creación y Aforo; plan §8.

### T15 — `TicketService`: consultas, compra, uso y baja

- **Objetivo**: completar las operaciones de lectura y cambio de estado.
- **Depende de**: T14.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/service/TicketService.java`.
- **Pasos**:
  - [x] Implementar `listarTodos()` usando `listarNoEliminados`.
  - [x] Implementar `buscarPorId(Long id)`: si no existe o está `ELIMINADO`, lanzar `TicketNotFoundException`.
  - [x] Implementar `buscarPorPoseedor(String nombre)`: trim; si queda vacío, lanzar `TicketBusinessException`; usar `buscarPorPoseedor`.
  - [x] Implementar `listarComprablesPorEvento(Long eventoId)`: si el Evento no existe, lanzar `EventoNotFoundException`; si existe, usar `ticketRepository.listarComprablesPorEvento(...)`.
  - [x] Implementar `listarEliminados()` con `findByStatusOrderByIdAsc(ELIMINADO)`.
  - [x] Implementar `listarPorClase(String clase)`: normalizar y usar `listarPorClase`.
  - [x] Implementar `comprar(Long id, CompraTicketDTORequest request)` con `@Transactional`.
  - [x] En `comprar`: buscar con `findByIdForUpdate`; rechazar eliminado, con poseedor, no disponible o Evento no publicado.
  - [x] En `comprar`: asignar poseedor, pasar a `NO_DISPONIBLE`, guardar y devolver `MensajeTicketResponse("Ticket comprado", dto)`.
  - [x] Implementar `usar(Long id)` con `@Transactional`.
  - [x] En `usar`: si ya estaba usado, devolver `200` con `"El ticket ya estaba usado"` sin cambiar nada.
  - [x] En `usar`: rechazar eliminado, no comprado o Evento no publicado.
  - [x] En `usar`: setear `used=true`, guardar y devolver `MensajeTicketResponse("Ticket usado", dto)`.
  - [x] Implementar `darDeBaja(Long id)` con `@Transactional`.
  - [x] En `darDeBaja`: si ya está `ELIMINADO`, devolver `200` con `"El ticket ya estaba eliminado"` sin cambiar nada.
  - [x] En `darDeBaja`: en cualquier otro estado, pasar a `ELIMINADO`, guardar y devolver `MensajeTicketResponse("Ticket eliminado", dto)`.
- **Definition of Done**:
  - [x] Los listados normales excluyen `ELIMINADO`.
  - [x] La búsqueda por poseedor es parcial y no distingue mayúsculas.
  - [x] La compra solo aplica a `DISPONIBLE` sin poseedor de Evento `PUBLICADO`.
  - [x] El uso solo aplica a `NO_DISPONIBLE` con poseedor de Evento `PUBLICADO`.
  - [x] La baja es lógica y no borra filas.
- **Cubre**: spec §3 Compra, Uso, Baja lógica y Consulta; plan §8.

---

## Fase 7 — HTTP

### T16 — Crear `TicketController`

- **Objetivo**: exponer los endpoints sin lógica de negocio.
- **Depende de**: T06, T07, T08, T09, T14, T15.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/TicketController.java`.
- **Pasos**:
  - [x] Anotar con `@RestController`, `@RequestMapping("/tickets")` y `@Validated`.
  - [x] Inyectar `TicketService`.
  - [x] Implementar `POST /tickets` con `@Valid @RequestBody TicketDTORequest` y `201 Created`.
  - [x] Implementar `POST /tickets/lote/{cantidad}` con `@PathVariable @Positive int cantidad`, `@Valid @RequestBody` y `201 Created`.
  - [x] Implementar `GET /tickets`.
  - [x] Implementar `GET /tickets/{id}` con `@GetMapping("/{id:\\d+}")`.
  - [x] Implementar `GET /tickets/poseedor` con `@RequestParam String nombre`.
  - [x] Implementar `GET /tickets/evento/{eventoId}`.
  - [x] Implementar `GET /tickets/eliminados`.
  - [x] Implementar `GET /tickets/clase/{clase}`.
  - [x] Implementar `DELETE /tickets/{id}` con `@DeleteMapping("/{id:\\d+}")`.
  - [x] Implementar `POST /tickets/usar/{id}`.
  - [x] Implementar `POST /tickets/comprar/{id}` con `@Valid @RequestBody CompraTicketDTORequest`.
  - [x] No agregar reglas de negocio ni acceso a repositorios en el controller.
- **Definition of Done**:
  - [ ] Los 11 endpoints responden con los códigos del contrato.
  - [x] Las rutas literales no chocan con `/{id}`.
- **Cubre**: plan §10.

### T17 — Crear `TicketExceptionHandler`

- **Objetivo**: traducir excepciones de Ticket a respuestas HTTP.
- **Depende de**: T11.
- **Archivo**: `src/main/java/JMR/SDD/TicketMaster/ticket/controller/TicketExceptionHandler.java`.
- **Pasos**:
  - [x] Anotar con `@RestControllerAdvice`.
  - [x] Manejar `TicketNotFoundException` con `404` y `{ "mensaje": "..." }`.
  - [x] Manejar `TicketBusinessException` con `400` y `{ "mensaje": "..." }`.
  - [x] Manejar `ConstraintViolationException` con `400`.
  - [x] No duplicar el manejo de `MethodArgumentNotValidException`: ya lo hace `EventoExceptionHandler`.
  - [x] Opcional: manejar `HttpMessageNotReadableException` con `400`.
- **Definition of Done**:
  - [x] Ninguna excepción de Ticket se filtra sin mensaje.
  - [x] No hay dos advice compitiendo por la misma excepción.
- **Cubre**: plan §11.

---

## Fase 8 — Verificación

### T18 — Compilar

- **Objetivo**: confirmar que todo el código compila.
- **Depende de**: T01 a T17.
- **Comando**: `mvnw.cmd compile` desde la raíz del proyecto.
- **Pasos**:
  - [x] Ejecutar `mvnw.cmd compile`.
  - [x] Si falla, corregir y volver a ejecutar.
  - [x] No ejecutar tests.
- **Definition of Done**:
  - [x] La compilación termina sin errores.
- **Cubre**: verificación técnica.

### T19 — Revisión final

- **Objetivo**: confirmar que no se tocaron zonas protegidas y que la implementación coincide con el plan.
- **Depende de**: T18.
- **Pasos**:
  - [x] Revisar que `V1__create_table_eventos.sql` no cambió.
  - [x] Revisar que `pom.xml` no cambió.
  - [x] Revisar que `application.properties` no cambió.
  - [x] Revisar que no se leyó ni expuso ninguna variable de entorno.
  - [x] Revisar que no se agregó `@ManyToOne` ni colección de tickets en `Evento`.
  - [x] Revisar que los estados del código coinciden con los checks de la migración.
  - [x] Revisar que `GET /tickets/evento/{eventoId}` solo devuelve comprables.
  - [x] Revisar que `ELIMINADO` no aparece en listados normales.
  - [x] Revisar que la cascada de publicar/finalizar/cancelar funciona según el plan.
  - [x] Dejar constancia de que la verificación funcional con MySQL queda fuera de alcance.
- **Definition of Done**:
  - [x] No se modificaron archivos protegidos.
  - [x] El código y la documentación coinciden.
  - [x] Quedó registrado lo que no se pudo verificar.
- **Cubre**: verificación final y reglas de `AGENTS.md`.

---

## Nota de verificación

- `mvnw.cmd compile` se ejecutó y terminó con `BUILD SUCCESS`.
- La verificación funcional con MySQL queda fuera de alcance de esta fase. Por eso los
  criterios de aceptación que requieren ejecutar la aplicación contra la base quedaron sin
  marcar: cascada de publicar/finalizar/cancelar, rechazos por estado y aforo, atomicidad
  del lote y códigos HTTP de los endpoints.

## Checklist

- [x] T00 — Base del proyecto verificada.
- [x] T01 — `V2__create_table_tickets.sql` creada.
- [x] T02 — `TicketType` creado.
- [x] T03 — `TicketStatus` creado.
- [x] T04 — Entidad `Ticket` creada.
- [x] T05 — `TicketRepository` creado con la query de comprables.
- [x] T06 — `TicketDTORequest` creado.
- [x] T07 — `TicketDTOResponse` creado.
- [x] T08 — `CompraTicketDTORequest` creado.
- [x] T09 — `MensajeTicketResponse` creado.
- [x] T10 — `TicketDTOMapper` creado.
- [x] T11 — Excepciones de Ticket creadas.
- [x] T12 — `EventoRepository.findByIdForUpdate` agregado.
- [x] T13 — Cascada implementada en `EventoService`.
- [x] T14 — Alta individual y por lote implementadas.
- [x] T15 — Consultas, compra, uso y baja implementadas.
- [x] T16 — `TicketController` creado con los 11 endpoints.
- [x] T17 — `TicketExceptionHandler` creado.
- [x] T18 — `mvnw.cmd compile` ejecutado sin errores.
- [x] T19 — Revisión final completada.
- [x] No se modificaron `pom.xml`, `application.properties`, `V1` ni zonas protegidas.
- [x] No se implementaron tests automatizados.
- [x] No se implementó autenticación, edición ni eliminación física.
- [x] Se marcó cada tarea como `[x]` solo después de verificarla.
