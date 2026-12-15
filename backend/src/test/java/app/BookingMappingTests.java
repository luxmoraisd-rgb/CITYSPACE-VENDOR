package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import app.controller.ActivityBookingController;
import app.dto.ActivityBookingResponse;
import app.dto.ActivityOverviewResponse;
import app.entity.Booking;
import app.exception.GlobalExceptionHandler;
import app.mapper.ActivityBookingMapper;
import app.mapper.ActivityOverviewMapper;
import app.mapper.BookingRowMapper;
import app.service.ActivityBookingService;

class BookingMappingTests {

    private static ResultSet mockResultSet(Map<String, Object> columns) throws Exception {
        ResultSet rs = mock(ResultSet.class);
        ResultSetMetaData meta = mock(ResultSetMetaData.class);
        List<String> keys = List.copyOf(columns.keySet());
        when(rs.getMetaData()).thenReturn(meta);
        when(meta.getColumnCount()).thenReturn(keys.size());
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            Object val = columns.get(key);
            when(meta.getColumnLabel(i + 1)).thenReturn(key);
            if (val instanceof String s) {
                when(rs.getString(key)).thenReturn(s);
                when(rs.getObject(key)).thenReturn(s);
            } else if (val instanceof Integer n) {
                when(rs.getInt(key)).thenReturn(n);
                when(rs.getObject(key)).thenReturn(n);
            } else if (val instanceof BigDecimal bd) {
                when(rs.getBigDecimal(key)).thenReturn(bd);
                when(rs.getObject(key)).thenReturn(bd);
            } else if (val instanceof Timestamp ts) {
                when(rs.getTimestamp(key)).thenReturn(ts);
                when(rs.getObject(key)).thenReturn(ts);
            } else if (val instanceof Date d) {
                when(rs.getDate(key)).thenReturn(d);
                when(rs.getObject(key)).thenReturn(d);
            }
        }
        return rs;
    }

    @Test
    void bookingRowMapperBuildsRichDiningDetails() throws Exception {
        Map<String, Object> cols = new java.util.LinkedHashMap<>();
        cols.put("booking_id", "CSBK003");
        cols.put("user_id", "4");
        cols.put("id", "DIN_CSVEN005");
        cols.put("vendor_id", "CSVEN005");
        cols.put("booking_date", "2026-12-08");
        cols.put("slot_id", "CSTS016");
        cols.put("number_of_guests", 2);
        cols.put("total_amount", new BigDecimal("100.00"));
        cols.put("attendee_name", "lavanya");
        cols.put("attendee_email", "lavu6385@gmail.com");
        cols.put("attendee_phone", "8667850062");
        cols.put("booking_status", "CONFIRMED");
        cols.put("created_at", Timestamp.valueOf(LocalDateTime.of(2026, 12, 7, 23, 40, 8)));
        cols.put("restaurant_name", "Feel laban");
        cols.put("restaurant_location", "Chennai, Chennai");
        cols.put("table_number", "2");
        cols.put("zone_name", "Non-AC Dining");
        cols.put("table_allocation_summary", "Table 2 (Non-AC Dining)");
        cols.put("slot_date", "2026-12-08");
        cols.put("slot_start_time", "14:30");
        cols.put("slot_end_time", "15:30");
        cols.put("payment_method", "RAZORPAY");
        cols.put("promo_code", "DINE10");
        cols.put("special_requests", "Window seat");

        Booking mapped = new BookingRowMapper().mapRow(mockResultSet(cols), 0);
        assertNotNull(mapped);
        assertEquals("CSBK003", mapped.getBookingId());
        assertEquals("lavanya", mapped.getCustomerName());
        assertEquals("02:30 PM - 03:30 PM", mapped.getSlotTiming());
        assertEquals(
                "Table 2 (Non-AC Dining) | 2 guests | 02:30 PM - 03:30 PM | RAZORPAY | Promo: DINE10 | Request: Window seat",
                mapped.getBookingDetails());
    }

    @Test
    void activityBookingMapperFormatsPlayStyleDetails() throws Exception {
        Map<String, Object> cols = new java.util.LinkedHashMap<>();
        cols.put("booking_id", "ACTBK-CDDA6CE9");
        cols.put("customer_name", "Lavu");
        cols.put("customer_phone", "8667850062");
        cols.put("customer_email", "lavu@gmail.com");
        cols.put("activity_id", "CSACT001");
        cols.put("activity_name", "dimplings");
        cols.put("venue", "atlas");
        cols.put("location", "Koyambedu, Chennai, Tamil Nadu");
        cols.put("booking_date", "2026-12-07");
        cols.put("slot_date", "2026-12-07");
        cols.put("slot_start_time", "11:00 AM");
        cols.put("slot_end_time", "12:30 PM");
        cols.put("participants", 1);
        cols.put("ticket_tier", "Premium");
        cols.put("amount", new BigDecimal("5450.00"));
        cols.put("payment_method", "RAZORPAY");
        cols.put("status", "CONFIRMED");
        cols.put("booked_at", Timestamp.valueOf(LocalDateTime.of(2026, 12, 8, 0, 46, 45)));

        ActivityBookingResponse mapped = new ActivityBookingMapper().mapRow(mockResultSet(cols), 0);
        assertNotNull(mapped);
        assertEquals("ACTBK-CDDA6CE9", mapped.getBookingId());
        assertEquals(LocalDate.of(2026, 12, 7), mapped.getBookingDate());
        assertEquals(
                "dimplings | 1 Ticket • Premium | 11:00 AM - 12:30 PM | RAZORPAY",
                mapped.getBookingDetails());
    }

    @Test
    void activityOverviewMapperHandlesStringDurationAndNullMaxParticipants() throws Exception {
        Map<String, Object> cols = new java.util.LinkedHashMap<>();
        cols.put("total_bookings", 5);
        cols.put("duration", "5");
        cols.put("max_participants", null);
        cols.put("activity_type", "Adventure & Outdoor");

        ActivityOverviewResponse mapped = new ActivityOverviewMapper()
                .mapOverview(mockResultSet(cols), Map.of("Monday", 1));
        assertEquals(5, mapped.getTotalBookings());
        assertEquals(5, mapped.getActivityDuration());
        assertEquals(0, mapped.getMaxParticipants());
        assertEquals("Adventure & Outdoor", mapped.getActivityType());
    }

    @Test
    void activityBookingControllerSupportsVendorEndpoint() throws Exception {
        ActivityBookingService service = mock(ActivityBookingService.class);
        ActivityBookingResponse item = new ActivityBookingResponse();
        item.setBookingId("ACTBK-CDDA6CE9");
        item.setCustomerName("Lavu");
        item.setBookingDetails("dimplings | 1 Ticket • Premium | 11:00 AM - 12:30 PM | RAZORPAY");
        when(service.getBookingsByVendorId("CSVEN005")).thenReturn(List.of(item));

        ActivityBookingController controller = new ActivityBookingController(service);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/activities/bookings/vendor/CSVEN005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingId").value("ACTBK-CDDA6CE9"))
                .andExpect(jsonPath("$[0].bookingDetails")
                        .value("dimplings | 1 Ticket • Premium | 11:00 AM - 12:30 PM | RAZORPAY"));
    }
}
