package app.exception;

public class InvalidDiningRequestException extends RuntimeException {

    public InvalidDiningRequestException(String message) {
        super(message);
    }
}