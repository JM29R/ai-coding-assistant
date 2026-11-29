package JMR.SDD.TicketMaster.ticket.controller.DTOs;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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
