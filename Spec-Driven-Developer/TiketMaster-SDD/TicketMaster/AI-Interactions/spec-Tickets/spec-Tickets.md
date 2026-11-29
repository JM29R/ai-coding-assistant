# Spec — Ticket (TicketMaster)

> Borrador para validación · 2026-11-29
> Ubicación: `AI-Interactions/spec-Tickets/spec-Tickets.md`
> Esta spec define reglas de negocio y criterios de aceptación. La solución técnica se definirá en `plan-Tickets.md`.
> Cambio principal: el Evento usa los estados Borrador, Publicado, Finalizado y Cancelado. El Ticket suma Finalizado y mantiene Eliminado. No hay estado Cancelado en el Ticket.

## 1. Propósito y alcance

Un **Ticket** es una entrada registrada para un Evento. Un Evento puede tener muchos Tickets y cada Ticket pertenece a un solo Evento: se indica su identificador al registrarlo y ese vínculo no se cambia después.

Incluido:
- Registrar un ticket.
- Registrar varios tickets iguales a la vez indicando una cantidad.
- Comprar un ticket (asignarle un poseedor).
- Usar un ticket.
- Dar de baja lógica un ticket por su identificador.
- Consultar tickets: por Evento, por identificador de ticket, por poseedor, por clase y todos.

Fuera de alcance:
- Autenticación, roles y control de acceso.
- Edición de los datos de un ticket.
- Eliminación física de tickets.
- Cancelación de tickets o reembolsos. El Evento se finaliza o se cancela manualmente; el Ticket no tiene estado Cancelado.
- Fecha de uso: se reemplaza por el indicador Usado.
- Definición de tablas, tipos de datos u operaciones técnicas.

> Contexto de negocio: si en el futuro existieran roles, el Organizador sería quien crea el Evento y sus tickets, y el Cliente quien compra. Hoy no hay login ni roles: cualquier persona puede realizar estas operaciones.

> Esta spec asume que el Evento declara los estados Borrador, Publicado, Finalizado y Cancelado. Finalizado y Cancelado se asignan manualmente; no hay estados calculados ni Eliminado en el Evento. El Ticket usa los estados Borrador, Disponible, No disponible, Finalizado y Eliminado.

## 2. Datos del Ticket

- **Identificador**: se asigna automáticamente al registrar el ticket y permite buscarlo.
- **Evento**: identificador del evento al que pertenece; obligatorio; debe existir; el vínculo queda fijo.
- **Clase de entrada**: obligatoria. Valores permitidos: Popular, VIP, M&T.
- **Precio**: obligatorio; número decimal mayor que 0. Lo fija quien registra el ticket.
- **Poseedor**: texto simple que simula el nombre del usuario dueño del ticket. No es obligatorio al registrar: se asigna al comprar y, una vez asignado, no se puede cambiar.
- **Estado**: Borrador | Disponible | No disponible | Finalizado | Eliminado. Se asigna o cambia según las reglas; no hay estado Cancelado.
- **Usado**: indicador que nace en "no" y pasa a "sí" cuando se usa el ticket.
- **Fecha de alta**: se registra automáticamente al crear el ticket.

> Finalizado es un estado del Ticket que se asigna cuando se finaliza su Evento. No es un estado calculado por fecha. La cancelación del Evento no cambia el estado de sus tickets: solo impide comprarlos o usarlos.

## 3. Reglas de negocio

### Creación

- Solo se pueden registrar tickets en Eventos cuyo estado sea Borrador o Publicado.
- No se pueden registrar tickets en Eventos Finalizados.
- No se pueden registrar tickets en Eventos Cancelados.
- Si el Evento está en Borrador, los tickets nacen en **Borrador**.
- Si el Evento está en Publicado, los tickets nacen en **Disponible**.
- Clase y precio son obligatorios; el precio debe ser mayor que 0.
- La clase debe ser uno de los valores permitidos.
- El poseedor no se indica al registrar; se asigna al comprar.
- Se puede registrar un ticket suelto o varios tickets iguales indicando una cantidad. En el segundo caso, todos comparten Evento, clase y precio, y se crean con el estado que corresponda según el estado del Evento.

### Aforo

