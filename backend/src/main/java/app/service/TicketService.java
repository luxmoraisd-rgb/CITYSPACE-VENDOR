package app.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.dto.TicketRequestDto;
import app.dto.TicketResponseDto;
import app.entity.Ticket;

public interface TicketService {

    TicketResponseDto registerTicket(
            TicketRequestDto request,
            List<MultipartFile> attachments
    );

    List<Ticket> getTicketList(String vendorId);

    Ticket getTicketById(String ticketId, String vendorId);
}