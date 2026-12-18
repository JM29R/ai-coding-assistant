package JMR.SDD.DocumentsAnalizer.AI;


import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String mensaje) {
        return aiService.chat(mensaje);
    }


    @GetMapping("/keyword")
    public KeywordAIResponse keyword(@RequestParam  String text) {
        List<String> k = new ArrayList<String>();

        return aiService.getKeywords(text, k );
    }


}