- No se pueden registrar tickets que superen el aforo declarado al crear el Evento.
- Para contar el cupo se cuentan **todos** los tickets del Evento: Borrador, Disponible, No disponible, Finalizado y Eliminado, sin excluir ninguno.
- Si la cantidad pedida supera el cupo restante, **no se crea ningún ticket** del lote y se informa cuántos cupos quedan libres hasta el aforo.
- No hace falta detallar otro motivo que no sea la falta de cupo.

### Publicación del Evento

- Al publicar un Evento, sus tickets en estado Borrador pasan a **Disponible** de forma automática.
- Ese cambio no modifica ningún otro dato del ticket.
- No pueden existir tickets **Disponible** en un Evento Borrador.

### Finalización del Evento

- Al finalizar un Evento, sus tickets que no estén Eliminados pasan a **Finalizado** de forma automática.
- Los tickets que ya estén Eliminados se conservan como Eliminados.
- Ese cambio no modifica ningún otro dato del ticket.
- Un ticket Finalizado conserva el registro, sigue apareciendo en las consultas normales, no se puede comprar ni usar y sigue contando para el aforo.
- No se pueden registrar tickets nuevos en un Evento Finalizado.

### Cancelación del Evento

- Al cancelar un Evento, sus tickets conservan el estado que tenían: no hay cascada ni baja automática.
- Un Evento Cancelado no admite tickets nuevos.
- Los tickets de un Evento Cancelado no se pueden comprar ni usar, porque ambas operaciones exigen un Evento Publicado.
- La cancelación del Evento no habilita reembolsos ni cambios de precio: eso queda fuera de alcance.

### Compra

- Solo se puede comprar un ticket que esté **Disponible**, no tenga poseedor y pertenezca a un Evento **Publicado**.
- Al comprar se asigna el nombre del poseedor y el estado pasa a **No disponible**.
- El poseedor queda fijo: no se puede cambiar ni se puede volver a comprar ese ticket.
- No se puede comprar un ticket Borrador, No disponible, Finalizado ni Eliminado, ni uno ligado a un Evento que no esté Publicado.
- No hay login, roles ni validación de identidad del poseedor.

### Uso

- Solo se puede usar un ticket **No disponible** (ya comprado) cuyo Evento esté **Publicado**.
- Al usarlo, el indicador **Usado** pasa a "sí".
- Si el ticket ya estaba marcado como usado, no cambia nada y se informa.
- No se puede usar un ticket Borrador, Disponible sin poseedor, Finalizado ni Eliminado, ni uno de un Evento que no esté Publicado.

### Baja lógica

- Un ticket se puede dar de baja por su identificador, en cualquier estado, salvo que ya esté Eliminado.
- Un ticket Eliminado conserva el registro, deja de aparecer en las consultas normales y sigue contando para el aforo.
- Dar de baja un ticket ya Eliminado no cambia nada y se informa.
- Existe una consulta explícita para ver los tickets Eliminados.
- La finalización de un Evento no da de baja los tickets: los pasa a Finalizado.
- La cancelación de un Evento tampoco da de baja los tickets: conservan su estado.

### Consulta

- Se pueden listar tickets por Evento, por identificador de ticket, por poseedor, por clase y todos juntos.
- La búsqueda por poseedor es parcial y no distingue mayúsculas.
- El filtro por clase usa un valor exacto entre Popular, VIP y M&T.
- El listado normal incluye tickets Borrador, Disponible, No disponible y Finalizado; no incluye Eliminados.
- La consulta explícita de eliminados sí incluye los tickets Eliminados.
- Si no hay coincidencias, se informa "sin resultados" o "no encontrado", sin otro efecto.

## 4. Casos límite y errores

- Falta la clase o el precio → no se crea el ticket y se informa el dato faltante.
- Precio igual a 0 o negativo → no se crea el ticket y se informa que debe ser mayor que 0.
- Clase fuera de Popular, VIP o M&T → no se crea el ticket y se informa.
- Evento inexistente → se informa "no encontrado" y no se crea el ticket.
- Evento Finalizado → se rechaza el registro y se informa.
- Evento Cancelado → se rechaza el registro y se informa.
- Cantidad mayor al cupo → no se crea ningún ticket y se informa cuántos cupos quedan.
- Comprar un ticket Borrador, No disponible, Finalizado o Eliminado → se rechaza y se informa.
- Comprar un ticket de un Evento que no está Publicado (incluido Cancelado) → se rechaza y se informa.
- Comprar dos veces el mismo ticket → se rechaza; el poseedor no se cambia.
- Usar un ticket sin poseedor, Borrador, Disponible, Finalizado o Eliminado → se rechaza y se informa.
- Usar un ticket de un Evento que no está Publicado (incluido Cancelado) → se rechaza y se informa.
- Usar dos veces el mismo ticket → no cambia nada y se informa.
- Dar de baja un ticket ya Eliminado → no cambia nada y se informa.
- Filtro o búsqueda sin coincidencias → se informa "sin resultados".

