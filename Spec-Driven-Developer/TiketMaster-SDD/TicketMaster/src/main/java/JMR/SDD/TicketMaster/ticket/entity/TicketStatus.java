package JMR.SDD.TicketMaster.ticket.entity;

/**
 * Estados de un ticket.
 *
 * <p>No existe {@code CANCELADO}: al cancelar el Evento los tickets conservan su
 * estado y solo se bloquean la compra y el uso.</p>
 */
public enum TicketStatus {
    BORRADOR("Borrador"),
    DISPONIBLE("Disponible"),
    NO_DISPONIBLE("No disponible"),
    FINALIZADO("Finalizado"),
    ELIMINADO("Eliminado");

    private final String displayName;

    TicketStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
