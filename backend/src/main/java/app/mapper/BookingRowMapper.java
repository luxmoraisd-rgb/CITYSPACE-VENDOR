
package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Booking;

@Component
public class BookingRowMapper implements RowMapper<Booking> {

    private static final DateTimeFormatter TIME_12H =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    @Override
    public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {

        Booking booking = new Booking();

        booking.setBookingId(getStringIfPresent(rs, "booking_id"));
        booking.setUserId(getStringIfPresent(rs, "user_id"));
        booking.setId(getStringIfPresent(rs, "id"));
        booking.setVendorId(getStringIfPresent(rs, "vendor_id"));

        booking.setBookingDate(getStringIfPresent(rs, "booking_date"));
        booking.setSlotId(getStringIfPresent(rs, "slot_id"));
        booking.setNumberOfGuests(hasColumn(rs, "number_of_guests") ? rs.getInt("number_of_guests") : 0);

        if (hasColumn(rs, "total_amount")) {
            booking.setTotalAmount(rs.getBigDecimal("total_amount"));
        }
        booking.setAttendeeName(getStringIfPresent(rs, "attendee_name"));
        booking.setAttendeeEmail(getStringIfPresent(rs, "attendee_email"));
        booking.setAttendeePhone(getStringIfPresent(rs, "attendee_phone"));
        booking.setBookingStatus(getStringIfPresent(rs, "booking_status"));

        if (hasColumn(rs, "created_at")) {
            Timestamp createdAt = rs.getTimestamp("created_at");
            booking.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        }
        booking.setCreatedBy(getStringIfPresent(rs, "created_by"));

        if (hasColumn(rs, "updated_at")) {
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            booking.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);
        }
        booking.setUpdatedBy(getStringIfPresent(rs, "updated_by"));

        String customerName = firstNonBlank(
                getStringIfPresent(rs, "customer_name"),
                booking.getAttendeeName()
        );
        String customerPhone = firstNonBlank(
                getStringIfPresent(rs, "customer_phone"),
                booking.getAttendeePhone()
        );
        String customerEmail = firstNonBlank(
                getStringIfPresent(rs, "customer_email"),
                booking.getAttendeeEmail()
        );
        booking.setCustomerName(customerName);
        booking.setCustomerPhone(customerPhone);
        booking.setCustomerEmail(customerEmail);

        booking.setRestaurantName(getStringIfPresent(rs, "restaurant_name"));
        booking.setRestaurantLocation(getStringIfPresent(rs, "restaurant_location"));
        booking.setTableNumber(getStringIfPresent(rs, "table_number"));
        booking.setZoneName(getStringIfPresent(rs, "zone_name"));
        booking.setTableAllocationSummary(getStringIfPresent(rs, "table_allocation_summary"));
        booking.setAllocationStatus(getStringIfPresent(rs, "allocation_status"));

        booking.setSlotDate(getStringIfPresent(rs, "slot_date"));
        String startFormatted = formatTime12h(getStringIfPresent(rs, "slot_start_time"));
        String endFormatted = formatTime12h(getStringIfPresent(rs, "slot_end_time"));
        booking.setSlotStartTime(startFormatted);
        booking.setSlotEndTime(endFormatted);
        booking.setSlotTiming(buildRange(startFormatted, endFormatted));

        booking.setPaymentMethod(getStringIfPresent(rs, "payment_method"));
        booking.setPaymentApp(getStringIfPresent(rs, "payment_app"));
        booking.setPaymentType(getStringIfPresent(rs, "payment_type"));
        booking.setPaymentStatus(getStringIfPresent(rs, "payment_status"));
        booking.setRazorpayPaymentId(getStringIfPresent(rs, "razorpay_payment_id"));
        booking.setPromoCode(getStringIfPresent(rs, "promo_code"));
        booking.setSpecialRequests(getStringIfPresent(rs, "special_requests"));
        booking.setUpiId(getStringIfPresent(rs, "upi_id"));

        booking.setBookingDetails(buildBookingDetails(booking));

        return booking;
    }

    private static String buildBookingDetails(Booking booking) {
        List<String> parts = new ArrayList<>();

        String tableSummary = booking.getTableAllocationSummary();
        if (!isNonBlank(tableSummary) && isNonBlank(booking.getTableNumber())) {
            tableSummary = "Table " + booking.getTableNumber().trim();
            if (isNonBlank(booking.getZoneName())) {
                tableSummary += " (" + booking.getZoneName().trim() + ")";
            }
        }
        if (isNonBlank(tableSummary)) {
            parts.add(tableSummary.trim());
        }

        if (booking.getNumberOfGuests() > 0) {
            parts.add(booking.getNumberOfGuests()
                    + (booking.getNumberOfGuests() == 1 ? " guest" : " guests"));
        }

        if (isNonBlank(booking.getSlotTiming())) {
            parts.add(booking.getSlotTiming().trim());
        }

        String paymentLabel = firstNonBlank(
                booking.getPaymentApp(),
                booking.getPaymentMethod(),
                booking.getPaymentType()
        );
        if (isNonBlank(paymentLabel)) {
            parts.add(paymentLabel.trim());
        }

        if (isNonBlank(booking.getPromoCode())) {
            parts.add("Promo: " + booking.getPromoCode().trim());
        }

        if (isNonBlank(booking.getSpecialRequests())) {
            parts.add("Request: " + booking.getSpecialRequests().trim());
        }

        return parts.isEmpty() ? null : String.join(" | ", parts);
    }

    private static String formatTime12h(String raw) {
        if (!isNonBlank(raw)) {
            return null;
        }
        String trimmed = raw.trim();
        try {
            if (trimmed.matches("^\\d{1,2}:\\d{2}(:\\d{2})?$")) {
                String normalized = trimmed.length() == 4 ? "0" + trimmed : trimmed;
                LocalTime time = LocalTime.parse(normalized);
                return time.format(TIME_12H);
            }
        } catch (Exception ignored) {
        }
        return trimmed;
    }

    private static String buildRange(String start, String end) {
        if (isNonBlank(start) && isNonBlank(end)) {
            return start + " - " + end;
        }
        if (isNonBlank(start)) {
            return start;
        }
        if (isNonBlank(end)) {
            return end;
        }
        return null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (isNonBlank(value)) {
                return value.trim();
            }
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
}
