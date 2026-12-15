package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.VendorComplaintRequestDto;
import app.dto.VendorComplaintResponseDto;
import app.service.VendorComplaintService;

@RestController
@RequestMapping("/api/vendor")
public class VendorComplaintController {

    private final VendorComplaintService complaintService;

    public VendorComplaintController(
            VendorComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // POST /api/vendor/complaint/register
    @PostMapping("/complaint/register")
    public ResponseEntity<VendorComplaintResponseDto> registerComplaint(
            @RequestBody VendorComplaintRequestDto request) {

        VendorComplaintResponseDto response =
                complaintService.registerComplaint(request);

        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED);
    }
}