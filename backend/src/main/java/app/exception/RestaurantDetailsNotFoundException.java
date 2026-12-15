package app.exception;

public class RestaurantDetailsNotFoundException extends RuntimeException {

    public RestaurantDetailsNotFoundException(String message) {
        super(message);
    }
}