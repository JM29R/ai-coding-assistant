package JMR.SDD.DocumentsAnalizer.keyword.repository;

import JMR.SDD.DocumentsAnalizer.keyword.entity.KeywordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KeywordRepository extends JpaRepository<KeywordEntity, Long> {

    boolean existsByTextoNormalizado(String textoNormalizado);
}
