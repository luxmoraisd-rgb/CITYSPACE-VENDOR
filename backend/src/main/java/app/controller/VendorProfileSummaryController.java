
package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import app.dto.VendorProfileSummaryResponse;
import app.service.VendorProfileSummaryService;

@RestController
@RequestMapping("/api/vendors/profile")
@CrossOrigin(originPatterns = "*")
public class VendorProfileSummaryController {

    private final VendorProfileSummaryService profileSummaryService;

    public VendorProfileSummaryController(
            VendorProfileSummaryService profileSummaryService) {

        this.profileSummaryService = profileSummaryService;
    }

    @GetMapping("/summary")
    public ResponseEntity<VendorProfileSummaryResponse> getProfileSummary(
            @RequestParam String vendorId) {

        VendorProfileSummaryResponse response =
                profileSummaryService.getProfileSummary(vendorId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
