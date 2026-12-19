package JMR.SDD.DocumentsAnalizer.AI;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiService {

private final ChatClient chatClient;

    public AiService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("Sos un asistente técnico conciso y claro.")
                .build();
    }

    public String chat(String mensaje) {
        return chatClient.prompt()
                .user(mensaje)
                .call()
                .content();
    }

    public KeywordAIResponse getKeywords(String texto, List<String> keywords) {
        return chatClient.prompt()
                .system("""
                    Extraé entre 5 y 10 palabras clave relevantes del texto. Respondé únicamente en el idioma del texto.
                    Si existe alguna keyword parecida a las que ya existen devolver la ya existente.
                    Todas las keywords normalizadas en minusculas
                    El topico es de que se trata el texto, tambien todo en minusculas ejemplos: matematica, fisica, lengua, ingles.
                    Ademas el difficulty tiene que ser exactamente una de estas 3 opciones: INITIAL, INTERMEDIATE, ADVANCED
                    LISTA DE KEYWORDS EXISTENTE:""" + keywords
                )
                .user(texto)
                .call()
                .entity(KeywordAIResponse.class);

    }



}
