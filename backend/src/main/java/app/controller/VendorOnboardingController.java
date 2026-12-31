package app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.VendorOnboardingProgressResponse;
import app.service.VendorOnboardingService;

@RestController
@RequestMapping("/api/vendors/onboarding")
@CrossOrigin(originPatterns = "*")
public class VendorOnboardingController {

    @Autowired
    private VendorOnboardingService vendorOnboardingService;

    @GetMapping("/progress")
    public ResponseEntity<VendorOnboardingProgressResponse> getOnboardingProgress(
            @RequestParam String vendorId) {

        VendorOnboardingProgressResponse response = vendorOnboardingService.getOnboardingProgress(vendorId);

        return ResponseEntity.ok(response);
    }
}