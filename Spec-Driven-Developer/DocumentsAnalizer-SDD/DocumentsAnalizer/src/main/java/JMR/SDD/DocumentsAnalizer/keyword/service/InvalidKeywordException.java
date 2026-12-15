package JMR.SDD.DocumentsAnalizer.keyword.service;

public class InvalidKeywordException extends RuntimeException {

    public InvalidKeywordException() {
        super("El texto normalizado no puede quedar vacío.");
    }
}
