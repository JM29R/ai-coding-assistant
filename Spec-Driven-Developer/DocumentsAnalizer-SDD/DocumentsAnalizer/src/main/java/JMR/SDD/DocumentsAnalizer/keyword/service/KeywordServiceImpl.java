package JMR.SDD.DocumentsAnalizer.keyword.service;

import JMR.SDD.DocumentsAnalizer.keyword.controller.KeywordCreateRequest;
import JMR.SDD.DocumentsAnalizer.keyword.controller.KeywordResponse;
import JMR.SDD.DocumentsAnalizer.keyword.entity.KeywordEntity;
import JMR.SDD.DocumentsAnalizer.keyword.repository.KeywordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@Slf4j
public class KeywordServiceImpl implements KeywordService {

    private static final Sort POR_ID_ASCENDENTE = Sort.by(Sort.Direction.ASC, "id");

    private final KeywordRepository repository;
    private final KeywordNormalizer normalizer;

    public KeywordServiceImpl(KeywordRepository repository, KeywordNormalizer normalizer) {
        this.repository = repository;
        this.normalizer = normalizer;
    }

    @Override
    @Transactional
    public KeywordResponse create(KeywordCreateRequest request) {
        String textoNormalizado = normalizer.normalize(request == null ? null : request.texto());
        if (textoNormalizado.isEmpty()) {
            throw new InvalidKeywordException();
        }

        if (repository.existsByTextoNormalizado(textoNormalizado)) {
            throw new DuplicateKeywordException();
        }

        KeywordEntity entity = new KeywordEntity();
        entity.setTextoNormalizado(textoNormalizado);
        entity.setFechaAlta(OffsetDateTime.now(ZoneOffset.UTC));

        KeywordEntity saved;
        try {
            saved = repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Conflicto de unicidad al crear keyword");
            throw new DuplicateKeywordException();
        }

        log.info("Keyword creada id={}", saved.getId());
        return KeywordMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KeywordResponse> list() {
        return repository.findAll(POR_ID_ASCENDENTE).stream()
                .map(KeywordMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public KeywordResponse getById(Long id) {
        if (id == null) {
            throw new KeywordNotFoundException();
        }
        return repository.findById(id)
                .map(KeywordMapper::toResponse)
                .orElseThrow(KeywordNotFoundException::new);
    }
}
