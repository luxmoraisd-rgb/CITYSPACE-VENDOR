package app.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import app.entity.Booking;
import app.entity.BookingTableAllocation;
import app.entity.Event;
import app.entity.Offer;
import app.entity.RestaurantDetails;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;
import app.entity.Vendor;

public interface VendorDiningRegistrationDao {
	boolean existsEventForVendor(String eventId, String vendorId);

	boolean saveOffer(Offer offer);
	String getLatestOfferId();

	List<Offer> getAllOffers(String vendorId);

	Offer getOfferById(String offerId, String vendorId);

	boolean updateOffer(Offer offer, String vendorId);

	boolean deleteOffer(String offerId, String vendorId);
 // Get latest restaurant details by vendor ID


	boolean existsRestaurantDetails(String vendorId);

	
    RestaurantDetails getRestaurantDetails(String vendorId);

    // Insert restaurant details
    boolean saveRestaurantDetails(RestaurantDetails details);
    
   

    // Update cuisine and facilities only
    boolean updateCuisineFacilities(RestaurantDetails details);

    // Update menu images only
    RestaurantDetails getRestaurantDetailsByVendorId(String vendorId);

    boolean updateMenuImages(RestaurantDetails details);
    

    // Get menu images by vendor ID
    String getMenuImages(String vendorId);
    
    String getLatestDetailsId();
    
    
    String getLatestTableId();

    boolean saveTable(RestaurantTable restaurantTable);

    List<RestaurantTable> getAllTables(String vendorId);

    RestaurantTable getTableById(String tableId, String vendorId);

    boolean updateTable(RestaurantTable restaurantTable);

    boolean deleteTable(String tableId, String vendorId);
    
    String getLatestSlotId();

    List<TimeSlot> getOpeningHours(String vendorId);

    TimeSlot getOpeningHoursByDay(String vendorId, String dayOfWeek);

    boolean saveOpeningHours(TimeSlot timeSlot);

    boolean updateOpeningHours(TimeSlot timeSlot);

    List<TimeSlot> getDiningSlots(String vendorId);

    TimeSlot getDiningSlotById(String slotId, String vendorId);

    boolean saveDiningSlot(TimeSlot timeSlot);

    boolean updateDiningSlot(TimeSlot timeSlot);

    boolean deleteDiningSlot(String slotId, String vendorId);
    
   boolean saveEvent(Event event);
//
////    // Get all events by vendor
   List<Event> getAllEvents(String vendorId);
////
////    // Get event by ID and vendor ID
    Event getEventById(String eventId, String vendorId);
////
////    // Update event
   boolean updateEvent(Event event);
////
////    // Delete event
    boolean deleteEvent(String eventId, String vendorId);
   

    boolean updateEventImages(Event event);

    
    String getLatestEventId();
    
    
    List<Booking> getBookingsByVendor(String vendorId);

    List<Booking> getBookingsByVendorAndDate(
            String vendorId,
            String bookingDate
    );

    Booking getBookingById(
            String bookingId,
            String vendorId
    );

    List<BookingTableAllocation> getTableAllocationsByBookingId(
            String bookingId
    );
    
    int getTotalBookings(String vendorId, LocalDate date);

    Map<String, Integer> getBookingStatusCounts(
            String vendorId,
            LocalDate date
    );

    Map<LocalDate, Integer> getWeeklyBookings(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );

    int getTotalTables(String vendorId);

    int getTotalCuisines(String vendorId);

    int getTotalFacilities(String vendorId);

    int getTotalMenuImages(String vendorId);

    int getTotalOffers(String vendorId);

    int getActiveOffers(String vendorId, LocalDate date);

    int getExpiredOffers(String vendorId, LocalDate date);
    
    Vendor getVendorById(String vendorId);

    Event getLatestEventByVendorId(String vendorId);
}
