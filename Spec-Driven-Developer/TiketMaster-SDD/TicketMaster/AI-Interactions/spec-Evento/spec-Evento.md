# Spec — Evento (TicketMaster)

> Versión 3 · 2026-11-29
> Ubicación: `AI-Interactions/spec-Evento/spec-Evento.md`
> Esta spec define reglas de negocio y criterios de aceptación. La solución técnica se define en `plan-Evento.md`.
> Cambio principal: el Evento suma el estado **Cancelado**, asignado manualmente con su propia operación. **Finalizado** y **Cancelado** son terminales, no se calculan por fecha y no existe el estado Eliminado.

## 1. Propósito y alcance

Un **Evento** es el contexto que permite registrar **Tickets** para una ocasión determinada.
Los Tickets se especifican en `AI-Interactions/spec-Tickets/spec-Tickets.md`; aquí solo se define el Evento y las reglas que el registro de tickets deberá respetar.

Incluido:
- Crear un Evento.
- Publicar un Evento (Borrador → Publicado).
- Finalizar un Evento (Borrador o Publicado → Finalizado).
- Cancelar un Evento (Borrador o Publicado → Cancelado).
- Consultar Eventos: listado, búsqueda y filtros.

Fuera de alcance:
- Editar los datos de un Evento.
- Cancelación automática o por fecha: Cancelar siempre es manual.
- Dar de baja lógica o eliminar un Evento.
- Eliminar físicamente un Evento.
- Definir los datos o el flujo de la entidad Ticket.
- Autenticación, roles o control de acceso.

## 2. Datos del Evento

- **Título**: obligatorio; texto que identifica al evento.
- **Descripción**: obligatoria.
- **Inicio**: obligatorio; fecha y hora.
- **Fin**: obligatorio; fecha y hora.
- **Ubicación**: obligatoria; texto libre con el lugar del evento.
- **Aforo**: obligatorio; cantidad máxima de tickets registrables. Debe ser al menos 1.
- **Registrador**: obligatorio; texto simple que indica quién registró el evento. Sin login ni validación de identidad.
- **Identificador**: se asigna al crear el evento y permite buscarlo.
- **Estado**: Borrador | Publicado | Finalizado | Cancelado. Se asigna explícitamente.

Reglas sobre el estado y las fechas:
- Las fechas **no** cambian el estado por sí solas.
- Un Evento Publicado sigue siendo Publicado aunque su Fin ya haya pasado, hasta que se finalice o se cancele manualmente.
- No existen estados calculados por fecha; los estados terminales son Finalizado y Cancelado, ambos asignados manualmente.
- Finalizado y Cancelado no se reemplazan entre sí: no se finaliza un Evento Cancelado ni se cancela un Evento Finalizado.
- No existe el estado Eliminado.

## 3. Reglas de negocio

### Creación
- Al crear, el Evento nace en estado Borrador.
- Todos los datos obligatorios deben estar completos.
- El fin debe ser posterior al inicio.
- El inicio no puede estar en el pasado al dar de alta.
- El aforo debe ser al menos 1.
- No se define quién puede crear eventos; no hay control de acceso en esta spec.

### Publicación
- La operación de Publicar solo se aplica a un Evento en estado Borrador.
- Publicar cambia el estado a Publicado; no modifica ningún otro dato del Evento.
- No se puede Publicar si el Inicio ya pasó: la operación se rechaza y el Evento sigue en Borrador.
- No hay restricción de actor para Publicar (sin login ni roles).

### Finalización
- La operación de Finalizar se aplica a un Evento en estado Borrador o Publicado.
- Finalizar cambia el estado a Finalizado; no modifica ningún otro dato del Evento.
- Si el Evento ya está Finalizado, no cambia nada y se informa.
- No se puede Finalizar un Evento Cancelado: la operación se rechaza y el Evento sigue en Cancelado.
- No hay restricción de fecha para Finalizar.
- No hay restricción de actor para Finalizar (sin login ni roles).
- Los tickets ya registrados se rigen por `spec-Tickets.md`: al finalizar el Evento, los tickets que no estén Eliminados pasan a Finalizado.

