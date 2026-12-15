package JMR.SDD.DocumentsAnalizer.documentskeywords.service;

public class AssociationNotFoundException extends RuntimeException {

    public AssociationNotFoundException() {
        super("Asociación no encontrada.");
    }
}
