package JMR.SDD.DocumentsAnalizer.documents.entity;

import java.util.Locale;

public enum DocumentFormat {
    PDF,
    DOCX,
    PPTX,
    TXT,
    HTML,
    MD;

    public static DocumentFormat fromFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Nombre de archivo no válido");
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            throw new IllegalArgumentException("Formato no admitido");
        }
        String extension = filename.substring(dot + 1).trim().toUpperCase(Locale.ROOT);
        try {
            return DocumentFormat.valueOf(extension);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Formato no admitido");
        }
    }

    public static DocumentFormat fromApiValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Formato no válido");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return DocumentFormat.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Formato no válido");
        }
    }
}
