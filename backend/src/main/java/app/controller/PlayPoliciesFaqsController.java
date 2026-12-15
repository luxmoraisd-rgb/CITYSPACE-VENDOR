package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.PlayPoliciesFaqsRequest;
import app.dto.PlayPoliciesFaqsResponse;
import app.service.PlayPoliciesFaqsService;

@RestController
@RequestMapping("/api/play/policies-faqs")
public class PlayPoliciesFaqsController {

    private final PlayPoliciesFaqsService service;

    public PlayPoliciesFaqsController(PlayPoliciesFaqsService service) {
        this.service = service;
    }

    @PostMapping("/save")
    public ResponseEntity<String> savePolicies(
            @RequestBody PlayPoliciesFaqsRequest request) {

        int result = service.savePolicies(request);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Policies and FAQs saved successfully");
        }

        return ResponseEntity.badRequest()
                .body("Unable to save policies and FAQs");
    }

    @PostMapping("/details")
    public ResponseEntity<PlayPoliciesFaqsResponse> getPolicies(
            @RequestBody PlayPoliciesFaqsRequest request) {

        if (request.getVendorId() == null
                || request.getVendorId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        PlayPoliciesFaqsResponse response =
                service.getPolicies(request.getVendorId());

        if (response == null) {
            PlayPoliciesFaqsResponse empty = new PlayPoliciesFaqsResponse();
            empty.setVendorId(request.getVendorId());
            empty.setCancellationPolicy("");
            empty.setReschedulePolicy("");
            empty.setFaqs(java.util.List.of());
            return ResponseEntity.ok(empty);
        }

        return ResponseEntity.ok(response);
    }
}