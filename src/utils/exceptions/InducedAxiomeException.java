package utils.exceptions;

public class InducedAxiomeException extends RuntimeException {

    public InducedAxiomeException() {
        super("The parsed grammar has an induced axiome. Grammar must be depurated or at least not contain the axiome within the productions...");
    }
    
}
