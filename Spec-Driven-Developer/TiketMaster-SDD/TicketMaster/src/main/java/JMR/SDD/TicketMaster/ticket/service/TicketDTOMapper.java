package JMR.SDD.TicketMaster.ticket.service;

import java.time.LocalDateTime;

import JMR.SDD.TicketMaster.evento.entity.Evento;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTORequest;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTOResponse;
import JMR.SDD.TicketMaster.ticket.entity.Ticket;
import JMR.SDD.TicketMaster.ticket.entity.TicketStatus;
import JMR.SDD.TicketMaster.ticket.entity.TicketType;
import org.springframework.stereotype.Component;

@Component
public class TicketDTOMapper {

    public Ticket toDomain(TicketDTORequest request, Evento evento,
                           TicketType type, TicketStatus status, LocalDateTime ahora) {
        Ticket ticket = new Ticket();
        ticket.setEventId(evento.getId());
        ticket.setType(type);
        ticket.setPrice(request.precio());
        ticket.setHolder(null);
        ticket.setStatus(status);
        ticket.setUsed(false);
        ticket.setCreatedAt(ahora);
        return ticket;
    }

    public TicketDTOResponse toResponse(Ticket ticket) {
        return new TicketDTOResponse(
                ticket.getId(),
                ticket.getEventId(),
                ticket.getType().getDisplayName(),
                ticket.getPrice(),
                ticket.getHolder(),
                ticket.getStatus().getDisplayName(),
                ticket.isUsed(),
                ticket.getCreatedAt());
    }
}
