package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.VendorPaymentNotificationPreferenceDto;
import app.service.VendorPaymentNotificationPreferenceService;

@RestController
@RequestMapping("/api/vendor/payment-notification-preferences")
public class VendorPaymentNotificationPreferenceController {

    private final VendorPaymentNotificationPreferenceService paymentService;

    public VendorPaymentNotificationPreferenceController(
            VendorPaymentNotificationPreferenceService paymentService) {
        this.paymentService = paymentService;
    }

    // GET: Fetch payment notification preferences
    @GetMapping
    public ResponseEntity<VendorPaymentNotificationPreferenceDto>
            getPaymentNotificationPreferences(
                    @RequestParam("vendorId") String vendorId) {

        VendorPaymentNotificationPreferenceDto response =
                paymentService.getPaymentNotificationPreferences(vendorId);

        return ResponseEntity.ok(response);
    }

    // PUT: Update payment notification preferences
    @PutMapping
    public ResponseEntity<String> updatePaymentNotificationPreferences(
            @RequestBody VendorPaymentNotificationPreferenceDto dto) {

        boolean updated =
                paymentService.updatePaymentNotificationPreferences(dto);

        if (!updated) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vendor not found or payment notification preferences not updated");
        }

        return ResponseEntity.ok(
                "Payment notification preferences updated successfully");
    }
}
