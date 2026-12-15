package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentSummaryResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.PageResponse;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import org.springframework.data.domain.Page;

import java.util.List;

public final class DocumentMapper {

    private DocumentMapper() {
    }

    public static DocumentResponse toResponse(DocumentEntity entity) {
        return new DocumentResponse(
                entity.getId(),
                entity.getHash(),
                entity.getFormato().name(),
                entity.getTextoTranscripto(),
                entity.getTopico(),
                entity.getEstado().apiValue(),
                entity.getFechaAlta());
    }

    public static DocumentSummaryResponse toSummary(DocumentEntity entity) {
        return new DocumentSummaryResponse(
                entity.getId(),
                entity.getHash(),
                entity.getFormato().name(),
                entity.getTopico(),
                entity.getEstado().apiValue(),
                entity.getFechaAlta());
    }

    public static PageResponse<DocumentSummaryResponse> toSummaryPage(Page<DocumentEntity> page) {
        List<DocumentSummaryResponse> contenido = page.getContent().stream()
                .map(DocumentMapper::toSummary)
                .toList();
        return new PageResponse<>(
                contenido,
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }
}
