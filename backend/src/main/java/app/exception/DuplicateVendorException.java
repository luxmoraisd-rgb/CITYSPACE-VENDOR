
package app.exception;

public class DuplicateVendorException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateVendorException(String message) {
        super(message);
    }
}
