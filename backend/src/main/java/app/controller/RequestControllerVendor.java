
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.RequestDto;
import app.service.RequestServiceVendor;

@RestController
@RequestMapping("/api/vendor/request")
public class RequestControllerVendor {

    private final RequestServiceVendor requestService;

    public RequestControllerVendor(
            RequestServiceVendor requestService) {
        this.requestService = requestService;
    }

    @GetMapping("/list")
    public ResponseEntity<List<RequestDto>> getRequestList(
            @RequestParam String vendorId) {

        return ResponseEntity.ok(
                requestService.getRequestsByVendor(vendorId)
        );
    }
}
