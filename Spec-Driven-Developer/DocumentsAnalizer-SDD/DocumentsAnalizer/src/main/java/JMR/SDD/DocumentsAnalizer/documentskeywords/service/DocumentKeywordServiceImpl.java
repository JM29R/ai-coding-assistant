package JMR.SDD.DocumentsAnalizer.documentskeywords.service;

import JMR.SDD.DocumentsAnalizer.documentskeywords.entity.DocumentKeywordEntity;
import JMR.SDD.DocumentsAnalizer.documentskeywords.repository.DocumentKeywordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class DocumentKeywordServiceImpl implements DocumentKeywordService {

    private static final Sort POR_ID_ASCENDENTE = Sort.by(Sort.Direction.ASC, "id");

    private final DocumentKeywordRepository repository;

    public DocumentKeywordServiceImpl(DocumentKeywordRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Long create(Long documentId, Long keywordId) {
        if (documentId == null || keywordId == null) {
            throw new InvalidAssociationException();
        }

        DocumentKeywordEntity entity = new DocumentKeywordEntity();
        entity.setDocumentId(documentId);
        entity.setKeywordId(keywordId);

        DocumentKeywordEntity saved;
        try {
            saved = repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("No se pudo crear la asociación: documento o keyword inexistente");
            throw new AssociatedEntityNotFoundException();
        }

        log.info("Asociación creada id={} documentId={} keywordId={}",
                saved.getId(), saved.getDocumentId(), saved.getKeywordId());
        return saved.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> list() {
        return repository.findAll(POR_ID_ASCENDENTE).stream()
                .map(DocumentKeywordEntity::getId)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> listByDocumentId(Long documentId) {
        if (documentId == null) {
            throw new InvalidAssociationException();
        }
        return repository.findAllByDocumentIdOrderByIdAsc(documentId).stream()
                .map(DocumentKeywordEntity::getId)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> listByKeywordId(Long keywordId) {
        if (keywordId == null) {
            throw new InvalidAssociationException();
        }
        return repository.findAllByKeywordIdOrderByIdAsc(keywordId).stream()
                .map(DocumentKeywordEntity::getId)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findKeywordIdsByDocumentId(Long documentId) {
        if (documentId == null) {
            throw new InvalidAssociationException();
        }
        return repository.findKeywordIdsByDocumentId(documentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findDocumentIdsByKeywordId(Long keywordId) {
        if (keywordId == null) {
            throw new InvalidAssociationException();
        }
        return repository.findDocumentIdsByKeywordId(keywordId);
    }

    @Override
    @Transactional
    public void unlink(Long id) {
        if (id == null) {
            throw new InvalidAssociationException();
        }
        if (!repository.existsById(id)) {
            log.warn("No se pudo desvincular: asociación inexistente id={}", id);
            throw new AssociationNotFoundException();
        }
        repository.deleteById(id);
        log.info("Asociación desvinculada id={}", id);
    }
}
