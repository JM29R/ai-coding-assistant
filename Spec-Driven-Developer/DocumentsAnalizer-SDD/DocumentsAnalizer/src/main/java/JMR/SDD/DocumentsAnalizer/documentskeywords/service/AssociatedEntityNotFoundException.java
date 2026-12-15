package JMR.SDD.DocumentsAnalizer.documentskeywords.service;

public class AssociatedEntityNotFoundException extends RuntimeException {

    public AssociatedEntityNotFoundException() {
        super("El documento o la keyword indicados no existen.");
    }
}
