package JMR.SDD.DocumentsAnalizer.documents.entity;

import java.util.Locale;

public enum DocumentStatus {
    PENDING("Pendiente"),
    PROCESSED("Procesado"),
    ERROR("Error"),
    DELETED("Eliminado");

    private final String apiValue;

    DocumentStatus(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static DocumentStatus fromApiValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Estado no válido");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (DocumentStatus status : values()) {
            if (status.apiValue.toLowerCase(Locale.ROOT).equals(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado no válido");
    }
}
