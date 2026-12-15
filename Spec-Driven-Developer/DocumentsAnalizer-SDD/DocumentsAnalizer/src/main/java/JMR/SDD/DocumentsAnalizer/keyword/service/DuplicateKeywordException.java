package JMR.SDD.DocumentsAnalizer.keyword.service;

public class DuplicateKeywordException extends RuntimeException {

    public DuplicateKeywordException() {
        super("Ya existe una keyword con ese texto normalizado.");
    }
}
