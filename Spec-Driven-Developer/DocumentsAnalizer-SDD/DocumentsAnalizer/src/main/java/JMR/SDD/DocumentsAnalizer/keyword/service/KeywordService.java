package JMR.SDD.DocumentsAnalizer.keyword.service;

import JMR.SDD.DocumentsAnalizer.keyword.controller.KeywordCreateRequest;
import JMR.SDD.DocumentsAnalizer.keyword.controller.KeywordResponse;

import java.util.List;

public interface KeywordService {

    KeywordResponse create(KeywordCreateRequest request);

    List<KeywordResponse> list();

    KeywordResponse getById(Long id);

    void associatedKeywords(List<String> keywords, Long idDocument);

    List<String> listAllString();

    List<KeywordResponse> listByDocument(Long id);
}
