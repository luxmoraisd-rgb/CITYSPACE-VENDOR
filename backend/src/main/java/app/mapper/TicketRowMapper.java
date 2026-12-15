
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Ticket;

@Component
public class TicketRowMapper implements RowMapper<Ticket> {

    @Override
    public Ticket mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Ticket ticket = new Ticket();

        ticket.setTicketId(rs.getString("ticket_id"));
        ticket.setVendorId(rs.getString("id"));
        ticket.setTitle(rs.getString("title"));
        ticket.setDescription(rs.getString("description"));
        ticket.setPriority(rs.getString("priority"));
        ticket.setAttachment(rs.getString("attachment"));
        ticket.setStatus(rs.getString("status"));

        ticket.setCreatedBy(rs.getString("created_by"));
        ticket.setUpdatedBy(rs.getString("updated_by"));

        Timestamp createdAt = rs.getTimestamp("created_at");

        if (createdAt != null) {
            ticket.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");

        if (updatedAt != null) {
            ticket.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return ticket;
    }
}
