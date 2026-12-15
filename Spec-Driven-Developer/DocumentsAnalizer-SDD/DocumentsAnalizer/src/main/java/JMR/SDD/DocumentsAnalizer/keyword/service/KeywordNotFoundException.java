package JMR.SDD.DocumentsAnalizer.keyword.service;

public class KeywordNotFoundException extends RuntimeException {

    public KeywordNotFoundException() {
        super("Keyword no encontrada.");
    }
}
