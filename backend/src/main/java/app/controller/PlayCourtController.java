package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.PlayCourtRequest;
import app.dto.PlayCourtResponse;
import app.service.PlayCourtService;

@RestController
@RequestMapping("/api/play/courts")
public class PlayCourtController {

    private final PlayCourtService playCourtService;

    public PlayCourtController(PlayCourtService playCourtService) {
        this.playCourtService = playCourtService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addCourt(
            @RequestBody PlayCourtRequest request) {

        int result = playCourtService.addCourt(request);

        if (result > 0) {
            return ResponseEntity.ok("Court added successfully");
        }

        return ResponseEntity.badRequest().body("Unable to add court");
    }

    @PostMapping("/list")
    public ResponseEntity<List<PlayCourtResponse>> getCourts(
            @RequestBody PlayCourtRequest request) {

        return ResponseEntity.ok(
                playCourtService.getCourts(request.getVendorId())
        );
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateCourt(
            @RequestBody PlayCourtRequest request) {

        int result = playCourtService.updateCourt(request);

        if (result > 0) {
            return ResponseEntity.ok("Court updated successfully");
        }

        return ResponseEntity.badRequest().body("Court not found");
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deleteCourt(
            @RequestBody PlayCourtRequest request) {

        int result = playCourtService.deleteCourt(
                request.getCourtId(),
                request.getVendorId()
        );

        if (result > 0) {
            return ResponseEntity.ok("Court deleted successfully");
        }

        return ResponseEntity.badRequest().body("Court not found");
    }
}