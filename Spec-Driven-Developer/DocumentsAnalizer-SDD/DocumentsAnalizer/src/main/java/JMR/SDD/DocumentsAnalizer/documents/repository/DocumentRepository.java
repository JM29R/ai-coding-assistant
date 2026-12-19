package JMR.SDD.DocumentsAnalizer.documents.repository;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    Page<DocumentEntity> findByEstadoNot(DocumentStatus estado, Pageable paginado);

    Page<DocumentEntity> findByEstadoAndFormatoAndEstadoNot(
            DocumentStatus estado, DocumentFormat formato, DocumentStatus estadoNot, Pageable paginado);

    Page<DocumentEntity> findByFormatoAndEstadoNot(
            DocumentFormat formato, DocumentStatus estadoNot, Pageable paginado);

    Page<DocumentEntity> findByEstadoAndEstadoNot(
            DocumentStatus estado, DocumentStatus estadoNot, Pageable paginado);

    Optional<DocumentEntity> findByIdAndEstadoNot(Long id, DocumentStatus estado);

    Page<DocumentEntity> findByEstado(DocumentStatus estado, Pageable paginado);

    Optional<DocumentEntity> findByHash(String hash);


    @Modifying
    @Query(value = """
    UPDATE documents
    SET embedding = CAST(:embedding AS vector)
    WHERE id = :id
""", nativeQuery = true)
    void updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);

    @Query(value = """
    SELECT *
    FROM documents
    WHERE estado = 'PROCESSED'
      AND embedding IS NOT NULL
    ORDER BY embedding <=> CAST(:queryEmbedding AS vector)
    LIMIT :limit
""", nativeQuery = true)
    List<DocumentEntity> findSimilar(
            @Param("queryEmbedding") String queryEmbedding,
            @Param("limit") int limit
    );
}
