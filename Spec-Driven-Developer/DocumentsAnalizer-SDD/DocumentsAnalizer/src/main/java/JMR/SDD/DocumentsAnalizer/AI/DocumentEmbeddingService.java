package JMR.SDD.DocumentsAnalizer.AI;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.repository.DocumentRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class DocumentEmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final DocumentRepository documentRepository;

    public DocumentEmbeddingService(@Qualifier("googleGenAiTextEmbedding")EmbeddingModel embeddingModel,
                                    DocumentRepository documentRepository) {
        this.embeddingModel = embeddingModel;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public void generateAndSaveEmbedding(Long documentId, String textoTranscripto) {
        float[] vector = embeddingModel.embed(textoTranscripto);
        documentRepository.updateEmbedding(documentId, Arrays.toString(vector));
    }

    public List<DocumentEntity> searchSimilar(String query, int limit) {
        float[] queryVector = embeddingModel.embed(query);
        return documentRepository.findSimilar(Arrays.toString(queryVector), limit);
    }
}
