package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.AI.AiService;
import JMR.SDD.DocumentsAnalizer.AI.KeywordAIResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentSummaryResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.PageResponse;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import JMR.SDD.DocumentsAnalizer.documents.repository.DocumentRepository;
import JMR.SDD.DocumentsAnalizer.keyword.repository.KeywordRepository;
import JMR.SDD.DocumentsAnalizer.keyword.service.KeywordService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@AllArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final KeywordService keywordService;
    private final DocumentRepository repository;
    private final TextExtractor textExtractor;
    private final TextHashGenerator textHashGenerator;
    private final AiService aiService;


    @Override
    @Transactional
    public DocumentResponse register(MultipartFile file) {
        if (file == null) {
            throw new InvalidDocumentException("Falta el archivo");
        }
        if (file.isEmpty() || file.getSize() == 0) {
            throw new InvalidDocumentException("El archivo está vacío");
        }

        String filename = file.getOriginalFilename();
        DocumentFormat format;
        try {
            format = DocumentFormat.fromFilename(filename);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDocumentException("Formato no admitido");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidDocumentException("No se pudo leer el archivo");
        }
        if (content.length == 0) {
            throw new InvalidDocumentException("El archivo está vacío");
        }

        ExtractedText extracted = extractSafely(content, filename, format);
        String texto = extracted == null ? null : extracted.texto();
        if (texto == null || texto.isBlank()) {
            throw new InvalidDocumentException("El archivo no contiene texto extraíble");
        }

        String hash = textHashGenerator.sha256Hex(texto);

        DocumentEntity entity = new DocumentEntity();
        entity.setHash(hash);
        entity.setFormato(format);
        entity.setTextoTranscripto(texto);
        entity.setTopico("");
        entity.setEstado(DocumentStatus.PENDING);
        entity.setFechaAlta(OffsetDateTime.now(ZoneOffset.UTC));

        DocumentEntity saved = repository.save(entity);
        log.info("Documento registrado id={} formato={} estado={} bytes={}",
                saved.getId(), saved.getFormato(), saved.getEstado(), content.length);

        KeywordAIResponse K = aiService.getKeywords(texto, keywordService.listAllString());


        keywordService.associatedKeywords(K.keywords(),saved.getId());


        return DocumentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DocumentSummaryResponse> list(
            DocumentStatus estadoOpcional,
            DocumentFormat formatoOpcional,
            int pagina,
            int tamano) {
        validatePagination(pagina, tamano);
        if (estadoOpcional == DocumentStatus.DELETED) {
            throw new InvalidDocumentException("Filtro de estado no válido");
        }

        Pageable paginado = PageRequest.of(pagina, tamano);
        Page<DocumentEntity> page;
        if (estadoOpcional != null && formatoOpcional != null) {
            page = repository.findByEstadoAndFormatoAndEstadoNot(
                    estadoOpcional, formatoOpcional, DocumentStatus.DELETED, paginado);
        } else if (estadoOpcional != null) {
            page = repository.findByEstadoAndEstadoNot(estadoOpcional, DocumentStatus.DELETED, paginado);
        } else if (formatoOpcional != null) {
            page = repository.findByFormatoAndEstadoNot(formatoOpcional, DocumentStatus.DELETED, paginado);
        } else {
            page = repository.findByEstadoNot(DocumentStatus.DELETED, paginado);
        }
        return DocumentMapper.toSummaryPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getById(Long id) {
        if (id == null) {
            throw new DocumentNotFoundException("Documento no encontrado");
        }
        DocumentEntity entity = repository.findByIdAndEstadoNot(id, DocumentStatus.DELETED)
                .orElseThrow(() -> new DocumentNotFoundException("Documento no encontrado"));
        return DocumentMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DocumentSummaryResponse> listDeleted(int pagina, int tamano) {
        validatePagination(pagina, tamano);
        Pageable paginado = PageRequest.of(pagina, tamano);
        Page<DocumentEntity> page = repository.findByEstado(DocumentStatus.DELETED, paginado);
        return DocumentMapper.toSummaryPage(page);
    }

    @Override
    @Transactional
    public DocumentResponse softDelete(Long id) {
        if (id == null) {
            throw new DocumentNotFoundException("Documento no encontrado");
        }
        DocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Documento no encontrado"));

        if (entity.getEstado() == DocumentStatus.DELETED) {
            log.info("Baja lógica repetida sin cambios id={}", entity.getId());
            return DocumentMapper.toResponse(entity);
        }

        entity.setEstado(DocumentStatus.DELETED);
        DocumentEntity saved = repository.save(entity);
        log.info("Documento dado de baja id={} estado={}", saved.getId(), saved.getEstado());
        return DocumentMapper.toResponse(saved);
    }

    private ExtractedText extractSafely(byte[] content, String filename, DocumentFormat format) {
        try {
            return textExtractor.extract(content, filename, format);
        } catch (InvalidDocumentException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            log.warn("Fallo inesperado en extracción: formato={}, tipoError={}",
                    format, ex.getClass().getSimpleName());
            throw new InvalidDocumentException("No se pudo extraer texto del archivo");
        }
    }

    private void validatePagination(int pagina, int tamano) {
        if (pagina < 0 || tamano < 1) {
            throw new InvalidDocumentException("Parámetros de paginación no válidos");
        }
    }
}
