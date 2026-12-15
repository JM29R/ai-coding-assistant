package JMR.SDD.DocumentsAnalizer.documents.controller;

import java.time.OffsetDateTime;

public record DocumentSummaryResponse(
        Long id,
        String hash,
        String formato,
        String topico,
        String estado,
        OffsetDateTime fechaAlta) {
}
