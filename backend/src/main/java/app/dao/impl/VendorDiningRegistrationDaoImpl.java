package app.dao.impl;

import java.sql.Date;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorDiningRegistrationDao;
import app.entity.Booking;
import app.entity.BookingTableAllocation;
import app.entity.Event;
import app.entity.Offer;
import app.entity.RestaurantDetails;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;
import app.entity.Vendor;
import app.mapper.BookingRowMapper;
import app.mapper.BookingTableAllocationRowMapper;
import app.mapper.EventRowMapper;
import app.mapper.OfferRowMapper;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import app.mapper.RestaurantDetailsRowMapper;
import app.mapper.RestaurantTableRowMapper;
import app.mapper.TimeSlotRowMapper;
import app.mapper.VendorRowMapper;
import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class VendorDiningRegistrationDaoImpl implements VendorDiningRegistrationDao {
        @Autowired
        private JdbcTemplate jdbcTemplate;

        @Value("${diningOffer.getLatestOfferId}")
        private String getLatestOfferIdQuery;

        @Value("${diningOffer.insert}")
        private String insertOfferQuery;

        @Value("${diningOffer.checkEventOwnership}")
        private String checkEventOwnershipQuery;

        @Value("${diningOffer.getAll}")
        private String getAllOffersQuery;

        @Value("${diningOffer.getById}")
        private String getOfferByIdQuery;

        @Value("${diningOffer.update}")
        private String updateOfferQuery;

        @Value("${diningOffer.delete}")
        private String deleteOfferQuery;

        @Value("${restaurantDetails.getLatestDetailsId}")
        private String getLatestDetailsIdQuery;

        @Value("${restaurantDetails.getByVendorId}")
        private String getRestaurantDetailsQuery;

        @Value("${restaurantDetails.checkExists}")
        private String checkRestaurantDetailsExistsQuery;

        @Value("${restaurantDetails.insert}")
        private String insertRestaurantDetailsQuery;

        @Value("${restaurantDetails.updateCuisineFacilities}")
        private String updateCuisineFacilitiesQuery;

        @Value("${restaurantDetails.updateMenuImages}")
        private String updateMenuImagesQuery;

        @Value("${restaurantDetails.getMenuImages}")
        private String getMenuImagesQuery;

        @Value("${restaurantTable.getLatestTableId}")
        private String getLatestTableIdQuery;

        @Value("${restaurantTable.insert}")
        private String insertTableQuery;

        @Value("${restaurantTable.getAll}")
        private String getAllTablesQuery;

        @Value("${restaurantTable.getById}")
        private String getTableByIdQuery;

        @Value("${restaurantTable.update}")
        private String updateTableQuery;

        @Value("${restaurantTable.delete}")
        private String deleteTableQuery;

        @Value("${restaurantDetails.getByVendorId}")
        private String getRestaurantDetailsByVendorIdQuery;

        @Value("${timeSlot.getLatestSlotId}")
        private String getLatestSlotIdQuery;

        @Value("${timeSlot.getOpeningHours}")
        private String getOpeningHoursQuery;

        @Value("${timeSlot.getOpeningHoursByDay}")
        private String getOpeningHoursByDayQuery;

        @Value("${timeSlot.insert}")
        private String insertOpeningHoursQuery;

        @Value("${timeSlot.update}")
        private String updateOpeningHoursQuery;

        @Value("${diningSlot.getAll}")
        private String getDiningSlotsQuery;

        @Value("${diningSlot.getById}")
        private String getDiningSlotByIdQuery;

        @Value("${diningSlot.insert}")
        private String insertDiningSlotQuery;

        @Value("${diningSlot.update}")
        private String updateDiningSlotQuery;

        @Value("${diningSlot.delete}")
        private String deleteDiningSlotQuery;

        @Value("${event.insert}")
        private String insertEventQuery;

        @Value("${event.updateImages}")
        private String updateEventImagesQuery;

        @Value("${event.getAll}")
        private String getAllEventsQuery;

        @Value("${event.getById}")
        private String getEventByIdQuery;

        @Value("${event.update}")
        private String updateEventQuery;

        @Value("${event.delete}")
        private String deleteEventQuery;

        @Value("${event.getLatestId}")
        private String getLatestEventIdQuery;

        @Value("${booking.getAllByVendor}")
        private String getBookingsByVendorQuery;

        @Value("${booking.getByVendorAndDate}")
        private String getBookingsByVendorAndDateQuery;

        @Value("${booking.getById}")
        private String getBookingByIdQuery;

        @Value("${bookingTableAllocation.getByBookingId}")
        private String getAllocationsByBookingIdQuery;

        @Value("${diningOverview.totalBookings}")
        private String totalBookingsQuery;

        @Value("${diningOverview.bookingStatusCounts}")
        private String bookingStatusCountsQuery;

        @Value("${diningOverview.weeklyBookings}")
        private String weeklyBookingsQuery;

        @Value("${diningOverview.totalTables}")
        private String totalTablesQuery;

        @Value("${diningOverview.totalCuisines}")
        private String totalCuisinesQuery;

        @Value("${diningOverview.totalFacilities}")
        private String totalFacilitiesQuery;

        @Value("${diningOverview.totalMenuImages}")
        private String totalMenuImagesQuery;

        @Value("${diningOverview.totalOffers}")
        private String totalOffersQuery;

        @Value("${diningOverview.activeOffers}")
        private String activeOffersQuery;

        @Value("${diningOverview.expiredOffers}")
        private String expiredOffersQuery;

        @Value("${diningSettings.getVendorById}")
        private String getVendorByIdQuery;

        @Value("${diningSettings.getLatestEventByVendorId}")
        private String getLatestEventByVendorIdQuery;

        @Autowired
        private EventRowMapper eventRowMapper;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private VendorRowMapper vendorRowMapper;

        @Autowired
        private RestaurantTableRowMapper restaurantTableRowMapper;

        @Autowired
        private TimeSlotRowMapper timeSlotRowMapper;

        @Autowired
        private OfferRowMapper offerRowMapper;

        @Autowired
        private RestaurantDetailsRowMapper restaurantDetailsRowMapper;

        @Autowired
        private BookingRowMapper bookingRowMapper;

        @Autowired
        private BookingTableAllocationRowMapper allocationRowMapper;

        @Override
        public boolean existsEventForVendor(String eventId, String vendorId) {

                Integer count = jdbcTemplate.queryForObject(
                                checkEventOwnershipQuery,
                                Integer.class,
                                eventId,
                                vendorId);

                return count != null && count > 0;
        }

        @Override
        public String getLatestOfferId() {

                return jdbcTemplate.query(
                                getLatestOfferIdQuery,
                                rs -> rs.next() ? rs.getString("offer_id") : null);
        }

        @Override
        public boolean saveOffer(Offer offer) {

                int rows = jdbcTemplate.update(
                                insertOfferQuery,
                                offer.getOfferId(),
                                offer.getId(),
                                offer.getOfferTitle(),
                                offer.getOfferDescription(),
                                offer.getStartTime(),
                                offer.getEndTime(),
                                offer.getStartDate(),
                                offer.getEndDate(),
                                offer.getValidAllDay(),
                                offer.getSlotsLeft(),
                                offer.getBookingRequired(),
                                offer.getStatus(),
                                offer.getCreatedAt(),
                                offer.getCreatedBy(),
                                offer.getUpdatedAt(),
                                offer.getUpdatedBy());

                return rows > 0;
        }

        @Override
        public List<Offer> getAllOffers(String vendorId) {

                return jdbcTemplate.query(
                                getAllOffersQuery,
                                offerRowMapper,
                                vendorId);
        }

        @Override
        public Offer getOfferById(String offerId, String vendorId) {

                List<Offer> offers = jdbcTemplate.query(
                                getOfferByIdQuery,
                                offerRowMapper,
                                offerId,
                                vendorId);

                return offers.isEmpty() ? null : offers.get(0);
        }

        @Override
        public boolean updateOffer(Offer offer, String vendorId) {

                int rows = jdbcTemplate.update(
                                updateOfferQuery,
                                offer.getOfferTitle(),
                                offer.getOfferDescription(),
                                offer.getStartTime(),
                                offer.getEndTime(),
                                offer.getStartDate(),
                                offer.getEndDate(),
                                offer.getValidAllDay(),
                                offer.getSlotsLeft(),
                                offer.getBookingRequired(),
                                offer.getStatus(),
                                offer.getUpdatedAt(),
                                offer.getUpdatedBy(),
                                offer.getOfferId(),
                                vendorId);

                return rows > 0;
        }

        @Override
        public boolean deleteOffer(String offerId, String vendorId) {

                int rows = jdbcTemplate.update(
                                deleteOfferQuery,
                                offerId,
                                vendorId);

                return rows > 0;
        }

        // ==========================================
        // GET RESTAURANT DETAILS
        // ==========================================

        @Override
        public RestaurantDetails getRestaurantDetails(String vendorId) {

                List<RestaurantDetails> details = jdbcTemplate.query(
                                getRestaurantDetailsQuery,
                                restaurantDetailsRowMapper,
                                vendorId);

                return details.isEmpty() ? null : details.get(0);
        }

        // ==========================================
        // INSERT RESTAURANT DETAILS
        // ==========================================

        @Override
        public boolean saveRestaurantDetails(RestaurantDetails details) {

                int rows = jdbcTemplate.update(
                                insertRestaurantDetailsQuery,
                                details.getDetailsId(),
                                details.getId(),
                                toJson(details.getCuisine()),
                                toJson(details.getFacilities()),
                                toJson(details.getMenuImages()),
                                details.getCreatedAt(),
                                details.getCreatedBy(),
                                details.getUpdatedAt(),
                                details.getUpdatedBy());

                return rows > 0;
        }

        @Override
        public boolean existsRestaurantDetails(String vendorId) {

                Integer count = jdbcTemplate.queryForObject(
                                checkRestaurantDetailsExistsQuery,
                                Integer.class,
                                vendorId);

                return count != null && count > 0;
        }

        // ==========================================
        // UPDATE CUISINE AND FACILITIES ONLY
        // ==========================================

        @Override
        public boolean updateCuisineFacilities(RestaurantDetails details) {

                int rows = jdbcTemplate.update(
                                updateCuisineFacilitiesQuery,
                                toJson(details.getCuisine()),
                                toJson(details.getFacilities()),
                                details.getUpdatedAt(),
                                details.getUpdatedBy(),
                                details.getId());

                return rows > 0;
        }

        // ==========================================
        // UPDATE MENU IMAGES ONLY
        // ==========================================

        @Override
        public boolean updateMenuImages(RestaurantDetails details) {

                int rows = jdbcTemplate.update(
                                updateMenuImagesQuery,
                                toJson(details.getMenuImages()),
                                details.getUpdatedAt(),
                                details.getUpdatedBy(),
                                details.getId());

                return rows > 0;
        }

        // ==========================================
        // GET MENU IMAGES
        // ==========================================

        @Override
        public String getMenuImages(String vendorId) {

                List<String> images = jdbcTemplate.query(
                                getMenuImagesQuery,
                                (rs, rowNum) -> rs.getString("menu_images"),
                                vendorId);

                return images.isEmpty() ? null : images.get(0);
        }

        @Override
        public RestaurantDetails getRestaurantDetailsByVendorId(
                        String vendorId) {

                List<RestaurantDetails> details = jdbcTemplate.query(
                                getRestaurantDetailsByVendorIdQuery,
                                restaurantDetailsRowMapper,
                                vendorId);

                return details.isEmpty() ? null : details.get(0);
        }

        // ==========================================
        // CONVERT JAVA LIST TO JSON
        // ==========================================

        private String toJson(List<String> values) {

                if (values == null) {
                        return "[]";
                }

                try {
                        return new com.fasterxml.jackson.databind.ObjectMapper()
                                        .writeValueAsString(values);

                } catch (Exception e) {
                        throw new RuntimeException(
                                        "Error converting list to JSON", e);
                }
        }

        // ==========================================
        // GET LATEST RESTAURANT DETAILS ID
        // ==========================================

        @Override
        public String getLatestDetailsId() {

                List<String> ids = jdbcTemplate.query(
                                getLatestDetailsIdQuery,
                                (rs, rowNum) -> rs.getString("details_id"));

                return ids.isEmpty() ? null : ids.get(0);
        }

        @Override
        public String getLatestTableId() {

                List<String> ids = jdbcTemplate.query(
                                getLatestTableIdQuery,
                                (rs, rowNum) -> rs.getString("table_id"));

                return ids.isEmpty() ? null : ids.get(0);
        }

        // ==========================================
        // 2. SAVE TABLE
        // ==========================================

        @Override
        public boolean saveTable(RestaurantTable restaurantTable) {

                int result = jdbcTemplate.update(
                                insertTableQuery,
                                restaurantTable.getTableId(),
                                restaurantTable.getVendorId(),
                                restaurantTable.getTableNumber(),
                                restaurantTable.getCapacity(),
                                restaurantTable.getTableStatus(),
                                restaurantTable.getZoneName());

                return result > 0;
        }

        // ==========================================
        // 3. GET ALL TABLES
        // ==========================================

        @Override
        public List<RestaurantTable> getAllTables(String vendorId) {

                return jdbcTemplate.query(
                                getAllTablesQuery,
                                restaurantTableRowMapper,
                                vendorId);
        }

        // ==========================================
        // 4. GET TABLE BY ID
        // ==========================================

        @Override
        public RestaurantTable getTableById(
                        String tableId, String vendorId) {

                List<RestaurantTable> tables = jdbcTemplate.query(
                                getTableByIdQuery,
                                restaurantTableRowMapper,
                                tableId,
                                vendorId);

                return tables.isEmpty() ? null : tables.get(0);
        }

        // ==========================================
        // 5. UPDATE TABLE
        // ==========================================

        @Override
        public boolean updateTable(RestaurantTable restaurantTable) {

                int result = jdbcTemplate.update(
                                updateTableQuery,
                                restaurantTable.getTableNumber(),
                                restaurantTable.getCapacity(),
                                restaurantTable.getZoneName(),
                                restaurantTable.getTableStatus(),
                                restaurantTable.getTableId(),
                                restaurantTable.getVendorId());

                return result > 0;
        }

        // ==========================================
        // 6. DELETE TABLE
        // ==========================================

        @Override
        public boolean deleteTable(String tableId, String vendorId) {

                int result = jdbcTemplate.update(
                                deleteTableQuery,
                                tableId,
                                vendorId);

                return result > 0;
        }

        // ==========================================
        // 1. GET LATEST SLOT ID
        // ==========================================

        @Override
        public String getLatestSlotId() {

                List<String> ids = jdbcTemplate.query(
                                getLatestSlotIdQuery,
                                (rs, rowNum) -> rs.getString("slot_id"));

                return ids.isEmpty() ? null : ids.get(0);
        }

        // ==========================================
        // 2. GET ALL OPENING HOURS
        // ==========================================

        @Override
        public List<TimeSlot> getOpeningHours(String vendorId) {

                return jdbcTemplate.query(
                                getOpeningHoursQuery,
                                timeSlotRowMapper,
                                vendorId);
        }

        // ==========================================
        // 3. GET OPENING HOURS BY DAY
        // ==========================================

        @Override
        public TimeSlot getOpeningHoursByDay(
                        String vendorId,
                        String dayOfWeek) {

                List<TimeSlot> slots = jdbcTemplate.query(
                                getOpeningHoursByDayQuery,
                                timeSlotRowMapper,
                                vendorId,
                                dayOfWeek);

                return slots.isEmpty() ? null : slots.get(0);
        }

        // ==========================================
        // 4. INSERT OPENING HOURS
        // ==========================================

        @Override
        public boolean saveOpeningHours(TimeSlot timeSlot) {

                int result = jdbcTemplate.update(
                                insertOpeningHoursQuery,
                                timeSlot.getSlotId(),
                                timeSlot.getVendorId(),
                                timeSlot.getDayOfWeek(),
                                timeSlot.getSlotStartTime(),
                                timeSlot.getSlotEndTime(),
                                timeSlot.getStatus());

                return result > 0;
        }

        // ==========================================
        // 5. UPDATE OPENING HOURS
        // ==========================================

        @Override
        public boolean updateOpeningHours(TimeSlot timeSlot) {

                int result = jdbcTemplate.update(
                                updateOpeningHoursQuery,
                                timeSlot.getSlotStartTime(),
                                timeSlot.getSlotEndTime(),
                                timeSlot.getStatus(),
                                timeSlot.getSlotId(),
                                timeSlot.getVendorId());

                if (result == 0) {
                        Integer count = jdbcTemplate.queryForObject(
                                        "SELECT COUNT(*) FROM time_slot WHERE slot_id = ? AND vendor_id = ?",
                                        Integer.class,
                                        timeSlot.getSlotId(),
                                        timeSlot.getVendorId());

                        return count != null && count > 0;
                }

                return true;
        }

        @Override
        public List<TimeSlot> getDiningSlots(String vendorId) {
                return jdbcTemplate.query(
                                getDiningSlotsQuery,
                                timeSlotRowMapper,
                                vendorId);
        }

        @Override
        public TimeSlot getDiningSlotById(String slotId, String vendorId) {
                List<TimeSlot> slots = jdbcTemplate.query(
                                getDiningSlotByIdQuery,
                                timeSlotRowMapper,
                                slotId,
                                vendorId);
                return slots.isEmpty() ? null : slots.get(0);
        }

        @Override
        public boolean saveDiningSlot(TimeSlot timeSlot) {
                int result = jdbcTemplate.update(
                                insertDiningSlotQuery,
                                timeSlot.getSlotId(),
                                timeSlot.getVendorId(),
                                timeSlot.getSlotDate(),
                                timeSlot.getSlotStartTime(),
                                timeSlot.getSlotEndTime(),
                                timeSlot.getStatus());
                return result > 0;
        }

        @Override
        public boolean updateDiningSlot(TimeSlot timeSlot) {
                int result = jdbcTemplate.update(
                                updateDiningSlotQuery,
                                timeSlot.getSlotDate(),
                                timeSlot.getSlotStartTime(),
                                timeSlot.getSlotEndTime(),
                                timeSlot.getStatus(),
                                timeSlot.getSlotId(),
                                timeSlot.getVendorId());
                return result > 0;
        }

        @Override
        public boolean deleteDiningSlot(String slotId, String vendorId) {
                int result = jdbcTemplate.update(
                                deleteDiningSlotQuery,
                                slotId,
                                vendorId);
                return result > 0;
        }

        // SAVE EVENT
        @Override
        public boolean saveEvent(Event event) {

                int result = jdbcTemplate.update(
                                insertEventQuery,
                                event.getId(),
                                event.getVendorId(),
                                event.getUserId(),
                                event.getEventName(),
                                event.getEventDate(),
                                event.getEventLocation(),
                                event.getEventDescription(),
                                null, // Images uploaded separately
                                event.getEventTime(),
                                event.getEventStatus(),
                                event.getEventPrice(),
                                event.getLatitude(),
                                event.getPhoneNo(),
                                event.getLongitude(),
                                event.getCategoryId(),
                                event.getCategoryName(),
                                event.getSubcategoryId(),
                                event.getSubcategoryName(),
                                event.getRating(),
                                event.getCreatedAt(),
                                event.getCreatedBy(),
                                event.getUpdatedAt(),
                                event.getUpdatedBy());

                return result > 0;
        }

        // Get All Events by Vendor
        @Override
        public List<Event> getAllEvents(String vendorId) {

                return jdbcTemplate.query(
                                getAllEventsQuery,
                                eventRowMapper,
                                vendorId);
        }

        // Get Event by ID and Vendor
        @Override
        public Event getEventById(String eventId, String vendorId) {

                List<Event> events = jdbcTemplate.query(
                                getEventByIdQuery,
                                eventRowMapper,
                                eventId,
                                vendorId);

                return events.isEmpty() ? null : events.get(0);
        }

        // Update Event
        @Override
        public boolean updateEvent(Event event) {

                int result = jdbcTemplate.update(
                                updateEventQuery,
                                event.getUserId(),
                                event.getEventName(),
                                event.getEventDate(),
                                event.getEventLocation(),
                                event.getEventDescription(),
                                toJson(event.getEventImages()),
                                event.getEventTime(),
                                event.getEventStatus(),
                                event.getEventPrice(),
                                event.getLatitude(),
                                event.getPhoneNo(),
                                event.getLongitude(),
                                event.getCategoryId(),
                                event.getCategoryName(),
                                event.getSubcategoryId(),
                                event.getSubcategoryName(),
                                event.getRating(),
                                event.getUpdatedAt(),
                                event.getUpdatedBy(),
                                event.getId(),
                                event.getVendorId());

                return result > 0;
        }

        // Delete Event
        @Override
        public boolean deleteEvent(String eventId, String vendorId) {

                int result = jdbcTemplate.update(
                                deleteEventQuery,
                                eventId,
                                vendorId);

                return result > 0;
        }

        // UPDATE EVENT IMAGES
        @Override
        public boolean updateEventImages(Event event) {

                int rows = jdbcTemplate.update(
                                updateEventImagesQuery,
                                toJson(event.getEventImages()),
                                event.getUpdatedAt(),
                                event.getUpdatedBy(),
                                event.getId(),
                                event.getVendorId());

                return rows > 0;
        }

        @Override
        public String getLatestEventId() {

                return jdbcTemplate.query(
                                getLatestEventIdQuery,
                                rs -> rs.next() ? rs.getString(1) : null);
        }

        // Get all bookings by vendor
        @Override
        public List<Booking> getBookingsByVendor(String vendorId) {

                return jdbcTemplate.query(
                                getBookingsByVendorQuery,
                                bookingRowMapper,
                                vendorId);
        }

        // Get bookings by vendor and date
        @Override
        public List<Booking> getBookingsByVendorAndDate(
                        String vendorId,
                        String bookingDate) {

                return jdbcTemplate.query(
                                getBookingsByVendorAndDateQuery,
                                bookingRowMapper,
                                vendorId,
                                bookingDate);
        }

        // Get booking by ID and vendor
        @Override
        public Booking getBookingById(
                        String bookingId,
                        String vendorId) {

                List<Booking> bookings = jdbcTemplate.query(
                                getBookingByIdQuery,
                                bookingRowMapper,
                                bookingId,
                                vendorId);

                return bookings.isEmpty() ? null : bookings.get(0);
        }

        // Get table allocations by booking ID
        @Override
        public List<BookingTableAllocation> getTableAllocationsByBookingId(
                        String bookingId) {

                return jdbcTemplate.query(
                                getAllocationsByBookingIdQuery,
                                allocationRowMapper,
                                bookingId);
        }

        @Override
        public int getTotalBookings(String vendorId, LocalDate date) {
                Integer result = jdbcTemplate.queryForObject(
                                totalBookingsQuery,
                                Integer.class,
                                vendorId,
                                Date.valueOf(date));

                return result != null ? result : 0;
        }

        @Override
        public Map<String, Integer> getBookingStatusCounts(
                        String vendorId,
                        LocalDate date) {

                Map<String, Integer> statusCounts = new LinkedHashMap<>();

                jdbcTemplate.query(
                                bookingStatusCountsQuery,
                                rs -> {
                                        statusCounts.put(
                                                        rs.getString("booking_status"),
                                                        rs.getInt("total"));
                                },
                                vendorId,
                                Date.valueOf(date));

                return statusCounts;
        }

        @Override
        public Map<LocalDate, Integer> getWeeklyBookings(
                        String vendorId,
                        LocalDate startDate,
                        LocalDate endDate) {

                Map<LocalDate, Integer> weeklyBookings = new LinkedHashMap<>();

                jdbcTemplate.query(
                                weeklyBookingsQuery,
                                rs -> {
                                        Date bookingDate = rs.getDate("booking_day");

                                        if (bookingDate != null) {
                                                weeklyBookings.put(
                                                                bookingDate.toLocalDate(),
                                                                rs.getInt("total"));
                                        }
                                },
                                vendorId,
                                Date.valueOf(startDate),
                                Date.valueOf(endDate));

                return weeklyBookings;
        }

        @Override
        public int getTotalTables(String vendorId) {
                Integer result = jdbcTemplate.queryForObject(
                                totalTablesQuery,
                                Integer.class,
                                vendorId);

                return result != null ? result : 0;
        }

        @Override
        public int getTotalCuisines(String vendorId) {
                Integer result = jdbcTemplate.queryForObject(
                                totalCuisinesQuery,
                                Integer.class,
                                vendorId);

                return result != null ? result : 0;
        }

        @Override
        public int getTotalFacilities(String vendorId) {
                Integer result = jdbcTemplate.queryForObject(
                                totalFacilitiesQuery,
                                Integer.class,
                                vendorId);

                return result != null ? result : 0;
        }

        @Override
        public int getTotalMenuImages(String vendorId) {
                Integer result = jdbcTemplate.queryForObject(
                                totalMenuImagesQuery,
                                Integer.class,
                                vendorId);

                return result != null ? result : 0;
        }

        @Override
        public int getTotalOffers(String vendorId) {
                Integer result = jdbcTemplate.queryForObject(
                                totalOffersQuery,
                                Integer.class,
                                vendorId);

                return result != null ? result : 0;
        }

        @Override
        public int getActiveOffers(String vendorId, LocalDate date) {
                Integer result = jdbcTemplate.queryForObject(
                                activeOffersQuery,
                                Integer.class,
                                vendorId,
                                Date.valueOf(date),
                                Date.valueOf(date));

                return result != null ? result : 0;
        }

        @Override
        public int getExpiredOffers(String vendorId, LocalDate date) {
                Integer result = jdbcTemplate.queryForObject(
                                expiredOffersQuery,
                                Integer.class,
                                vendorId,
                                Date.valueOf(date));

                return result != null ? result : 0;
        }

        @Override
        public Vendor getVendorById(String vendorId) {

                List<Vendor> vendors = jdbcTemplate.query(
                                getVendorByIdQuery,
                                vendorRowMapper,
                                vendorId);

                return vendors.isEmpty() ? null : vendors.get(0);
        }

        @Override
        public Event getLatestEventByVendorId(String vendorId) {

                List<Event> events = jdbcTemplate.query(
                                getLatestEventByVendorIdQuery,
                                eventRowMapper,
                                vendorId);

                return events.isEmpty() ? null : events.get(0);
        }

}
