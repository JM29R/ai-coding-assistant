package JMR.SDD.DocumentsAnalizer.documentskeywords.service;

public class InvalidAssociationException extends RuntimeException {

    public InvalidAssociationException() {
        super("Datos incompletos para la asociación.");
    }
}
