package JMR.SDD.TicketMaster.ticket.exception;

public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(String mensaje) {
        super(mensaje);
    }
}
