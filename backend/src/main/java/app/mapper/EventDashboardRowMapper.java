package app.mapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import app.entity.*;
import app.dto.*;

@Component
public class EventDashboardRowMapper {
    @Autowired
    private ObjectMapper objectMapper;

    public RowMapper<EventArtist> eventArtistMapper() {
        return (rs, rowNum) -> {
            EventArtist value = new EventArtist();

            value.setId(rs.getObject("id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setArtistName(rs.getString("artist_name"));

            value.setArtistBio(rs.getString("artist_bio"));

            value.setArtistImage(rs.getString("artist_image"));

            value.setHighlights(rs.getString("highlights"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    private static final DateTimeFormatter TIME_12H =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private static final DateTimeFormatter[] TIME_PARSERS = {
            DateTimeFormatter.ISO_LOCAL_TIME,
            DateTimeFormatter.ofPattern("H:mm"),
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    };

    private static boolean hasColumn(ResultSet rs, String columnName) {
        try {
            ResultSetMetaData meta = rs.getMetaData();
            int count = meta.getColumnCount();
            for (int i = 1; i <= count; i++) {
                if (columnName.equalsIgnoreCase(meta.getColumnLabel(i))) {
                    return true;
                }
            }
        } catch (SQLException ignored) {
        }
        return false;
    }

    private static String getStringIfPresent(ResultSet rs, String columnName) throws SQLException {
        return hasColumn(rs, columnName) ? rs.getString(columnName) : null;
    }

    private static Integer getIntegerIfPresent(ResultSet rs, String columnName) throws SQLException {
        return hasColumn(rs, columnName) ? rs.getObject(columnName, Integer.class) : null;
    }

    private static BigDecimal getBigDecimalIfPresent(ResultSet rs, String columnName) throws SQLException {
        return hasColumn(rs, columnName) ? rs.getBigDecimal(columnName) : null;
    }

    private static LocalDateTime getLocalDateTimeIfPresent(ResultSet rs, String columnName) throws SQLException {
        if (!hasColumn(rs, columnName)) {
            return null;
        }
        Timestamp ts = rs.getTimestamp(columnName);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    private static String formatSlotTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String clean = raw.trim().toUpperCase(Locale.ENGLISH);
        for (DateTimeFormatter parser : TIME_PARSERS) {
            try {
                return LocalTime.parse(clean, parser).format(TIME_12H);
            } catch (DateTimeParseException ignored) {
            }
        }
        return raw.trim();
    }

    private static String buildSlotTiming(String startTime, String endTime) {
        String start = formatSlotTime(startTime);
        String end = formatSlotTime(endTime);
        if (start != null && !start.isBlank() && end != null && !end.isBlank()) {
            return start + " - " + end;
        }
        return (start != null && !start.isBlank()) ? start : ((end != null && !end.isBlank()) ? end : null);
    }

    public RowMapper<EventBooking> eventBookingMapper() {
        return (rs, rowNum) -> {
            EventBooking value = new EventBooking();

            value.setBookingId(getStringIfPresent(rs, "booking_id"));

            value.setUserId(getStringIfPresent(rs, "user_id"));

            value.setVendorId(getStringIfPresent(rs, "vendor_id"));

            value.setEventId(getStringIfPresent(rs, "event_id"));

            value.setBookingDate(getStringIfPresent(rs, "booking_date"));

            value.setNumberOfTickets(getIntegerIfPresent(rs, "number_of_tickets"));

            value.setAmount(getBigDecimalIfPresent(rs, "amount"));

            value.setStatus(getStringIfPresent(rs, "status"));

            value.setSlotId(getStringIfPresent(rs, "slot_id"));

            value.setTicketCategoryId(getStringIfPresent(rs, "ticket_category_id"));

            value.setTicketTier(getStringIfPresent(rs, "ticket_tier"));

            value.setTicketPrice(getBigDecimalIfPresent(rs, "ticket_price"));

            LocalDateTime createdAt = getLocalDateTimeIfPresent(rs, "created_at");
            value.setCreatedAt(createdAt);

            LocalDateTime updatedAt = getLocalDateTimeIfPresent(rs, "updated_at");
            value.setUpdatedAt(updatedAt);

            value.setCustomerName(getStringIfPresent(rs, "customer_name"));

            value.setCustomerPhone(getStringIfPresent(rs, "customer_phone"));

            value.setCustomerEmail(getStringIfPresent(rs, "customer_email"));

            value.setEventName(getStringIfPresent(rs, "event_name"));

            value.setEventDate(getStringIfPresent(rs, "event_date"));

            value.setSlotDate(getStringIfPresent(rs, "slot_date"));

            value.setSlotTiming(buildSlotTiming(
                    getStringIfPresent(rs, "slot_start_time"),
                    getStringIfPresent(rs, "slot_end_time")));

            value.setVenue(getStringIfPresent(rs, "venue"));

            value.setLocation(getStringIfPresent(rs, "location"));

            value.setPaymentMethod(getStringIfPresent(rs, "payment_method"));

            value.setPromoCode(getStringIfPresent(rs, "promo_code"));

            value.setSpecialRequests(getStringIfPresent(rs, "special_requests"));

            LocalDateTime bookedAt = getLocalDateTimeIfPresent(rs, "booked_at");
            value.setBookedAt(bookedAt != null ? bookedAt : (createdAt != null ? createdAt : updatedAt));

            return value;

        };

    }

    public RowMapper<EventGuidelines> eventGuidelinesMapper() {
        return (rs, rowNum) -> {
            EventGuidelines value = new EventGuidelines();

            value.setGuidelineId(rs.getObject("guideline_id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setInclusions(rs.getString("inclusions"));

            value.setGuidelines(rs.getString("guidelines"));

            value.setCancellationPolicy(rs.getString("cancellation_policy"));

            value.setFaqs(rs.getString("faqs"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<EventOffer> eventOfferMapper() {
        return (rs, rowNum) -> {
            EventOffer value = new EventOffer();

            value.setOfferId(rs.getString("offer_id"));

            value.setEventId(rs.getString("event_id"));

            value.setOfferTitle(rs.getString("offer_title"));

            value.setDescription(rs.getString("description"));

            value.setStartDate(rs.getObject("start_date", LocalDate.class));

            value.setEndDate(rs.getObject("end_date", LocalDate.class));

            value.setSlotsLeft(rs.getObject("slots_left", Integer.class));

            value.setBookingRequired(rs.getObject("booking_required", Boolean.class));

            value.setStatus(rs.getString("status"));

            value.setEventName(rs.getString("event_name"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<EventPhoto> eventPhotoMapper() {
        return (rs, rowNum) -> {
            EventPhoto value = new EventPhoto();

            value.setPhotoId(rs.getObject("photo_id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setPhotoName(rs.getString("photo_name"));

            value.setPhotoPath(rs.getString("photo_path"));

            value.setFileType(rs.getString("file_type"));

            value.setFileSize(rs.getObject("file_size", Long.class));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<Event> eventMapper() {
        return (rs, rowNum) -> {
            Event value = new Event();

            value.setId(rs.getString("id"));

            value.setVendorId(rs.getString("vendor_id"));

            value.setUserId(rs.getString("user_id"));

            value.setEventName(rs.getString("event_name"));

            value.setEventDate(rs.getString("event_date"));

            value.setEventLocation(rs.getString("event_location"));

            value.setEventDescription(rs.getString("event_description"));

            String eventImages = rs.getString("event_images");
            try {
                value.setEventImages(eventImages == null
                        ? new ArrayList<>()
                        : objectMapper.readValue(eventImages, new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException exception) {
                throw new SQLException("Unable to read event image list", exception);
            }

            value.setEventTime(rs.getString("event_time"));

            value.setEventStatus(rs.getString("event_status"));

            value.setMostVisited(rs.getObject("most_visited", Long.class));

            value.setEventPrice(rs.getBigDecimal("event_price"));

            value.setLatitude(rs.getObject("latitude", Double.class));

            value.setPhoneNo(rs.getString("phone_no"));

            value.setLongitude(rs.getObject("longitude", Double.class));

            value.setCategoryId(rs.getString("category_id"));

            value.setCategoryName(rs.getString("category_name"));

            value.setSubcategoryId(rs.getString("subcategory_id"));

            value.setSubcategoryName(rs.getString("subcategory_name"));

            value.setRating(rs.getObject("rating", Double.class));

            value.setArtistName(rs.getString("artist_name"));

            value.setArtistBio(rs.getString("artist_bio"));

            value.setArtistImage(rs.getString("artist_image"));

            value.setArtistHighlights(rs.getString("artist_highlights"));

            value.setVipMultiplier(rs.getObject("vip_multiplier", Double.class));

            value.setPremiumMultiplier(rs.getObject("premium_multiplier", Double.class));

            value.setDurationMinutes(rs.getObject("duration_minutes", Integer.class));

            value.setAgeLimit(rs.getObject("age_limit", Integer.class));

            value.setOrganizer(rs.getString("organizer"));

            value.setVenueName(rs.getString("venue_name"));

            value.setAddress(rs.getString("address"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setCreatedBy(rs.getString("created_by"));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            value.setUpdatedBy(rs.getString("updated_by"));

            return value;

        };

    }

    public RowMapper<EventSettingsDto> eventSettingsDtoMapper() {
        return (rs, rowNum) -> {
            EventSettingsDto value = new EventSettingsDto();

            value.setVendorId(rs.getString("vendor_id"));

            value.setVendorName(rs.getString("vendor_name"));

            value.setBusinessName(rs.getString("business_name"));

            value.setVendorEmail(rs.getString("vendor_email"));

            value.setVendorContact(rs.getString("vendor_contact"));

            value.setBusinessLocation(rs.getString("business_location"));

            value.setOperatingHours(rs.getString("operating_hours"));

            value.setDashboardAccess(rs.getString("dashboard_access"));

            return value;

        };

    }

    public RowMapper<EventSlot> eventSlotMapper() {
        return (rs, rowNum) -> {
            EventSlot value = new EventSlot();

            value.setSlotId(rs.getString("slot_id"));

            value.setEventId(rs.getString("event_id"));

            value.setSlotDate(rs.getString("slot_date"));

            value.setSlotTime(rs.getString("slot_time"));

            value.setTotalCapacity(rs.getObject("total_capacity", Integer.class));

            value.setAvailableCapacity(rs.getObject("available_capacity", Integer.class));

            value.setStatus(rs.getString("status"));

            value.setEndTime(rs.getString("end_time"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            value.setEventName(rs.getString("event_name"));

            return value;

        };

    }

    public RowMapper<EventTicketCategory> eventTicketCategoryMapper() {
        return (rs, rowNum) -> {
            EventTicketCategory value = new EventTicketCategory();

            value.setTicketCategoryId(rs.getString("ticket_category_id"));

            value.setEventId(rs.getString("event_id"));

            value.setTier(rs.getString("tier"));

            value.setPrice(rs.getBigDecimal("price"));

            value.setCapacity(rs.getObject("capacity", Integer.class));

            value.setAvailableCapacity(rs.getObject("available_capacity", Integer.class));

            value.setPersonsPerTicket(rs.getObject("persons_per_ticket", Integer.class));

            value.setPerks(rs.getString("perks"));

            value.setStatus(rs.getString("status"));

            value.setEventName(rs.getString("event_name"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<WeeklyTicketSalesDto> weeklyTicketSalesDtoMapper() {
        return (rs, rowNum) -> {
            WeeklyTicketSalesDto value = new WeeklyTicketSalesDto();

            value.setBookingDate(rs.getString("booking_date"));

            value.setDay(rs.getString("day"));

            value.setTicketsSold(rs.getObject("tickets_sold", Long.class));

            return value;

        };

    }

}

