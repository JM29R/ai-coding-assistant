package JMR.SDD.DocumentsAnalizer.documentskeywords.service;

import java.util.List;

public interface DocumentKeywordService {

    Long create(Long documentId, Long keywordId);

    List<Long> list();

    List<Long> listByDocumentId(Long documentId);

    List<Long> listByKeywordId(Long keywordId);

    List<Long> findKeywordIdsByDocumentId(Long documentId);

    List<Long> findDocumentIdsByKeywordId(Long keywordId);

    void unlink(Long id);
}
