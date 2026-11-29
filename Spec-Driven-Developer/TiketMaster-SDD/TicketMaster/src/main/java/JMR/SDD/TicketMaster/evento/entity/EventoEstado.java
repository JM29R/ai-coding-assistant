package JMR.SDD.TicketMaster.evento.entity;

/**
 * Estados declarados de un evento.
 *
 * <p>{@code FINALIZADO} y {@code CANCELADO} se asignan manualmente con sus operaciones
 * correspondientes; no se calculan comparando fechas. Ambos son terminales.</p>
 */
public enum EventoEstado {
    BORRADOR,
    PUBLICADO,
    FINALIZADO,
    CANCELADO
}
