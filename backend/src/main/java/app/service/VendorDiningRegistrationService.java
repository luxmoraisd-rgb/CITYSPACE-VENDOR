
package app.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.dto.DiningOverviewResponse;
import app.dto.DiningSettingsResponse;
import app.dto.MenuImagesResponse;
import app.dto.OfferRequest;
import app.dto.OfferResponse;
import app.dto.RestaurantDetailsRequest;
import app.entity.Booking;
import app.entity.BookingTableAllocation;
import app.entity.Event;
import app.entity.RestaurantDetails;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;

public interface VendorDiningRegistrationService {

    // ==============================
    // OFFER MANAGEMENT
    // ==============================

	OfferResponse createOffer(String vendorId, OfferRequest request);

	List<OfferResponse> getAllOffers(String vendorId);

	OfferResponse getOfferById(String offerId, String vendorId);

	OfferResponse updateOffer(
	        String offerId,
	        String vendorId,
	        OfferRequest request);

	boolean deleteOffer(String offerId, String vendorId);


    // ==============================
    // RESTAURANT DETAILS
    // ==============================
	RestaurantDetails createRestaurantDetails(
	        String vendorId,
	        RestaurantDetailsRequest request);

    RestaurantDetails getRestaurantDetails(String vendorId);

    boolean saveRestaurantDetails(RestaurantDetails details);

    void updateCuisineFacilities(RestaurantDetails details);

    MenuImagesResponse uploadMenuImages(
            String vendorId,
            MultipartFile[] files);

    MenuImagesResponse deleteMenuImage(
            String vendorId,
            String imagePath);
    
    boolean createTable(RestaurantTable restaurantTable);

    List<RestaurantTable> getAllTables(String vendorId);

    RestaurantTable getTableById(String tableId, String vendorId);

    boolean updateTable(
            String tableId,
            String vendorId,
            RestaurantTable restaurantTable);

    boolean deleteTable(String tableId, String vendorId);
    
 // Save opening hours
    boolean saveOpeningHours(
            String vendorId,
            List<TimeSlot> openingHours);

    // Get all opening hours
    List<TimeSlot> getOpeningHours(String vendorId);

    // Get opening hours by day
    TimeSlot getOpeningHoursByDay(
            String vendorId,
            String dayOfWeek);

    // Update opening hours by day
    boolean updateOpeningHours(TimeSlot timeSlot);

    List<TimeSlot> getDiningSlots(String vendorId);

    TimeSlot createDiningSlot(String vendorId, TimeSlot timeSlot);

    TimeSlot updateDiningSlot(String slotId, String vendorId, TimeSlot timeSlot);

    boolean deleteDiningSlot(String slotId, String vendorId);
    
    boolean saveEvent(Event event);

    List<Event> getAllEvents(String vendorId);

    Event getEventById(String eventId, String vendorId);

    boolean updateEvent(Event event);

    boolean deleteEvent(String eventId, String vendorId);
    
    Event uploadEventImages(
            String eventId,
            String vendorId,
            MultipartFile[] files);

   
    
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
            String bookingId,
            String vendorId
    );
    
    DiningOverviewResponse getDiningOverview(
            String vendorId,
            LocalDate date
    );
    
    DiningSettingsResponse getDiningSettings(String vendorId);
}