## 5. Criterios de aceptación

### Registrar tickets

- [ ] Dado un Evento en Borrador, cuando registro un ticket con clase y precio válidos, entonces se crea en Borrador, recibe un identificador y se registra su fecha de alta.
- [ ] Dado un Evento Publicado, cuando registro un ticket, entonces se crea en Disponible.
- [ ] Dado un Evento Finalizado, cuando intento registrar un ticket, entonces se rechaza y se informa.
- [ ] Dado un Evento Cancelado, cuando intento registrar un ticket, entonces se rechaza y se informa.
- [ ] Dado que omito la clase o el precio, cuando intento registrar, entonces no se crea y se informa el dato faltante.
- [ ] Dado un precio de 0 o negativo, cuando intento registrar, entonces no se crea y se informa que debe ser mayor que 0.
- [ ] Dado una clase distinta de Popular, VIP o M&T, cuando intento registrar, entonces no se crea y se informa.
- [ ] Dado un Evento inexistente, cuando intento registrar, entonces se rechaza y se informa.
- [ ] Dado que indico una cantidad y hay cupo suficiente, cuando registro varios tickets iguales, entonces se crean todos con el estado que corresponda al Evento.
- [ ] Dado que la cantidad supera el cupo, cuando intento registrar el lote, entonces no se crea ninguno y se informa cuántos cupos quedan.
- [ ] Dado que hay tickets No disponibles, Finalizados y Eliminados, cuando registro otro, entonces se cuentan para el aforo.

### Publicación del Evento

- [ ] Dado un Evento en Borrador con tickets Borrador, cuando se publica, entonces los tickets pasan a Disponible y ningún otro dato cambia.
- [ ] Dado un ticket No disponible, Finalizado o Eliminado, cuando se publica el Evento, entonces su estado no cambia.

### Finalización del Evento

- [ ] Dado un Evento en Borrador con tickets Borrador, cuando se finaliza, entonces el Evento pasa a Finalizado y sus tickets pasan a Finalizado.
- [ ] Dado un Evento Publicado con tickets Disponible o No disponible, cuando se finaliza, entonces el Evento pasa a Finalizado y sus tickets pasan a Finalizado.
- [ ] Dado un ticket Eliminado, cuando se finaliza su Evento, entonces sigue en Eliminado.
- [ ] Dado que se finaliza un Evento, cuando consulto sus tickets, entonces ningún otro dato cambia y todos los no Eliminados están en Finalizado.
- [ ] Dado un ticket Finalizado, cuando intento comprarlo o usarlo, entonces se rechaza y se informa.
- [ ] Dado un ticket Finalizado, cuando consulto el listado normal, entonces aparece y sigue contando para el aforo.

### Cancelación del Evento

- [ ] Dado un Evento con tickets, cuando se cancela, entonces el Evento pasa a Cancelado y sus tickets conservan el estado que tenían.
- [ ] Dado un Evento Cancelado, cuando intento registrar un ticket, entonces se rechaza y se informa.
- [ ] Dado un ticket de un Evento Cancelado, cuando intento comprarlo o usarlo, entonces se rechaza y se informa.
- [ ] Dado un Evento Cancelado, cuando consulto sus tickets, entonces siguen visibles y cuentan para el aforo.

### Compra

- [ ] Dado un ticket Disponible sin poseedor de un Evento Publicado, cuando se compra, entonces se asigna el poseedor, el estado pasa a No disponible y no se pide login.
- [ ] Dado un ticket con poseedor, cuando intento comprarlo otra vez, entonces se rechaza y el poseedor sigue siendo el mismo.
- [ ] Dado un ticket Borrador, Finalizado o Eliminado, cuando intento comprarlo, entonces se rechaza y se informa.
- [ ] Dado un ticket de un Evento que no está Publicado, cuando intento comprarlo, entonces se rechaza y se informa.

