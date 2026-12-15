package JMR.SDD.DocumentsAnalizer.keyword.service;

import JMR.SDD.DocumentsAnalizer.keyword.controller.KeywordResponse;
import JMR.SDD.DocumentsAnalizer.keyword.entity.KeywordEntity;

public final class KeywordMapper {

    private KeywordMapper() {
    }

    public static KeywordResponse toResponse(KeywordEntity entity) {
        return new KeywordResponse(
                entity.getId(),
                entity.getTextoNormalizado(),
                entity.getFechaAlta());
    }
}
