package JMR.SDD.DocumentsAnalizer.AI;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentDifficulty;

import java.util.List;

public record KeywordAIResponse(

        List<String> keywords,
        String topico,
        DocumentDifficulty difficulty
) {
}
