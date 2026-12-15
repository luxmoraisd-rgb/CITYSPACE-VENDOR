package app.controller;

import app.dto.PlayDashboardOverviewRequest;
import app.dto.PlayDashboardOverviewResponse;
import app.service.PlayDashboardOverviewService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/play/dashboard")
public class PlayDashboardOverviewController {

    private final PlayDashboardOverviewService service;

    public PlayDashboardOverviewController(
            PlayDashboardOverviewService service) {
        this.service = service;
    }

    @PostMapping("/overview")
    public ResponseEntity<PlayDashboardOverviewResponse> getOverview(
            @Valid @RequestBody PlayDashboardOverviewRequest request) {

        return ResponseEntity.ok(service.getOverview(request));
    }
}