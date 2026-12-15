
package app.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import app.dto.VendorKycRequest;
import app.service.impl.VendorKycServiceImpl;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vendors/kyc")
@CrossOrigin(originPatterns = "*")
public class VendorKycController {

    private final VendorKycServiceImpl vendorKycService;

    public VendorKycController(VendorKycServiceImpl vendorKycService) {
        this.vendorKycService = vendorKycService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> submitKyc(
            @Valid @ModelAttribute VendorKycRequest request) {

        try {
            System.out.println("========== KYC DEBUG START ==========");
            System.out.println("KYC request received");

            String message = vendorKycService.submitKyc(request);

            System.out.println("KYC submission completed successfully");
            System.out.println("========== KYC DEBUG END ==========");

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", message));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));

        } catch (Exception exception) {
            System.err.println("========== KYC ERROR ==========");
            exception.printStackTrace();
            System.err.println("========== KYC ERROR END ==========");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "KYC submission failed"));
        }
    }

    // Handle DTO validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(
            MethodArgumentNotValidException exception) {

        String errorMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid KYC details");

        return ResponseEntity.badRequest()
                .body(Map.of("error", errorMessage));
    }

    // Handle multipart upload errors
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Map<String, String>> handleMultipartError(
            MultipartException exception) {

        return ResponseEntity.badRequest()
                .body(Map.of("error",
                        "Invalid or missing uploaded document"));
    }
}
