package app.exception;

public class OpeningHoursNotFoundException extends RuntimeException {

    public OpeningHoursNotFoundException(String message) {
        super(message);
    }
}