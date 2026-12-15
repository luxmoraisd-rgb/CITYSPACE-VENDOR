
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.RequestDto;

@Component
public class RequestRowMapper implements RowMapper<RequestDto> {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    @Override
    public RequestDto mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        RequestDto dto = new RequestDto();

        dto.setRequestId(rs.getString("request_id"));

        dto.setUserId(rs.getString("user_id"));
        dto.setCustomerName(rs.getString("customer_name"));

        dto.setEventId(rs.getString("event_id"));
        dto.setEventName(rs.getString("event_name"));
        dto.setEventImage(rs.getString("event_image"));
        dto.setEventLocation(rs.getString("event_location"));

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setVendorName(rs.getString("vendor_name"));

        dto.setCategoryId(rs.getString("category_id"));
        dto.setCategoryName(rs.getString("category_name"));

        dto.setStatus(rs.getString("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {

            LocalDateTime createdAt = timestamp.toLocalDateTime();

            String relativeTime = getRelativeTime(createdAt);

            String formattedDate = createdAt.format(DATE_FORMATTER);

            dto.setCreatedAt(relativeTime + " " + formattedDate);
        }

        return dto;
    }

    private String getRelativeTime(LocalDateTime createdAt) {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt.isAfter(now)) {

            long minutes = ChronoUnit.MINUTES.between(now, createdAt);

            if (minutes < 1) {
                return "in a moment";
            }

            if (minutes < 60) {
                return "in " + minutes + " minutes";
            }

            long hours = ChronoUnit.HOURS.between(now, createdAt);

            if (hours < 24) {
                return "in " + hours + " hours";
            }

            long days = ChronoUnit.DAYS.between(now, createdAt);

            return "in " + days + " days";
        }

        long minutes = ChronoUnit.MINUTES.between(createdAt, now);

        if (minutes < 1) {
            return "just now";
        }

        if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        }

        long hours = ChronoUnit.HOURS.between(createdAt, now);

        if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        }

        long days = ChronoUnit.DAYS.between(createdAt, now);

        if (days < 30) {
            return days + (days == 1 ? " day ago" : " days ago");
        }

        long months = ChronoUnit.MONTHS.between(createdAt, now);

        if (months < 12) {
            return months + (months == 1 ? " month ago" : " months ago");
        }

        long years = ChronoUnit.YEARS.between(createdAt, now);

        return years + (years == 1 ? " year ago" : " years ago");
    }
}