### Uso

- [ ] Dado un ticket No disponible de un Evento Publicado, cuando se usa, entonces el indicador Usado pasa a "sí".
- [ ] Dado un ticket ya usado, cuando intento usarlo otra vez, entonces no cambia nada y se informa.
- [ ] Dado un ticket sin poseedor, Borrador, Disponible, Finalizado o Eliminado, cuando intento usarlo, entonces se rechaza y se informa.
- [ ] Dado un ticket de un Evento que no está Publicado, cuando intento usarlo, entonces se rechaza y se informa.

### Baja lógica y consulta

- [ ] Dado un ticket, cuando lo doy de baja por su identificador, entonces pasa a Eliminado, sigue existiendo y sale del listado normal.
- [ ] Dado un Evento finalizado, cuando consulto sus tickets, entonces todos los no Eliminados están en Finalizado, siguen visibles y cuentan para el aforo.
- [ ] Dado un ticket ya Eliminado, cuando lo doy de baja otra vez, entonces no cambia nada y se informa.
- [ ] Dado tickets en varios estados, cuando listo, entonces los Eliminados no aparecen salvo en la consulta explícita, y los Finalizados sí aparecen.
- [ ] Dado que busco por poseedor con mayúsculas o parte del nombre, cuando consulto, entonces encuentro los tickets que coinciden.
- [ ] Dado que filtro por clase, cuando consulto, entonces obtengo solo los tickets de la clase indicada entre Popular, VIP y M&T.
- [ ] Dado que busco por identificador de Evento, cuando consulto, entonces obtengo solo sus tickets.
- [ ] Dado que no hay coincidencias, cuando consulto, entonces recibo "sin resultados" y no se modifica nada.

## 6. Decisiones registradas

- El poseedor es un texto simple que simula al usuario dueño; no hay login ni roles.
- El indicador Usado reemplaza la fecha de uso que se había planteado al principio.
- El Evento usa Borrador, Publicado, Finalizado y Cancelado; Finalizado y Cancelado son manuales y no se calculan por fecha. No hay Eliminado en el Evento.
- El Ticket usa Borrador, Disponible, No disponible, Finalizado y Eliminado; no hay Cancelado.
- El precio se controla solo con "mayor que 0": no se relaciona con la clase ni se edita después.
- La clase y el precio los fija quien registra; solo el poseedor, el indicador Usado y el estado cambian con operaciones posteriores.
- El uso se restringe a tickets comprados de Eventos Publicados.
- El mensaje de falta de cupo informa cuántos cupos quedan, sin más detalle.
- Registrar tickets con el Evento en Borrador es responsabilidad del Organizador en el flujo previsto con roles; hoy se permite sin control de actor.
- Al finalizar un Evento, sus tickets no Eliminados pasan a Finalizado; no se da de baja el ticket.
- Existe cancelación manual de Eventos; no existe cancelación de Tickets ni reembolsos.

## Checklist

- [ ] Leí esta spec completa antes de pasar al plan.
- [ ] Confirmé que los tickets quedan ligados al identificador de un solo Evento y que el vínculo no cambia.
- [ ] Confirmé que el Evento usa Borrador, Publicado, Finalizado y Cancelado, y que el Ticket usa Borrador, Disponible, No disponible, Finalizado y Eliminado, sin Cancelado.
- [ ] Confirmé que un Evento Cancelado no admite tickets nuevos y que sus tickets no se compran ni usan.
- [ ] Confirmé que el poseedor se asigna al comprar y no se puede cambiar.
- [ ] Confirmé que el precio es mayor que 0 y la clase es Popular, VIP o M&T.
- [ ] Confirmé que el aforo cuenta todos los tickets, incluso Finalizados y Eliminados, y que el lote se rechaza por completo si no hay cupo.
- [ ] Confirmé que la baja es lógica por identificador y que la finalización del Evento pasa los tickets a Finalizado, no a Eliminado.
- [ ] Verifiqué que no se pide login ni roles y que no se edita ni elimina físicamente un ticket.
- [ ] No escribí código ni términos técnicos en este archivo.
- [ ] Señalé las decisiones tomadas que no estaban en la spec de Evento.
