
package app.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.google.gson.Gson;

import app.dao.TicketDao;
import app.dto.TicketRequestDto;
import app.dto.TicketResponseDto;
import app.entity.Ticket;
import app.service.TicketService;
import app.util.GoogleDriveImplementation;

@Service
public class TicketServiceimpl implements TicketService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final String TICKET_PREFIX = "CSHSTKT_VN";

    private final TicketDao ticketDao;
    private final GoogleDriveImplementation googleDriveImplementation;

    private final Gson gson = new Gson();

    public TicketServiceimpl(
            TicketDao ticketDao,
            GoogleDriveImplementation googleDriveImplementation) {

        this.ticketDao = ticketDao;
        this.googleDriveImplementation = googleDriveImplementation;
    }

    @Override
    public TicketResponseDto registerTicket(
            TicketRequestDto request,
            List<MultipartFile> attachments) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Ticket request is required");
        }

        String vendorId = request.getVendorId();

        if (vendorId == null || vendorId.isBlank()
                || !vendorId.trim().startsWith("VEN")) {
            throw new IllegalArgumentException(
                    "Valid Vendor ID is required");
        }

        if (request.getTitle() == null
                || request.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Title is required");
        }

        if (request.getDescription() == null
                || request.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Description is required");
        }

        String priority = request.getPriority();

        if (priority == null
                || !(priority.equalsIgnoreCase("HIGH")
                || priority.equalsIgnoreCase("MEDIUM")
                || priority.equalsIgnoreCase("LOW"))) {
            throw new IllegalArgumentException(
                    "Priority must be High, Medium, or Low");
        }

        vendorId = vendorId.trim();

        String title = request.getTitle().trim();
        String description = request.getDescription().trim();

        List<MultipartFile> validAttachments = new ArrayList<>();

        if (attachments != null) {

            for (MultipartFile attachment : attachments) {

                if (attachment == null || attachment.isEmpty()) {
                    continue;
                }

                if (attachment.getSize() > MAX_FILE_SIZE) {
                    throw new IllegalArgumentException(
                            "Each attachment must not exceed 5 MB");
                }

                if (attachment.getOriginalFilename() == null
                        || attachment.getOriginalFilename().isBlank()) {
                    throw new IllegalArgumentException(
                            "Attachment filename is required");
                }

                validAttachments.add(attachment);
            }
        }

        if (ticketDao.existsDuplicateTicket(
                vendorId,
                title,
                description)) {

            throw new IllegalArgumentException(
                    "You have already submitted this complaint");
        }

        int nextNumber =
                ticketDao.getTicketCount(TICKET_PREFIX) + 1;

        String ticketId = TICKET_PREFIX
                + String.format("%03d", nextNumber);

        LocalDateTime now = LocalDateTime.now();

        Ticket ticket = new Ticket();

        ticket.setTicketId(ticketId);
        ticket.setVendorId(vendorId);
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setPriority(priority.trim().toUpperCase());

        ticket.setCreatedAt(now);
        ticket.setCreatedBy(vendorId);

        // Set updated audit fields during ticket creation too.
        ticket.setUpdatedAt(now);
        ticket.setUpdatedBy(vendorId);

        ticket.setStatus("ACTIVE");

        if (!validAttachments.isEmpty()) {

            List<String> attachmentUrls =
                    googleDriveImplementation.uploadTicketAttachments(
                            vendorId,
                            validAttachments);

            ticket.setAttachment(gson.toJson(attachmentUrls));
        }

        int rowsInserted = ticketDao.registerTicket(ticket);

        if (rowsInserted != 1) {
            throw new IllegalStateException(
                    "Ticket could not be registered");
        }

        TicketResponseDto response = new TicketResponseDto();

        response.setMessage("Ticket submitted successfully");
        response.setTicketId(ticketId);
        response.setStatus(ticket.getStatus());

        return response;
    }

    @Override
    public List<Ticket> getTicketList(String vendorId) {

        if (vendorId == null || vendorId.isBlank()
                || !vendorId.trim().startsWith("VEN")) {
            throw new IllegalArgumentException(
                    "Valid Vendor ID is required");
        }

        return ticketDao.getTicketList(vendorId.trim());
    }

    @Override
    public Ticket getTicketById(
            String ticketId,
            String vendorId) {

        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket ID is required");
        }

        if (vendorId == null || vendorId.isBlank()
                || !vendorId.trim().startsWith("VEN")) {
            throw new IllegalArgumentException(
                    "Valid Vendor ID is required");
        }

        return ticketDao.getTicketById(
                ticketId.trim(),
                vendorId.trim());
    }
}
