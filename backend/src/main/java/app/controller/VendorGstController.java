
package app.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.VendorGstRequest;
import app.service.impl.VendorGstServiceImpl;
import jakarta.validation.Valid;




@RestController
@RequestMapping("/api/vendors/gst")
@CrossOrigin(originPatterns = "*")
public class VendorGstController {

    private final VendorGstServiceImpl vendorGstService;

    public VendorGstController(VendorGstServiceImpl vendorGstService) {
        this.vendorGstService = vendorGstService;
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> submitGst(
            @Valid @ModelAttribute VendorGstRequest request) {

        String message = vendorGstService.submitGst(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", message));
    }

}