### Cancelación
- La operación de Cancelar se aplica a un Evento en estado Borrador o Publicado.
- Cancelar cambia el estado a Cancelado; no modifica ningún otro dato del Evento.
- Si el Evento ya está Cancelado, no cambia nada y se informa.
- No se puede Cancelar un Evento Finalizado: la operación se rechaza y el Evento sigue en Finalizado.
- No hay restricción de fecha para Cancelar.
- Cancelar es siempre manual: no se dispara por fechas ni por ningún otro dato.
- No hay restricción de actor para Cancelar (sin login ni roles). La operación está pensada para el organizador, pero al no existir autenticación no se puede verificar quién la invoca.
- Los tickets ya registrados se rigen por `spec-Tickets.md`: al cancelar el Evento, los tickets conservan su estado; no se pueden comprar ni usar y no se admiten tickets nuevos.

### Estados y tickets
- Solo los estados Borrador y Publicado admiten tickets nuevos.
- Finalizado no admite tickets nuevos.
- Cancelado no admite tickets nuevos.
- Los cuatro estados siguen siendo visibles en las consultas normales.
- No existe baja lógica del Evento ni estado Eliminado.
- Los tickets ya registrados en un Evento finalizado se conservan como histórico; su estado se define en `spec-Tickets.md`.
- Los tickets ya registrados en un Evento cancelado se conservan; su estado no cambia y se define en `spec-Tickets.md`.
- No se pueden registrar tickets que superen el aforo del Evento.

### Consulta
- El listado normal incluye todos los Eventos, sin excluir ningún estado.
- Se puede buscar un Evento por identificador o por título.
- Se pueden aplicar filtros por estado (Borrador, Publicado, Finalizado, Cancelado) y por rango de fechas.
- No existe una consulta separada de Eventos Eliminados.
- El estado mostrado es siempre el estado declarado del Evento.
- Si no hay coincidencias, se informa "sin resultados" o "no encontrado", sin otro efecto.

### Tickets (solo lo que el Evento impone)
- No se pueden registrar tickets que superen el aforo del Evento.
- No se pueden registrar tickets en Eventos cuyo estado no sea Borrador o Publicado.
- Un Evento Finalizado rechaza cualquier ticket nuevo.
- Un Evento Cancelado rechaza cualquier ticket nuevo.
- Un Evento Cancelado no permite comprar ni usar los tickets ya registrados.

## 4. Casos límite y errores

- Falta un dato obligatorio → no se crea el Evento y se informa qué dato falta.
- Fin igual o anterior al inicio → no se crea el Evento.
- Inicio en el pasado → no se crea el Evento.
- Aforo menor a 1 → no se crea el Evento.
- Intento de Publicar un Evento que no está en Borrador → se rechaza y se informa.
- Intento de Publicar con Inicio ya pasado → se rechaza, el Evento sigue en Borrador y se informa.
- Intento de Finalizar un Evento ya Finalizado → no cambia nada y se informa.
- Intento de Finalizar un Evento Cancelado → se rechaza, sigue en Cancelado y se informa.
- Intento de Finalizar un Evento inexistente → se informa "no encontrado".
- Intento de Cancelar un Evento ya Cancelado → no cambia nada y se informa.
- Intento de Cancelar un Evento Finalizado → se rechaza, sigue en Finalizado y se informa.
- Intento de Cancelar un Evento inexistente → se informa "no encontrado".
- Evento inexistente → se informa "no encontrado".
- Filtro sin coincidencias → se informa "sin resultados".
- Sin cupo disponible → no se registra el ticket y se informa.
- Registrar ticket en Evento Finalizado → se rechaza y se informa.
- Registrar ticket en Evento Cancelado → se rechaza y se informa.
- Registrar ticket en Evento Borrador o Publicado → se permite, según las reglas de `spec-Tickets.md`.

## 5. Criterios de aceptación

### Crear Evento
- [ ] Dado que completo todos los datos obligatorios, cuando creo el Evento, entonces se crea en Borrador, recibe un identificador y puedo consultarlo.
- [ ] Dado que omito la descripción, cuando intento crear el Evento, entonces no se crea y se me informa el dato faltante.
- [ ] Dado que el fin es anterior al inicio, cuando intento crear el Evento, entonces no se crea y se informa el problema de fechas.
- [ ] Dado que el aforo es 0, cuando intento crear el Evento, entonces no se crea y se informa que el aforo debe ser al menos 1.
- [ ] Dado que el registrador se indica como texto simple, cuando creo el Evento, entonces se conserva ese texto sin pedir login.

### Publicar Evento
- [ ] Dado que el Evento está en Borrador con inicio futuro, cuando lo publico, entonces pasa a Publicado y puedo consultarlo.
- [ ] Dado que el Evento está en Borrador pero su inicio ya pasó, cuando intento publicarlo, entonces se rechaza, sigue en Borrador y se informa.
- [ ] Dado que el Evento está Publicado, Finalizado o Cancelado, cuando intento publicarlo, entonces se rechaza porque la operación solo aplica a Borrador.
- [ ] Dado que publico el Evento, cuando consulto sus datos, entonces ningún dato salvo el estado fue modificado.

