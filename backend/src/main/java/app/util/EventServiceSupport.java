package app.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.entity.Event;

public final class EventServiceSupport {

    private static final DateTimeFormatter[] TIME_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_TIME,
            DateTimeFormatter.ofPattern("H:mm"),
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    };

    private EventServiceSupport() {
    }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    public static String text(String value, String fieldName) {
        require(value != null && !value.isBlank(), fieldName + " is required");
        return value.trim();
    }

    public static <T> T found(T value) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
        }
        return value;
    }

    public static void changed(int rowsAffected) {
        if (rowsAffected <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Operation did not modify any record");
        }
    }

    public static <T> T copy(Object source, T target) {
        if (source == null || target == null) {
            return target;
        }
        BeanUtils.copyProperties(source, target);
        return target;
    }

    public static void vendor(EventSettingsDao settings, String vendorId, boolean write) {
        String cleanVendorId = text(vendorId, "vendorId");
        if (write && settings != null) {
            String vendorStatus = settings.findVendorStatus(cleanVendorId);
            if (vendorStatus != null && ("BLOCKED".equalsIgnoreCase(vendorStatus)
                    || "INACTIVE".equalsIgnoreCase(vendorStatus))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vendor account is not active");
            }
        }
    }

    public static Event lock(EventDao events, String vendorId, String eventId) {
        String cleanEventId = text(eventId, "eventId");
        return found(events.lockEvent(vendorId, cleanEventId));
    }

    public static LocalDate date(String rawDate) {
        String clean = text(rawDate, "date");
        try {
            return LocalDate.parse(clean);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date format (expected YYYY-MM-DD)");
        }
    }

    public static LocalTime time(String rawTime) {
        String clean = text(rawTime, "time").toUpperCase(Locale.ENGLISH);
        for (DateTimeFormatter formatter : TIME_FORMATTERS) {
            try {
                return LocalTime.parse(clean, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid time format");
    }

    public static void price(BigDecimal value) {
        require(value != null && value.compareTo(BigDecimal.ZERO) >= 0, "Valid price is required");
    }

    public static void capacity(Integer value) {
        require(value != null && value > 0, "Capacity must be positive");
    }

    public static String status(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return "ACTIVE";
        }
        return rawStatus.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
    }
}
