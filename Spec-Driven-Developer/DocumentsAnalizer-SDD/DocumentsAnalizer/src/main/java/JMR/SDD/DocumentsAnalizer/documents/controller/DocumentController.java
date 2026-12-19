package JMR.SDD.DocumentsAnalizer.documents.controller;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import JMR.SDD.DocumentsAnalizer.documents.service.DocumentService;
import JMR.SDD.DocumentsAnalizer.documents.service.InvalidDocumentException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<DocumentResponse> register(
            @RequestParam(value = "file", required = false) MultipartFile file) {
        DocumentResponse response = documentService.register(file);
        return ResponseEntity.created(URI.create("/documents/" + response.id())).body(response);
    }

    @GetMapping
    public PageResponse<DocumentSummaryResponse> list(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String formato,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        DocumentStatus estadoFilter = parseEstado(estado);
        DocumentFormat formatoFilter = parseFormato(formato);
        validatePagination(pagina, tamano);
        return documentService.list(estadoFilter, formatoFilter, pagina, tamano);
    }

    @GetMapping("/deleted")
    public PageResponse<DocumentSummaryResponse> listDeleted(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        validatePagination(pagina, tamano);
        return documentService.listDeleted(pagina, tamano);
    }

    @GetMapping("/{id}")
    public DocumentResponse getById(@PathVariable Long id) {
        return documentService.getById(id);
    }

    @GetMapping("/keyword/{id}")
    public List<DocumentResponse> getByKeyword(@PathVariable Long id) {

        return documentService.getByKeyword(id);
    }

    @DeleteMapping("/{id}")
    public DocumentResponse softDelete(@PathVariable Long id) {
        return documentService.softDelete(id);
    }

    private DocumentStatus parseEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        try {
            DocumentStatus status = DocumentStatus.fromApiValue(estado);
            if (status == DocumentStatus.DELETED) {
                throw new IllegalArgumentException("Estado no válido");
            }
            return status;
        } catch (IllegalArgumentException ex) {
            throw new InvalidDocumentException("Filtro de estado no válido");
        }
    }

    private DocumentFormat parseFormato(String formato) {
        if (formato == null || formato.isBlank()) {
            return null;
        }
        try {
            return DocumentFormat.fromApiValue(formato);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDocumentException("Filtro de formato no válido");
        }
    }

    private void validatePagination(int pagina, int tamano) {
        if (pagina < 0 || tamano < 1) {
            throw new InvalidDocumentException("Parámetros de paginación no válidos");
        }
    }
}
