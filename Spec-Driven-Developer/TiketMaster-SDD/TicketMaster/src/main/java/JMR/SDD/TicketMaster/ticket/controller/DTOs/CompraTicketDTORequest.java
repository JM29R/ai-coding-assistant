package JMR.SDD.TicketMaster.ticket.controller.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompraTicketDTORequest(
        @NotBlank(message = "El poseedor es obligatorio")
        @Size(max = 100, message = "El poseedor no puede superar los 100 caracteres")
        String poseedor
) {
}
