package app.dao;

import java.util.List;

import app.entity.Ticket;

public interface TicketDao {

    int registerTicket(Ticket ticket);

    int getTicketCount(String prefix);

    boolean existsDuplicateTicket(String vendorId, String title, String description);

    List<Ticket> getTicketList(String vendorId);

    Ticket getTicketById(String ticketId, String vendorId);
}