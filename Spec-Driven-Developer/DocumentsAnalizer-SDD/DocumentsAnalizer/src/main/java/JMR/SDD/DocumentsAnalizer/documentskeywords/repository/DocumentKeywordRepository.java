package JMR.SDD.DocumentsAnalizer.documentskeywords.repository;

import JMR.SDD.DocumentsAnalizer.documentskeywords.entity.DocumentKeywordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentKeywordRepository extends JpaRepository<DocumentKeywordEntity, Long> {

    @Query("SELECT dk.keywordId FROM DocumentKeywordEntity dk WHERE dk.documentId = :documentId")
    List<Long> findKeywordIdsByDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT dk.documentId FROM DocumentKeywordEntity dk WHERE dk.keywordId = :keywordId")
    List<Long> findDocumentIdsByKeywordId(@Param("keywordId") Long keywordId);

    List<DocumentKeywordEntity> findAllByDocumentIdOrderByIdAsc(Long documentId);

    List<DocumentKeywordEntity> findAllByKeywordIdOrderByIdAsc(Long keywordId);
}
