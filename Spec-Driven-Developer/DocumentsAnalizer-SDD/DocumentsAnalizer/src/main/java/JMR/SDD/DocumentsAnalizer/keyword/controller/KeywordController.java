package JMR.SDD.DocumentsAnalizer.keyword.controller;

import JMR.SDD.DocumentsAnalizer.keyword.service.KeywordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/keywords")
public class KeywordController {

    private final KeywordService keywordService;

    public KeywordController(KeywordService keywordService) {
        this.keywordService = keywordService;
    }

    @PostMapping
    public ResponseEntity<KeywordResponse> create(
            @RequestBody(required = false) KeywordCreateRequest request) {
        KeywordResponse response = keywordService.create(request);
        return ResponseEntity.created(URI.create("/keywords/" + response.id())).body(response);
    }

    @GetMapping
    public List<KeywordResponse> list() {
        return keywordService.list();
    }

    @GetMapping("/{id}")
    public KeywordResponse getById(@PathVariable Long id) {
        return keywordService.getById(id);
    }

    @GetMapping("/document7{id}")
    public List<KeywordResponse> listByDocument(@PathVariable Long id) {

        return keywordService.listByDocument(id);

    }


}
