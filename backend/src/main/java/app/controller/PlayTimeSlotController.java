package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.PlayTimeSlotRequest;
import app.dto.PlayTimeSlotResponse;
import app.service.PlayTimeSlotService;

@RestController
@RequestMapping("/api/play/time-slots")
public class PlayTimeSlotController {

    private final PlayTimeSlotService playTimeSlotService;

    public PlayTimeSlotController(PlayTimeSlotService playTimeSlotService) {
        this.playTimeSlotService = playTimeSlotService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addTimeSlot(
            @RequestBody PlayTimeSlotRequest request) {

        int result = playTimeSlotService.addTimeSlot(request);

        if (result > 0) {
            return ResponseEntity.ok("Time slot added successfully");
        }

        return ResponseEntity.badRequest().body("Unable to add time slot");
    }

    @PostMapping("/list")
    public ResponseEntity<List<PlayTimeSlotResponse>> getTimeSlots(
            @RequestBody PlayTimeSlotRequest request) {

        return ResponseEntity.ok(
                playTimeSlotService.getTimeSlots(
                        request.getVendorId(),
                        request.getCourtId()
                )
        );
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateTimeSlot(
            @RequestBody PlayTimeSlotRequest request) {

        int result = playTimeSlotService.updateTimeSlot(request);

        if (result > 0) {
            return ResponseEntity.ok("Time slot updated successfully");
        }

        return ResponseEntity.badRequest().body("Time slot not found");
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deleteTimeSlot(
            @RequestBody PlayTimeSlotRequest request) {

        int result = playTimeSlotService.deleteTimeSlot(
                request.getSlotId(),
                request.getVendorId()
        );

        if (result > 0) {
            return ResponseEntity.ok("Time slot deleted successfully");
        }

        return ResponseEntity.badRequest().body("Time slot not found");
    }
}