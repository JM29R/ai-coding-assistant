package JMR.SDD.TicketMaster.ticket.entity;

import java.util.Locale;

import JMR.SDD.TicketMaster.ticket.exception.TicketBusinessException;

/**
 * Clase de entrada de un ticket.
 *
 * <p>La API acepta los textos {@code Popular}, {@code VIP} y {@code M&T}; la base
 * persiste los nombres de las constantes. {@code MYT} también se acepta como
 * alias técnico.</p>
 */
public enum TicketType {
    POPULAR("Popular"),
    VIP("VIP"),
    MYT("M&T");

    private static final String MENSAJE_CLASE_INVALIDA =
            "Clase inválida: '%s'. Valores permitidos: Popular, VIP, M&T";

    private final String displayName;

    TicketType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Normaliza el texto recibido a una clase válida, sin distinguir mayúsculas/minúsculas.
     *
     * @throws TicketBusinessException si el texto no corresponde a una clase permitida
     */
    public static TicketType fromString(String value) {
        String clave = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        return switch (clave) {
            case "POPULAR" -> POPULAR;
            case "VIP" -> VIP;
            case "M&T", "MYT" -> MYT;
            default -> throw new TicketBusinessException(String.format(MENSAJE_CLASE_INVALIDA, value));
        };
    }
}
