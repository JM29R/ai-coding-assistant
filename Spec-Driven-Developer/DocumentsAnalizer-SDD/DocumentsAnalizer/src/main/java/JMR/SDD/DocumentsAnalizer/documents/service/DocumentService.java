package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentSummaryResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.PageResponse;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface DocumentService {

    DocumentResponse register(MultipartFile file);

    PageResponse<DocumentSummaryResponse> list(
            DocumentStatus estadoOpcional,
            DocumentFormat formatoOpcional,
            int pagina,
            int tamano);

    DocumentResponse getById(Long id);

    PageResponse<DocumentSummaryResponse> listDeleted(int pagina, int tamano);

    DocumentResponse softDelete(Long id);

    List<DocumentResponse> getByKeyword(Long id);

}
