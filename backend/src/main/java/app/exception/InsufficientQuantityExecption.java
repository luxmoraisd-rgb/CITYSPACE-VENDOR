package app.exception;

public class InsufficientQuantityExecption extends RuntimeException {

    public InsufficientQuantityExecption(String message) {
        super(message);
    }
}