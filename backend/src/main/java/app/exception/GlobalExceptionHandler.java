package app.exception;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Duplicate Vendor Exception
    @ExceptionHandler(DuplicateVendorException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateVendor(
            DuplicateVendorException ex) {

        Map<String, Object> response = new HashMap<>();

        response.put("status", 409);
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    // Validation Exception
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid request");

        logger.warn("Request validation error: {}", message);

        Map<String, String> response = new HashMap<>();
        response.put("message", message);

        return ResponseEntity.badRequest().body(response);
    }

    // Invalid JSON Exception
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        Map<String, String> response = new HashMap<>();
        response.put("message", "Invalid request body or JSON format");

        return ResponseEntity.badRequest().body(response);
    }

    // Type Mismatch Exception (e.g. invalid path variable / query param type)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        logger.warn("Parameter type mismatch for '{}': {}", ex.getName(), ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Invalid value for parameter '" + ex.getName() + "'");

        return ResponseEntity.badRequest().body(response);
    }

    // Illegal Argument Exception
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException ex) {

        logger.warn("Validation error: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("message",
                ex.getMessage() != null ? ex.getMessage() : "Invalid request");

        return ResponseEntity.badRequest().body(response);
    }

    // Illegal State Exception
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleSaveError(
            IllegalStateException ex) {

        logger.error("Illegal state exception", ex);

        Map<String, String> response = new HashMap<>();
        response.put("message",
                ex.getMessage() != null ? ex.getMessage() : "Unable to save registration");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // Duplicate Database Key Exception
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateKey(
            DuplicateKeyException ex) {

        logger.warn("Duplicate database value", ex);

        Map<String, String> response = new HashMap<>();
        response.put("message",
                "A record with one of these values already exists. Please check your details.");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // Database Exception
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseError(
            DataAccessException ex) {

        logger.error("Database operation failed", ex);

        Throwable mostSpecific = ex.getMostSpecificCause();
        String detail = (mostSpecific != null && mostSpecific.getMessage() != null && !mostSpecific.getMessage().isBlank())
                ? mostSpecific.getMessage()
                : "Please try again.";

        Map<String, String> response = new HashMap<>();
        response.put("message", "Database operation failed: " + detail);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    // Global Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(
            Exception ex) {

        logger.error("Unhandled application exception", ex);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Something went wrong. Please try again.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
@ExceptionHandler(value =VendorNotFoundException.class)
    public ResponseEntity<?>vendorNotFoundException(VendorNotFoundException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        
    }
    
    @ExceptionHandler(value = BadRequestException.class)
    public ResponseEntity<?> badRequestException(BadRequestException e) {

        return new ResponseEntity<>(
                e.getMessage(),
                HttpStatus.BAD_REQUEST);
    }

    // ==========================================
    // 2. RESOURCE NOT FOUND
    // ==========================================

    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<?> resourceNotFoundException(
            ResourceNotFoundException e) {

        return new ResponseEntity<>(
                e.getMessage(),
                HttpStatus.NOT_FOUND);
    }

    // ==========================================
    // 3. DUPLICATE RESOURCE
    // ==========================================

    @ExceptionHandler(value = DuplicateResourceException.class)
    public ResponseEntity<?> duplicateResourceException(
            DuplicateResourceException e) {

        return new ResponseEntity<>(
                e.getMessage(),
                HttpStatus.CONFLICT);
    }

    // ==========================================
    // 4. DATABASE OPERATION ERROR
    // ==========================================

    @ExceptionHandler(value = DatabaseOperationException.class)
    public ResponseEntity<?> databaseOperationException(
            DatabaseOperationException e) {

        return new ResponseEntity<>(
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex) {

        logger.warn("Unsupported media type: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(Map.of("message", ex.getMessage() != null ? ex.getMessage() : "Unsupported content type"));
    }

    @ExceptionHandler(InvalidDiningRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidDiningRequest(
            InvalidDiningRequestException ex) {

        logger.warn("Invalid dining request: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(Map.of("message", ex.getMessage() != null ? ex.getMessage() : "Invalid dining request"));
    }

    @ExceptionHandler(DiningConflictException.class)
    public ResponseEntity<Map<String, String>> handleDiningConflict(
            DiningConflictException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", ex.getMessage() != null ? ex.getMessage() : "Dining resource conflict"));
    }

    @ExceptionHandler(DiningOperationException.class)
    public ResponseEntity<Map<String, String>> handleDiningOperation(
            DiningOperationException ex) {

        logger.error("Dining operation error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", ex.getMessage() != null ? ex.getMessage() : "Dining operation failed"));
    }

    @ExceptionHandler({
        RestaurantDetailsNotFoundException.class,
        RestaurantTableNotFoundException.class,
        OfferNotFoundException.class,
        OpeningHoursNotFoundException.class,
        TimeSlotNotFoundException.class
    })
    public ResponseEntity<Map<String, String>> handleDiningNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage() != null ? ex.getMessage() : "Resource not found"));
    }
}
