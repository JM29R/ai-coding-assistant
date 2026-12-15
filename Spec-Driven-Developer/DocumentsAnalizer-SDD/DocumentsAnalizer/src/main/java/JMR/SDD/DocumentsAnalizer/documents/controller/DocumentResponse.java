package JMR.SDD.DocumentsAnalizer.documents.controller;

import java.time.OffsetDateTime;

public record DocumentResponse(
        Long id,
        String hash,
        String formato,
        String textoTranscripto,
        String topico,
        String estado,
        OffsetDateTime fechaAlta) {
}
