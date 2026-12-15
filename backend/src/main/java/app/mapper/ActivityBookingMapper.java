
package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityBookingResponse;

@Component
public class ActivityBookingMapper
        implements RowMapper<ActivityBookingResponse> {

    @Override
    public ActivityBookingResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityBookingResponse response =
                new ActivityBookingResponse();

        response.setBookingId(getStringIfPresent(rs, "booking_id"));
        response.setCustomerName(getStringIfPresent(rs, "customer_name"));
        response.setCustomerPhone(getStringIfPresent(rs, "customer_phone"));
        response.setCustomerEmail(getStringIfPresent(rs, "customer_email"));
        response.setActivityId(getStringIfPresent(rs, "activity_id"));
        response.setActivityName(getStringIfPresent(rs, "activity_name"));
        response.setVenue(getStringIfPresent(rs, "venue"));
        response.setLocation(getStringIfPresent(rs, "location"));

        response.setBookingDate(getLocalDateIfPresent(rs, "booking_date"));
        response.setSlotDate(getLocalDateIfPresent(rs, "slot_date"));

        String startTime = getStringIfPresent(rs, "slot_start_time");
        String endTime = getStringIfPresent(rs, "slot_end_time");
        String slotTiming = buildRange(startTime, endTime);
        response.setSlotTiming(slotTiming);

        Integer participants = getIntegerIfPresent(rs, "participants");
        response.setParticipants(participants);

        String ticketTier = getStringIfPresent(rs, "ticket_tier");
        response.setTicketTier(ticketTier);

        if (hasColumn(rs, "amount")) {
            response.setAmount(rs.getBigDecimal("amount"));
        }

        String paymentMethod = getStringIfPresent(rs, "payment_method");
        response.setPaymentMethod(paymentMethod);

        String promoCode = getStringIfPresent(rs, "promo_code");
        response.setPromoCode(promoCode);

        String specialRequests = getStringIfPresent(rs, "special_requests");
        response.setSpecialRequests(specialRequests);

        if (hasColumn(rs, "booked_at")) {
            Timestamp bookedAt = rs.getTimestamp("booked_at");
            if (bookedAt != null) {
                response.setBookedAt(bookedAt.toLocalDateTime());
            }
        }

        response.setStatus(getStringIfPresent(rs, "status"));
        response.setBookingDetails(buildBookingDetails(
                response.getActivityName(),
                participants,
                ticketTier,
                slotTiming,
                paymentMethod,
                promoCode
        ));

        return response;
    }

    private static String buildBookingDetails(
            String activityName,
            Integer participants,
            String ticketTier,
            String slotTiming,
            String paymentMethod,
            String promoCode) {
        List<String> parts = new ArrayList<>();
        if (isNonBlank(activityName)) {
            parts.add(activityName.trim());
        }

        String ticketPart = null;
        if (participants != null && participants > 0) {
            ticketPart = participants + (participants == 1 ? " Ticket" : " Tickets");
        }
        if (isNonBlank(ticketTier)) {
            ticketPart = ticketPart != null
                    ? ticketPart + " • " + ticketTier.trim()
                    : ticketTier.trim();
        }
        if (isNonBlank(ticketPart)) {
            parts.add(ticketPart);
        }

        if (isNonBlank(slotTiming)) {
            parts.add(slotTiming);
        }

        if (isNonBlank(paymentMethod)) {
            parts.add(paymentMethod.trim());
        }

        if (isNonBlank(promoCode)) {
            parts.add("Promo: " + promoCode.trim());
        }

        return String.join(" | ", parts);
    }

    private static String buildRange(String start, String end) {
        if (isNonBlank(start) && isNonBlank(end)) {
            return start.trim() + " - " + end.trim();
        }
        if (isNonBlank(start)) {
            return start.trim();
        }
        if (isNonBlank(end)) {
            return end.trim();
        }
        return null;
    }

    private static boolean isNonBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        for (int i = 1; i <= count; i++) {
            if (columnName.equalsIgnoreCase(meta.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }

    private static String getStringIfPresent(ResultSet rs, String columnName) throws SQLException {
        return hasColumn(rs, columnName) ? rs.getString(columnName) : null;
    }

    private static Integer getIntegerIfPresent(ResultSet rs, String columnName) throws SQLException {
        if (!hasColumn(rs, columnName)) {
            return null;
        }
        Object val = rs.getObject(columnName);
        if (val == null) {
            return null;
        }
        if (val instanceof Number num) {
            return num.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(val).trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static LocalDate getLocalDateIfPresent(ResultSet rs, String columnName) throws SQLException {
        if (!hasColumn(rs, columnName)) {
            return null;
        }
        String raw = rs.getString(columnName);
        if (!isNonBlank(raw)) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.length() >= 10) {
            try {
                return LocalDate.parse(trimmed.substring(0, 10));
            } catch (Exception ignored) {
            }
        }
        java.sql.Date sqlDate = rs.getDate(columnName);
        return sqlDate != null ? sqlDate.toLocalDate() : null;
    }
}
