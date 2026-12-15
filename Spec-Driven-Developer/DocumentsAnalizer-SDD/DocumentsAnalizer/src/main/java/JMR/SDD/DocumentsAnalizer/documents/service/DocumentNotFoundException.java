package JMR.SDD.DocumentsAnalizer.documents.service;

public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(String message) {
        super(message);
    }
}
