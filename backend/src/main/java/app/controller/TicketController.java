
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import app.dto.TicketRequestDto;
import app.dto.TicketResponseDto;
import app.entity.Ticket;
import app.service.TicketService;

@RestController
@RequestMapping("/api/vendor/help/ticket")
public class TicketController {

    private final TicketService TicketService;

    public TicketController(
            TicketService TicketService) {
        this.TicketService = TicketService;
    }

    // POST /api/vendor/help/ticket/register
    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<TicketResponseDto> registerTicket(

            @RequestPart("ticket")
            TicketRequestDto request,

            @RequestPart(value = "attachments", required = false)
            List<MultipartFile> attachments) {

        TicketResponseDto response =
                TicketService.registerTicket(request, attachments);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    // GET /api/vendor/help/ticket/list?vendorId=VEN500
    @GetMapping("/list")
    public ResponseEntity<List<Ticket>> getTicketList(
            @RequestParam String vendorId) {

        return ResponseEntity.ok(
                TicketService.getTicketList(vendorId));
    }

    // GET /api/vendor/help/ticket/{ticketId}?vendorId=VEN500
    @GetMapping("/{ticketId}")
    public ResponseEntity<Ticket> getTicketById(
            @PathVariable String ticketId,
            @RequestParam String vendorId) {

        Ticket ticket =
                TicketService.getTicketById(ticketId, vendorId);

        if (ticket == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ticket);
    }
}

