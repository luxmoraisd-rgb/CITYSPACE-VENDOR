
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.TicketDao;
import app.entity.Ticket;
import app.mapper.TicketRowMapper;

@Repository
public class TicketDaoImpl implements TicketDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TicketRowMapper ticketRowMapper;

    @Value("${vendor.ticket.register}")
    private String registerQuery;

    @Value("${vendor.ticket.getCountByPrefix}")
    private String countQuery;

    @Value("${vendor.ticket.existsDuplicate}")
    private String duplicateQuery;

    @Value("${vendor.ticket.getList}")
    private String listQuery;

    @Value("${vendor.ticket.getById}")
    private String getByIdQuery;

    @Override
    public int registerTicket(Ticket ticket) {

        return jdbcTemplate.update(
                registerQuery,
                ticket.getTicketId(),
                ticket.getVendorId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getAttachment(),
                ticket.getCreatedAt(),
                ticket.getCreatedBy(),
                ticket.getUpdatedAt(),
                ticket.getUpdatedBy(),
                ticket.getStatus());
    }

    @Override
    public int getTicketCount(String prefix) {

        Integer count = jdbcTemplate.queryForObject(
                countQuery,
                Integer.class,
                prefix + "%");

        return count == null ? 0 : count;
    }

    @Override
    public boolean existsDuplicateTicket(
            String vendorId,
            String title,
            String description) {

        Integer count = jdbcTemplate.queryForObject(
                duplicateQuery,
                Integer.class,
                vendorId,
                title,
                description);

        return count != null && count > 0;
    }

    @Override
    public List<Ticket> getTicketList(String vendorId) {

        return jdbcTemplate.query(
                listQuery,
                ticketRowMapper,
                vendorId);
    }

    @Override
    public Ticket getTicketById(
            String ticketId,
            String vendorId) {

        List<Ticket> tickets = jdbcTemplate.query(
                getByIdQuery,
                ticketRowMapper,
                ticketId,
                vendorId);

        return tickets.isEmpty() ? null : tickets.get(0);
    }
}
