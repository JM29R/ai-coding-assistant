package JMR.SDD.DocumentsAnalizer.documents.repository;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
