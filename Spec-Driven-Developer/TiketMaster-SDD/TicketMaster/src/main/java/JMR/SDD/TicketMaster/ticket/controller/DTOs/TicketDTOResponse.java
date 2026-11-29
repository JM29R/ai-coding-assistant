package JMR.SDD.TicketMaster.ticket.controller.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
