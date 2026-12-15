package app.controller;

import java.time.LocalDate;
import java.util.List;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import app.dto.OfferRequest;
import app.dto.OfferResponse;
import app.dto.RestaurantDetailsRequest;
import app.dto.CuisineFacilitiesRequest;
import app.dto.DiningOverviewResponse;
import app.dto.DiningSettingsResponse;
import app.dto.EventImagesRequest;
import app.dto.EventImagesResponse;
import app.dto.MenuImagesRequest;
import app.dto.MenuImagesResponse;
import app.entity.Booking;
import app.entity.BookingTableAllocation;
import app.entity.Event;
import app.entity.RestaurantDetails;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;
import app.exception.RestaurantDetailsNotFoundException;
import app.service.impl.VendorDiningRegistrationServiceImpl;

@CrossOrigin(originPatterns = "*")
@RestController
@RequestMapping("/api/vendor")
public class VendorDiningRegistrationController {

    @Autowired
    private VendorDiningRegistrationServiceImpl vendorDiningRegistrationService;

  


    // =====================================================
    // OFFER MANAGEMENT
    // =====================================================

    @PostMapping("/offer")
    public ResponseEntity<OfferResponse> createOffer(
            @RequestParam String vendorId,
            @RequestBody OfferRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vendorDiningRegistrationService
                        .createOffer(vendorId, request));
    }

    @GetMapping("/offers")
    public ResponseEntity<List<OfferResponse>> getAllOffers(
            @RequestParam String vendorId) {

        List<OfferResponse> response =
                vendorDiningRegistrationService.getAllOffers(vendorId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/offer/{offerId}")
    public ResponseEntity<OfferResponse> getOfferById(
            @PathVariable String offerId,
            @RequestParam String vendorId) {

        OfferResponse response =
                vendorDiningRegistrationService.getOfferById(
                        offerId, vendorId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/offer/{offerId}")
    public ResponseEntity<OfferResponse> updateOffer(
            @PathVariable String offerId,
            @RequestParam String vendorId,
            @RequestBody OfferRequest request) {

        OfferResponse response =
                vendorDiningRegistrationService.updateOffer(
                        offerId, vendorId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/offer/{offerId}")
    public ResponseEntity<String> deleteOffer(
            @PathVariable String offerId,
            @RequestParam String vendorId) {

        vendorDiningRegistrationService.deleteOffer(
                offerId, vendorId);

        return ResponseEntity.ok(
                "Offer deleted successfully");
    }


    // =====================================================
    // CUISINE AND FACILITIES
    // =====================================================
    @PostMapping("/registerrestaurant-details")
    public ResponseEntity<RestaurantDetails> createRestaurantDetails(
            @RequestParam String vendorId,
            @RequestBody RestaurantDetailsRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vendorDiningRegistrationService
                        .createRestaurantDetails(vendorId, request));
    }
    
    @PutMapping("/updaterestaurant-details")
    public ResponseEntity<RestaurantDetails> updateRestaurantDetails(
            @RequestParam String vendorId,
            @RequestBody RestaurantDetailsRequest request) {

        RestaurantDetails details = new RestaurantDetails();

        details.setId(vendorId);
        details.setCuisine(request.getCuisine());
        details.setFacilities(request.getFacilities());

        vendorDiningRegistrationService.updateCuisineFacilities(details);

        RestaurantDetails response =
                vendorDiningRegistrationService.getRestaurantDetails(vendorId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/restaurant-details")
    public ResponseEntity<RestaurantDetails> getRestaurantDetails(
            @RequestParam String vendorId) {

        try {
            RestaurantDetails response =
                    vendorDiningRegistrationService.getRestaurantDetails(vendorId);

            return ResponseEntity.ok(response);
        } catch (RestaurantDetailsNotFoundException exception) {
            return ResponseEntity.noContent().build();
        }
    }


    // =====================================================
    // MENU IMAGES
    // =====================================================

    @PatchMapping("/menu-images")
    public ResponseEntity<MenuImagesResponse> updateMenuImages(
            @RequestParam String vendorId,
            @RequestParam("files") MultipartFile[] files) {

        return ResponseEntity.ok(
                vendorDiningRegistrationService
                        .uploadMenuImages(vendorId, files));
    }
    @GetMapping("/menu-images")
    public ResponseEntity<MenuImagesResponse> getMenuImages(
            @RequestParam String vendorId) {

        MenuImagesResponse response = new MenuImagesResponse();
        response.setVendorId(vendorId);
        RestaurantDetails details =
                vendorDiningRegistrationService.getRestaurantDetails(vendorId);
        response.setMenuImages(details.getMenuImages() != null
                ? details.getMenuImages()
                : List.of());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/menu-images")
    public ResponseEntity<MenuImagesResponse> deleteMenuImage(
            @RequestParam String vendorId,
            @RequestParam String imagePath) {
        return ResponseEntity.ok(
                vendorDiningRegistrationService.deleteMenuImage(vendorId, imagePath));
    }


    // =====================================================
    // TABLES AND SEATING
    // =====================================================

    // CREATE TABLE

    @PostMapping("/tables")
    public ResponseEntity<String> createTable(
            @RequestParam String vendorId,
            @RequestBody RestaurantTable restaurantTable) {

        restaurantTable.setVendorId(vendorId);

        vendorDiningRegistrationService.createTable(restaurantTable);

        return new ResponseEntity<>(
                "Restaurant table created successfully",
                HttpStatus.CREATED);
    }


    // GET ALL TABLES

    @GetMapping("/tables")
    public ResponseEntity<List<RestaurantTable>> getAllTables(
            @RequestParam String vendorId) {

        List<RestaurantTable> response =
                vendorDiningRegistrationService.getAllTables(vendorId);

        return ResponseEntity.ok(response);
    }


    // GET TABLE BY ID

    @GetMapping("/table/{tableId}")
    public ResponseEntity<RestaurantTable> getTableById(
            @PathVariable String tableId,
            @RequestParam String vendorId) {

        RestaurantTable response =
                vendorDiningRegistrationService.getTableById(
                        tableId, vendorId);

        return ResponseEntity.ok(response);
    }


    // UPDATE TABLE

    @PutMapping("/table/{tableId}")
    public ResponseEntity<String> updateTable(
            @PathVariable String tableId,
            @RequestParam String vendorId,
            @RequestBody RestaurantTable restaurantTable) {

        restaurantTable.setVendorId(vendorId);

        vendorDiningRegistrationService.updateTable(
                tableId, vendorId, restaurantTable);

        return ResponseEntity.ok(
                "Restaurant table updated successfully");
    }


    // DELETE TABLE

    @DeleteMapping("/table/{tableId}")
    public ResponseEntity<String> deleteTable(
            @PathVariable String tableId,
            @RequestParam String vendorId) {

        vendorDiningRegistrationService.deleteTable(
                tableId, vendorId);

        return ResponseEntity.ok(
                "Restaurant table deleted successfully");
    }


    // =====================================================
    // OPENING HOURS
    // =====================================================

    // SAVE OPENING HOURS

    @PostMapping("/opening-hours")
    public ResponseEntity<String> saveOpeningHours(
            @RequestParam String vendorId,
            @RequestBody List<TimeSlot> openingHours) {

        vendorDiningRegistrationService.saveOpeningHours(
                vendorId, openingHours);

        return new ResponseEntity<>(
                "Opening hours saved successfully",
                HttpStatus.CREATED);
    }


    // GET ALL OPENING HOURS

    @GetMapping("/opening-hours")
    public ResponseEntity<List<TimeSlot>> getOpeningHours(
            @RequestParam String vendorId) {

        List<TimeSlot> response =
                vendorDiningRegistrationService.getOpeningHours(vendorId);

        return ResponseEntity.ok(response);
    }


    // GET OPENING HOURS BY DAY

    @GetMapping("/opening-hours/{dayOfWeek}")
    public ResponseEntity<TimeSlot> getOpeningHoursByDay(
            @RequestParam String vendorId,
            @PathVariable String dayOfWeek) {

        TimeSlot response =
                vendorDiningRegistrationService.getOpeningHoursByDay(
                        vendorId, dayOfWeek);

        return ResponseEntity.ok(response);
    }


    // UPDATE OPENING HOURS

    @PutMapping("/opening-hours/{dayOfWeek}")
    public ResponseEntity<String> updateOpeningHours(
            @RequestParam String vendorId,
            @PathVariable String dayOfWeek,
            @RequestBody TimeSlot timeSlot) {

        timeSlot.setVendorId(vendorId);
        timeSlot.setDayOfWeek(dayOfWeek);

        vendorDiningRegistrationService.updateOpeningHours(timeSlot);

        return ResponseEntity.ok(
                "Opening hours updated successfully");
    }

    // =====================================================
    // DINING BOOKING TIME SLOTS
    // =====================================================

    @GetMapping("/dining-slots")
    public ResponseEntity<List<TimeSlot>> getDiningSlots(
            @RequestParam String vendorId) {
        return ResponseEntity.ok(
                vendorDiningRegistrationService.getDiningSlots(vendorId));
    }

    @PostMapping("/dining-slots")
    public ResponseEntity<TimeSlot> createDiningSlot(
            @RequestParam String vendorId,
            @RequestBody TimeSlot timeSlot) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vendorDiningRegistrationService.createDiningSlot(vendorId, timeSlot));
    }

    @PutMapping("/dining-slots/{slotId}")
    public ResponseEntity<TimeSlot> updateDiningSlot(
            @PathVariable String slotId,
            @RequestParam String vendorId,
            @RequestBody TimeSlot timeSlot) {
        return ResponseEntity.ok(
                vendorDiningRegistrationService.updateDiningSlot(slotId, vendorId, timeSlot));
    }

    @DeleteMapping("/dining-slots/{slotId}")
    public ResponseEntity<String> deleteDiningSlot(
            @PathVariable String slotId,
            @RequestParam String vendorId) {
        vendorDiningRegistrationService.deleteDiningSlot(slotId, vendorId);
        return ResponseEntity.ok("Dining time slot deleted successfully");
    }

   


    // =====================================================
    // EVENT MANAGEMENT
    // =====================================================

    // CREATE EVENT

 // CREATE EVENT
    @PostMapping("/save")
    public ResponseEntity<String> saveEvent(
            @RequestBody Event event) {

        // Images will be uploaded through a separate API
        event.setEventImages(null);

        boolean result =
                vendorDiningRegistrationService.saveEvent(event);

        if (result) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Event created successfully");
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Failed to create event");
    }


    // GET ALL EVENTS BY VENDOR

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<Event>> getAllEvents(
            @PathVariable String vendorId) {

        List<Event> events =
                vendorDiningRegistrationService.getAllEvents(vendorId);

        return ResponseEntity.ok(events);
    }


    // GET EVENT BY ID

    @GetMapping("/{eventId}/vendor/{vendorId}")
    public ResponseEntity<?> getEventById(
            @PathVariable String eventId,
            @PathVariable String vendorId) {

        Event event =
                vendorDiningRegistrationService.getEventById(
                        eventId, vendorId);

        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found");
        }

        return ResponseEntity.ok(event);
    }


    // UPDATE EVENT

    @PutMapping("/{eventId}/vendor/{vendorId}")
    public ResponseEntity<String> updateEvent(
            @PathVariable String eventId,
            @PathVariable String vendorId,
            @RequestBody Event event) {

        event.setId(eventId);
        event.setVendorId(vendorId);

        boolean result =
                vendorDiningRegistrationService.updateEvent(event);

        if (result) {
            return ResponseEntity.ok(
                    "Event updated successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Event not found or update failed");
    }


    // DELETE EVENT

    @DeleteMapping("/{eventId}/vendor/{vendorId}")
    public ResponseEntity<String> deleteEvent(
            @PathVariable String eventId,
            @PathVariable String vendorId) {

        boolean result =
                vendorDiningRegistrationService.deleteEvent(
                        eventId, vendorId);

        if (result) {
            return ResponseEntity.ok(
                    "Event deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Event not found");
    }
 // UPDATE EVENT IMAGES
    @PatchMapping("/{eventId}/vendor/{vendorId}/images")
    public ResponseEntity<EventImagesResponse> updateEventImages(
            @PathVariable String eventId,
            @PathVariable String vendorId,
            @RequestParam("files") MultipartFile[] files) {

        Event event = vendorDiningRegistrationService.uploadEventImages(eventId, vendorId, files);

        EventImagesResponse response = new EventImagesResponse();
        response.setEventId(eventId);
        response.setVendorId(vendorId);
        response.setEventImages(event.getEventImages());

        return ResponseEntity.ok(response);
    }
    // =====================================================
    // BOOKING MANAGEMENT
    // =====================================================

    // GET ALL BOOKINGS BY VENDOR

    @GetMapping("/bookings/vendor/{vendorId}")
    public ResponseEntity<List<Booking>> getBookingsByVendor(
            @PathVariable String vendorId) {

        List<Booking> bookings =
                vendorDiningRegistrationService.getBookingsByVendor(vendorId);

        return ResponseEntity.ok(bookings);
    }


    // GET BOOKINGS BY VENDOR AND DATE

    @GetMapping("/bookings/vendor/{vendorId}/date/{bookingDate}")
    public ResponseEntity<List<Booking>> getBookingsByVendorAndDate(
            @PathVariable String vendorId,
            @PathVariable String bookingDate) {

        List<Booking> bookings =
                vendorDiningRegistrationService.getBookingsByVendorAndDate(
                        vendorId,
                        bookingDate);

        return ResponseEntity.ok(bookings);
    }


    // GET BOOKING BY ID

    @GetMapping("/bookings/{bookingId}/vendor/{vendorId}")
    public ResponseEntity<?> getBookingById(
            @PathVariable String bookingId,
            @PathVariable String vendorId) {

        Booking booking =
                vendorDiningRegistrationService.getBookingById(
                        bookingId,
                        vendorId);

        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Booking not found");
        }

        return ResponseEntity.ok(booking);
    }


    // GET TABLE ALLOCATIONS FOR A BOOKING

    @GetMapping("/bookings/{bookingId}/vendor/{vendorId}/allocations")
    public ResponseEntity<?> getTableAllocations(
            @PathVariable String bookingId,
            @PathVariable String vendorId) {

        List<BookingTableAllocation> allocations =
                vendorDiningRegistrationService.getTableAllocationsByBookingId(
                        bookingId,
                        vendorId);

        if (allocations.isEmpty()) {
            return ResponseEntity.ok(allocations);
        }

        return ResponseEntity.ok(allocations);
    }


    // =====================================================
    // DINING OVERVIEW
    // =====================================================

    @GetMapping("/dining-overview")
    public ResponseEntity<DiningOverviewResponse> getDiningOverview(
            @RequestParam String vendorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        DiningOverviewResponse response =
                vendorDiningRegistrationService.getDiningOverview(
                        vendorId, date);

        return ResponseEntity.ok(response);
    }


    // =====================================================
    // DINING SETTINGS
    // =====================================================

    @GetMapping("/dining-settings")
    public ResponseEntity<?> getDiningSettings(
            @RequestParam String vendorId) {

        DiningSettingsResponse response =
                vendorDiningRegistrationService.getDiningSettings(vendorId);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vendor not found");
        }

        return ResponseEntity.ok(response);
    }
}
