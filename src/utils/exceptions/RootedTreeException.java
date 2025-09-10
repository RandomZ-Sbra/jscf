package utils.exceptions;

public class RootedTreeException extends Exception {
    
    public RootedTreeException() {
        super("This tree already has a root, cannot add more than one root to a tree.");
    }
}
