package JMR.SDD.DocumentsAnalizer.keyword.controller;

import java.time.OffsetDateTime;

public record KeywordResponse(
        Long id,
        String textoNormalizado,
        OffsetDateTime fechaAlta) {
}
