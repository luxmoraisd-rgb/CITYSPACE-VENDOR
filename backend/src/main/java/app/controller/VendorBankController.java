package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import app.dto.VendorBankRequest;
import app.service.VendorBankService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vendors/bank")
@CrossOrigin(originPatterns = "*")
public class VendorBankController {

    private final VendorBankService vendorBankService;

    public VendorBankController(VendorBankService vendorBankService) {
        this.vendorBankService = vendorBankService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> submitBankDetails(
            @Valid @ModelAttribute VendorBankRequest request) {

        String message = vendorBankService.submitBankDetails(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(java.util.Map.of("message", message));
    }
}