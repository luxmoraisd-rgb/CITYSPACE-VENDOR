
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;
import app.service.PlayBookingService;

@RestController
@RequestMapping("/api/play/bookings")
public class PlayBookingController {

    private final PlayBookingService service;

    public PlayBookingController(PlayBookingService service) {
        this.service = service;
    }

    @PostMapping("/list")
    public ResponseEntity<List<PlayBookingListResponse>> getBookings(
            @RequestBody PlayBookingListRequest request) {

        return ResponseEntity.ok(
                service.getBookings(request));
    }
}
