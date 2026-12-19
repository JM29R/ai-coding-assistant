package JMR.SDD.DocumentsAnalizer.documents.entity;

import java.util.Locale;

public enum DocumentDifficulty {
    INITIAL("Inicial"),
    INTERMEDIATE("Intermedio"),
    ADVANCED("Avanzado");

    private final String apiValue;

    DocumentDifficulty(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }

    public static DocumentDifficulty fromApiValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Dificultad no válida");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (DocumentDifficulty difficulty : values()) {
            if (difficulty.apiValue.toLowerCase(Locale.ROOT).equals(normalized)) {
                return difficulty;
            }
        }
        throw new IllegalArgumentException("Dificultad no válida");
    }
}
