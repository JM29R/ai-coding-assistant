package JMR.SDD.DocumentsAnalizer.keyword.repository;

import JMR.SDD.DocumentsAnalizer.keyword.entity.KeywordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KeywordRepository extends JpaRepository<KeywordEntity, Long> {

    boolean existsByTextoNormalizado(String textoNormalizado);

    Optional<KeywordEntity> findByTextoNormalizado(String textoNormalizado);
}