### Finalizar Evento
- [ ] Dado que el Evento está en Borrador, cuando lo finalizo, entonces pasa a Finalizado y puedo consultarlo.
- [ ] Dado que el Evento está en Publicado, cuando lo finalizo, entonces pasa a Finalizado y puedo consultarlo.
- [ ] Dado que el Evento ya está Finalizado, cuando intento finalizarlo otra vez, entonces no cambia nada y se informa.
- [ ] Dado que el Evento está Cancelado, cuando intento finalizarlo, entonces se rechaza, sigue en Cancelado y se informa.
- [ ] Dado que finalizo el Evento, cuando consulto sus datos, entonces ningún dato del Evento salvo el estado fue modificado.
- [ ] Dado que el Evento tiene tickets registrados, cuando lo finalizo, entonces los tickets se conservan como histórico y pasan a Finalizado según `spec-Tickets.md`.

### Cancelar Evento
- [ ] Dado que el Evento está en Borrador, cuando lo cancelo, entonces pasa a Cancelado y puedo consultarlo.
- [ ] Dado que el Evento está en Publicado, cuando lo cancelo, entonces pasa a Cancelado y puedo consultarlo.
- [ ] Dado que el Evento ya está Cancelado, cuando intento cancelarlo otra vez, entonces no cambia nada y se informa.
- [ ] Dado que el Evento está Finalizado, cuando intento cancelarlo, entonces se rechaza, sigue en Finalizado y se informa.
- [ ] Dado que cancelo el Evento, cuando consulto sus datos, entonces ningún dato del Evento salvo el estado fue modificado.
- [ ] Dado que el Evento tiene tickets registrados, cuando lo cancelo, entonces los tickets conservan su estado y no se dan de baja según `spec-Tickets.md`.

### Consultar Eventos y estados
- [ ] Dado que existen Eventos en Borrador, Publicado, Finalizado y Cancelado, cuando listo Eventos, entonces aparecen todos.
- [ ] Dado un Evento Publicado, cuando lo consulto antes, durante o después de sus fechas, entonces se muestra como Publicado hasta que se finalice o se cancele.
- [ ] Dado un Evento Finalizado, cuando lo consulto, entonces se muestra como Finalizado.
- [ ] Dado un Evento Cancelado, cuando lo consulto, entonces se muestra como Cancelado.
- [ ] Dado que aplico filtros por estado y rango de fechas, cuando consulto, entonces obtengo solo los Eventos que cumplen ambos filtros.
- [ ] Dado que busco un Evento inexistente, cuando consulto, entonces recibo "no encontrado" y no se modifica nada.
- [ ] Dado un filtro sin coincidencias, cuando consulto, entonces recibo "sin resultados" y no se modifica nada.

### Tickets (invariantes del Evento)
- [ ] Dado que el aforo ya está completo, cuando intento registrar un ticket, entonces se rechaza por falta de cupo y se informa.
- [ ] Dado que el Evento está en Borrador o Publicado, cuando intento registrar un ticket, entonces se permite según las reglas de `spec-Tickets.md`.
- [ ] Dado que el Evento está en Finalizado, cuando intento registrar un ticket, entonces se rechaza y se informa.
- [ ] Dado que el Evento está en Cancelado, cuando intento registrar un ticket, entonces se rechaza y se informa.
- [ ] Dado un ticket de un Evento Cancelado, cuando intento comprarlo o usarlo, entonces se rechaza y se informa.

## 6. Checklist de cierre para quien implemente

- [x] Leí esta spec completa antes de modificarla.
- [x] Usé viñetas normales en secciones descriptivas y checkboxes solo en 5 y 6.
- [x] Respeté que hay cuatro estados: Borrador, Publicado, Finalizado y Cancelado.
- [x] Respeté que Finalizado y Cancelado se asignan manualmente y no se calculan por fecha.
- [ ] Marqué cada criterio de aceptación solo después de verificarlo. Motivo: la verificación funcional requiere MySQL y pruebas de integración, que están fuera de alcance; se verificó por compilación e inspección de código.
- [x] No implementé la entidad Ticket ni su flujo.
- [x] No agregué autenticación, roles ni control de acceso.
- [x] Señalé cualquier decisión tomada que no estuviera en esta spec.
