package app.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.impl.VendorDiningRegistrationDaoImpl;
import app.dto.DiningOverviewResponse;
import app.dto.DiningOverviewResponse.BookingStatistics;
import app.dto.DiningOverviewResponse.OfferStatistics;
import app.dto.DiningOverviewResponse.RestaurantStatistics;
import app.dto.DiningOverviewResponse.Summary;
import app.dto.DiningOverviewResponse.WeeklyBooking;
import app.dto.DiningSettingsResponse;
import app.dto.DiningSettingsResponse.BusinessLocation;
import app.dto.DiningSettingsResponse.ContactInformation;
import app.dto.DiningSettingsResponse.DashboardAccess;
import app.dto.MenuImagesResponse;
import app.dto.OfferRequest;
import app.dto.OfferResponse;
import app.dto.RestaurantDetailsRequest;
import app.entity.Booking;
import app.entity.BookingTableAllocation;
import app.entity.Event;
import app.entity.Offer;
import app.entity.RestaurantDetails;
import app.entity.RestaurantTable;
import app.entity.TimeSlot;
import app.entity.Vendor;
import app.exception.DiningConflictException;
import app.exception.DiningOperationException;
import app.exception.EventNotFoundException;
import app.exception.InvalidDiningRequestException;
import app.exception.OfferNotFoundException;
import app.exception.OpeningHoursNotFoundException;
import app.exception.RestaurantDetailsNotFoundException;
import app.exception.RestaurantTableNotFoundException;
import app.exception.TimeSlotNotFoundException;
import app.service.CloudinaryImageDeleteService;

import app.service.VendorDiningRegistrationService;
import app.util.CloudinaryImageUtil;
import app.util.CloudinaryImageUtil.CloudinaryAsset;
import app.util.FileStorageUtil;

@Service
public class VendorDiningRegistrationServiceImpl
        implements VendorDiningRegistrationService {

    private static final Logger logger = LoggerFactory.getLogger(VendorDiningRegistrationServiceImpl.class);

    @Autowired
    private VendorDiningRegistrationDaoImpl vendorDiningRegistrationDao;

    @Autowired
    private CloudinaryImageUtil cloudinaryImageUtil;

    @Autowired
    private CloudinaryImageDeleteService cloudinaryImageDeleteService;

    @Autowired
    private FileStorageUtil fileStorageUtil;

    private static final List<String> DAYS = Arrays.stream(DayOfWeek.values())
            .map(Enum::name)
            .collect(Collectors.toList());

    // ==========================================
    // 1. CREATE OFFER
    // ==========================================

    @Override
    @Transactional
    public OfferResponse createOffer(String vendorId, OfferRequest request) {

        validateVendorId(vendorId);
        validateRequest(request);

        // Check whether the event belongs to this vendor
        boolean eventExists = vendorDiningRegistrationDao.existsEventForVendor(
                request.getId(), vendorId);

        if (!eventExists) {
            throw new InvalidDiningRequestException(
                    "Event does not belong to this vendor");
        }

        String offerId = generateOfferId();
        LocalDateTime now = LocalDateTime.now();

        Offer offer = new Offer();

        offer.setOfferId(offerId);
        offer.setId(request.getId());
        offer.setOfferTitle(request.getOfferTitle().trim());
        offer.setOfferDescription(request.getOfferDescription());
        offer.setStartDate(request.getStartDate() != null ? request.getStartDate().atStartOfDay() : null);
        offer.setEndDate(request.getEndDate() != null ? request.getEndDate().atStartOfDay() : null);
        offer.setStartTime(request.getStartTime());
        offer.setEndTime(request.getEndTime());

        offer.setValidAllDay(
                request.getValidAllDay() != null
                        ? request.getValidAllDay()
                        : false);

        offer.setSlotsLeft(request.getSlotsLeft());

        offer.setBookingRequired(
                request.getBookingRequired() != null
                        ? request.getBookingRequired()
                        : false);

        offer.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : "ACTIVE");

        offer.setCreatedAt(now);
        offer.setCreatedBy(vendorId);

        boolean saved = vendorDiningRegistrationDao.saveOffer(offer);

        if (!saved) {
            throw new DiningOperationException(
                    "Failed to create offer");
        }

        return convertToResponse(offer);
    }

    // ==========================================
    // 2. GET ALL OFFERS
    // ==========================================

    @Override
    public List<OfferResponse> getAllOffers(String vendorId) {

        validateVendorId(vendorId);

        List<Offer> offers = vendorDiningRegistrationDao.getAllOffers(vendorId);

        return offers.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // 3. GET OFFER BY ID
    // ==========================================

    @Override
    public OfferResponse getOfferById(
            String offerId, String vendorId) {

        validateOfferId(offerId);
        validateVendorId(vendorId);

        Offer offer = vendorDiningRegistrationDao.getOfferById(
                offerId, vendorId);

        if (offer == null) {
            throw new OfferNotFoundException(
                    "Offer not found");
        }

        return convertToResponse(offer);
    }

    // ==========================================
    // 4. UPDATE OFFER
    // ==========================================

    @Override
    @Transactional
    public OfferResponse updateOffer(
            String offerId,
            String vendorId,
            OfferRequest request) {

        validateOfferId(offerId);
        validateVendorId(vendorId);
        validateRequest(request);

        Offer existingOffer = vendorDiningRegistrationDao.getOfferById(
                offerId, vendorId);

        if (existingOffer == null) {
            throw new OfferNotFoundException(
                    "Offer not found");
        }

        existingOffer.setOfferTitle(
                request.getOfferTitle().trim());

        existingOffer.setOfferDescription(
                request.getOfferDescription());

        existingOffer.setStartDate(request.getStartDate() != null ? request.getStartDate().atStartOfDay() : null);
        existingOffer.setEndDate(request.getEndDate() != null ? request.getEndDate().atStartOfDay() : null);
        existingOffer.setStartTime(request.getStartTime());
        existingOffer.setEndTime(request.getEndTime());

        existingOffer.setValidAllDay(
                request.getValidAllDay() != null
                        ? request.getValidAllDay()
                        : false);

        existingOffer.setSlotsLeft(request.getSlotsLeft());

        existingOffer.setBookingRequired(
                request.getBookingRequired() != null
                        ? request.getBookingRequired()
                        : false);

        existingOffer.setStatus(request.getStatus());
        existingOffer.setUpdatedAt(LocalDateTime.now());
        existingOffer.setUpdatedBy(vendorId);

        boolean updated = vendorDiningRegistrationDao.updateOffer(
                existingOffer, vendorId);

        if (!updated) {
            throw new DiningOperationException(
                    "Failed to update offer");
        }

        return convertToResponse(existingOffer);
    }

    // ==========================================
    // 5. DELETE OFFER
    // ==========================================

    @Override
    @Transactional
    public boolean deleteOffer(
            String offerId, String vendorId) {

        validateOfferId(offerId);
        validateVendorId(vendorId);

        Offer existingOffer = vendorDiningRegistrationDao.getOfferById(
                offerId, vendorId);

        if (existingOffer == null) {
            throw new OfferNotFoundException(
                    "Offer not found");
        }

        boolean deleted = vendorDiningRegistrationDao.deleteOffer(
                offerId, vendorId);

        if (!deleted) {
            throw new DiningOperationException(
                    "Failed to delete offer");
        }

        return true;
    }

    // ==========================================
    // 6. GET RESTAURANT DETAILS
    // ==========================================

    @Override
    public RestaurantDetails getRestaurantDetails(String vendorId) {

        validateVendorId(vendorId);

        RestaurantDetails details = vendorDiningRegistrationDao.getRestaurantDetails(vendorId);

        if (details == null) {
            throw new RestaurantDetailsNotFoundException(
                    "Restaurant details not found");
        }

        if (cloudinaryImageUtil != null && details.getMenuImages() != null) {
            details.setMenuImages(cloudinaryImageUtil.toSignedUrls(details.getMenuImages()));
        }

        return details;
    }

    @Override
    @Transactional
    public RestaurantDetails createRestaurantDetails(
            String vendorId,
            RestaurantDetailsRequest request) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Vendor ID is required");
        }

        if (request.getCuisine() == null || request.getCuisine().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Cuisine is required");
        }

        if (request.getFacilities() == null || request.getFacilities().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Facilities are required");
        }

        boolean exists = vendorDiningRegistrationDao
                .existsRestaurantDetails(vendorId);

        if (exists) {
            throw new DiningConflictException(
                    "Restaurant details already exist for this vendor");
        }

        String latestId = vendorDiningRegistrationDao.getLatestDetailsId();

        String detailsId = generateDetailsId(latestId);

        LocalDateTime now = LocalDateTime.now();

        RestaurantDetails details = new RestaurantDetails();

        details.setDetailsId(detailsId);
        details.setId(vendorId);
        details.setCuisine(request.getCuisine());
        details.setFacilities(request.getFacilities());
        details.setMenuImages(null);
        details.setCreatedAt(now);
        details.setCreatedBy(vendorId);
        details.setUpdatedAt(null);
        details.setUpdatedBy(null);

        boolean saved = vendorDiningRegistrationDao
                .saveRestaurantDetails(details);

        if (!saved) {
            throw new DiningOperationException(
                    "Failed to create restaurant details");
        }

        return details;
    }
    // ==========================================
    // 7. SAVE RESTAURANT DETAILS
    // ==========================================

    @Override
    @Transactional
    public boolean saveRestaurantDetails(RestaurantDetails details) {

        if (details == null) {
            throw new InvalidDiningRequestException(
                    "Restaurant details cannot be empty");
        }

        validateVendorId(details.getId());

        RestaurantDetails existing = vendorDiningRegistrationDao.getRestaurantDetails(
                details.getId());

        if (existing != null) {
            throw new DiningConflictException(
                    "Restaurant details already exist for this vendor");
        }

        String detailsId = generateRestaurantDetailsId();

        LocalDateTime now = LocalDateTime.now();

        details.setDetailsId(detailsId);
        details.setCreatedAt(now);
        details.setCreatedBy(details.getId());
        details.setUpdatedAt(now);
        details.setUpdatedBy(details.getId());

        boolean saved = vendorDiningRegistrationDao.saveRestaurantDetails(details);

        if (!saved) {
            throw new DiningOperationException(
                    "Failed to save restaurant details");
        }

        return true;
    }

    // ==========================================
    // 8. UPDATE CUISINE AND FACILITIES
    // ==========================================

    @Override
    @Transactional
    public void updateCuisineFacilities(RestaurantDetails details) {

        String vendorId = details.getId();

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Vendor ID is required");
        }

        if (details.getCuisine() == null || details.getCuisine().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Cuisine is required");
        }

        if (details.getFacilities() == null || details.getFacilities().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Facilities are required");
        }

        boolean exists = vendorDiningRegistrationDao
                .existsRestaurantDetails(vendorId);

        if (!exists) {
            throw new RestaurantDetailsNotFoundException(
                    "Restaurant details not found for vendor: " + vendorId);
        }

        details.setUpdatedAt(LocalDateTime.now());
        details.setUpdatedBy(vendorId);

        boolean updated = vendorDiningRegistrationDao
                .updateCuisineFacilities(details);

        if (!updated) {
            throw new DiningOperationException(
                    "Failed to update restaurant details");
        }
    }

    // ==========================================
    // 9. UPDATE MENU IMAGES
    // ==========================================

    @Override
    @Transactional
    public MenuImagesResponse uploadMenuImages(
            String vendorId,
            MultipartFile[] files) {

        validateVendorId(vendorId);

        RestaurantDetails details = vendorDiningRegistrationDao
                .getRestaurantDetailsByVendorId(vendorId);

        if (details == null) {
            throw new RestaurantDetailsNotFoundException(
                    "Restaurant details not found for vendor: " + vendorId);
        }

        List<String> uploadedUrls = cloudinaryImageUtil.storeFiles(
                "cityspace/dining/menus/" + vendorId,
                files);

        List<String> mergedUrls = new ArrayList<>();
        if (details.getMenuImages() != null) {
            for (String existingUrl : details.getMenuImages()) {
                if (StringUtils.hasText(existingUrl)) {
                    mergedUrls.add(cloudinaryImageUtil.toStorageUrl(existingUrl));
                }
            }
        }
        mergedUrls.addAll(uploadedUrls);

        details.setMenuImages(mergedUrls);
        details.setUpdatedAt(LocalDateTime.now());
        details.setUpdatedBy(vendorId);

        boolean updated = vendorDiningRegistrationDao.updateMenuImages(details);

        if (!updated) {
            for (String uploadedUrl : uploadedUrls) {
                try {
                    cloudinaryImageDeleteService.deleteFile(uploadedUrl);
                } catch (Exception ignored) {
                }
            }
            throw new DiningOperationException(
                    "Unable to update menu images");
        }

        MenuImagesResponse response = new MenuImagesResponse();
        response.setVendorId(vendorId);
        response.setMenuImages(cloudinaryImageUtil.toSignedUrls(mergedUrls));

        return response;
    }

    @Override
    @Transactional
    public MenuImagesResponse deleteMenuImage(
            String vendorId,
            String imagePath) {

        validateVendorId(vendorId);
        if (!StringUtils.hasText(imagePath)) {
            throw new InvalidDiningRequestException("Menu image path is required");
        }

        RestaurantDetails details = vendorDiningRegistrationDao.getRestaurantDetailsByVendorId(vendorId);

        if (details == null || details.getMenuImages() == null || details.getMenuImages().isEmpty()) {
            throw new RestaurantDetailsNotFoundException(
                    "Menu image not found for vendor: " + vendorId);
        }

        String targetNormalized = cloudinaryImageUtil.toStorageUrl(imagePath.trim());
        CloudinaryAsset targetAsset = CloudinaryImageUtil.parseAsset(imagePath.trim());

        String matchedStoredUrl = null;
        List<String> remainingImages = new ArrayList<>();
        for (String existing : details.getMenuImages()) {
            if (!StringUtils.hasText(existing)) {
                continue;
            }
            if (matchedStoredUrl == null
                    && isSameMenuImage(existing, imagePath.trim(), targetNormalized, targetAsset)) {
                matchedStoredUrl = existing;
                continue;
            }
            remainingImages.add(existing);
        }

        if (matchedStoredUrl == null) {
            throw new RestaurantDetailsNotFoundException(
                    "Menu image not found for vendor: " + vendorId);
        }

        details.setMenuImages(remainingImages);
        details.setUpdatedAt(LocalDateTime.now());
        details.setUpdatedBy(vendorId);

        if (!vendorDiningRegistrationDao.updateMenuImages(details)) {
            throw new DiningOperationException("Unable to delete menu image");
        }

        try {
            if (CloudinaryImageUtil.parseAsset(matchedStoredUrl) != null) {
                cloudinaryImageDeleteService.deleteFile(matchedStoredUrl);
            } else if (fileStorageUtil != null) {
                fileStorageUtil.deleteFile(matchedStoredUrl);
            }
        } catch (RuntimeException ex) {
            logger.warn("Menu image file cleanup warning for {}: {}", matchedStoredUrl, ex.getMessage());
        }

        MenuImagesResponse response = new MenuImagesResponse();
        response.setVendorId(vendorId);
        response.setMenuImages(cloudinaryImageUtil.toSignedUrls(remainingImages));
        return response;
    }

    private static boolean isSameMenuImage(
            String existing,
            String rawInput,
            String normalizedInput,
            CloudinaryAsset targetAsset) {
        if (existing.equals(rawInput) || existing.equals(normalizedInput)) {
            return true;
        }
        if (targetAsset != null) {
            CloudinaryAsset existingAsset = CloudinaryImageUtil.parseAsset(existing);
            if (existingAsset != null && existingAsset.publicId().equals(targetAsset.publicId())) {
                return true;
            }
        }
        String cleanExisting = existing.replace("\\", "/");
        String cleanInput = rawInput.replace("\\", "/");
        return cleanExisting.endsWith("/" + cleanInput) || cleanInput.endsWith("/" + cleanExisting);
    }

    // ==========================================
    // 10. OFFER ID GENERATION
    // ==========================================

    private String generateOfferId() {

        String latestId = vendorDiningRegistrationDao.getLatestOfferId();

        if (latestId == null || latestId.trim().isEmpty()) {
            return "CSOF001";
        }

        Matcher matcher = Pattern.compile("^CSOF(\\d+)$")
                .matcher(latestId);

        if (!matcher.matches()) {
            throw new DiningOperationException(
                    "Invalid Offer ID format: " + latestId);
        }

        int number = Integer.parseInt(matcher.group(1));

        return String.format("CSOF%03d", number + 1);
    }

    // ==========================================
    // 11. RESTAURANT DETAILS ID GENERATION
    // ==========================================

    private String generateRestaurantDetailsId() {

        String latestId = vendorDiningRegistrationDao.getLatestDetailsId();

        if (latestId == null || latestId.trim().isEmpty()) {
            return "CSRD001";
        }

        Matcher matcher = Pattern.compile("^CSRD(\\d+)$")
                .matcher(latestId);

        if (!matcher.matches()) {
            throw new DiningOperationException(
                    "Invalid Restaurant Details ID format: " + latestId);
        }

        int number = Integer.parseInt(matcher.group(1));

        return String.format("CSRD%03d", number + 1);
    }

    // ==========================================
    // 12. REQUEST VALIDATION
    // ==========================================

    private void validateRequest(OfferRequest request) {

        if (request == null) {
            throw new InvalidDiningRequestException(
                    "Offer request cannot be empty");
        }

        validateVendorId(request.getId());

        if (request.getOfferTitle() == null
                || request.getOfferTitle().trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Offer title is required");
        }

        if (request.getStartDate() == null
                || request.getEndDate() == null) {

            throw new InvalidDiningRequestException(
                    "Start date and end date are required");
        }

        if (request.getStartDate().isAfter(request.getEndDate())) {

            throw new InvalidDiningRequestException(
                    "Start date cannot be after end date");
        }

        if (request.getSlotsLeft() != null
                && request.getSlotsLeft() < 0) {

            throw new InvalidDiningRequestException(
                    "Slots left cannot be negative");
        }

        if (Boolean.TRUE.equals(request.getValidAllDay())) {

            // All-day offer does not require time values.

        } else {

            if (request.getStartTime() == null
                    || request.getEndTime() == null) {

                throw new InvalidDiningRequestException(
                        "Start time and end time are required");
            }

            if (request.getStartTime().isAfter(
                    request.getEndTime())) {

                throw new InvalidDiningRequestException(
                        "Start time cannot be after end time");
            }
        }

        if (request.getStatus() != null
                && !request.getStatus().equalsIgnoreCase("ACTIVE")
                && !request.getStatus().equalsIgnoreCase("INACTIVE")) {

            throw new InvalidDiningRequestException(
                    "Status must be ACTIVE or INACTIVE");
        }
    }

    // ==========================================
    // 13. VENDOR ID VALIDATION
    // ==========================================

    private void validateVendorId(String vendorId) {

        if (vendorId == null
                || vendorId.trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Vendor ID is required");
        }
    }

    // ==========================================
    // 14. OFFER ID VALIDATION
    // ==========================================

    private void validateOfferId(String offerId) {

        if (offerId == null
                || offerId.trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Offer ID is required");
        }
    }

    // ==========================================
    // 15. ENTITY TO RESPONSE CONVERSION
    // ==========================================

    private OfferResponse convertToResponse(Offer offer) {

        OfferResponse response = new OfferResponse();

        response.setOfferId(offer.getOfferId());
        response.setId(offer.getId());
        response.setOfferTitle(offer.getOfferTitle());
        response.setOfferDescription(
                offer.getOfferDescription());

        response.setStartDate(offer.getStartDate() != null ? offer.getStartDate().toLocalDate() : null);
        response.setEndDate(offer.getEndDate() != null ? offer.getEndDate().toLocalDate() : null);

        response.setStartTime(offer.getStartTime());
        response.setEndTime(offer.getEndTime());

        response.setValidAllDay(offer.getValidAllDay());
        response.setSlotsLeft(offer.getSlotsLeft());
        response.setBookingRequired(
                offer.getBookingRequired());

        response.setStatus(offer.getStatus());
        response.setCreatedAt(offer.getCreatedAt());

        return response;
    }

    // ==========================================
    // 16. CREATE TABLE
    // ==========================================

    @Override
    @Transactional
    public boolean createTable(RestaurantTable restaurantTable) {

        validateTableRequest(restaurantTable);

        String tableId = generateTableId();

        restaurantTable.setTableId(tableId);

        boolean saved = vendorDiningRegistrationDao.saveTable(restaurantTable);

        if (!saved) {
            throw new DiningOperationException(
                    "Failed to create restaurant table");
        }

        return true;
    }

    // ==========================================
    // 17. GET ALL TABLES
    // ==========================================

    @Override
    public List<RestaurantTable> getAllTables(String vendorId) {

        validateVendorId(vendorId);

        return vendorDiningRegistrationDao.getAllTables(vendorId);
    }

    // ==========================================
    // 18. GET TABLE BY ID
    // ==========================================

    @Override
    public RestaurantTable getTableById(
            String tableId,
            String vendorId) {

        validateTableId(tableId);
        validateVendorId(vendorId);

        RestaurantTable restaurantTable = vendorDiningRegistrationDao.getTableById(
                tableId, vendorId);

        if (restaurantTable == null) {
            throw new RestaurantTableNotFoundException(
                    "Restaurant table not found");
        }

        return restaurantTable;
    }

    // ==========================================
    // 19. UPDATE TABLE
    // ==========================================

    @Override
    @Transactional
    public boolean updateTable(
            String tableId,
            String vendorId,
            RestaurantTable restaurantTable) {

        validateTableId(tableId);
        validateVendorId(vendorId);
        validateTableRequest(restaurantTable);

        RestaurantTable existingTable = vendorDiningRegistrationDao.getTableById(
                tableId, vendorId);

        if (existingTable == null) {
            throw new RestaurantTableNotFoundException(
                    "Restaurant table not found");
        }

        existingTable.setTableNumber(
                restaurantTable.getTableNumber().trim());

        existingTable.setCapacity(
                restaurantTable.getCapacity());

        existingTable.setZoneName(
                restaurantTable.getZoneName());

        existingTable.setTableStatus(
                restaurantTable.getTableStatus());

        boolean updated = vendorDiningRegistrationDao.updateTable(existingTable);

        if (!updated) {
            throw new DiningOperationException(
                    "Failed to update restaurant table");
        }

        return true;
    }

    // ==========================================
    // 20. DELETE TABLE
    // ==========================================

    @Override
    @Transactional
    public boolean deleteTable(
            String tableId,
            String vendorId) {

        validateTableId(tableId);
        validateVendorId(vendorId);

        RestaurantTable existingTable = vendorDiningRegistrationDao.getTableById(
                tableId, vendorId);

        if (existingTable == null) {
            throw new RestaurantTableNotFoundException(
                    "Restaurant table not found");
        }

        boolean deleted = vendorDiningRegistrationDao.deleteTable(
                tableId, vendorId);

        if (!deleted) {
            throw new DiningOperationException(
                    "Failed to delete restaurant table");
        }

        return true;
    }

    // ==========================================
    // 21. TABLE ID GENERATION
    // ==========================================

    private String generateTableId() {

        String latestId = vendorDiningRegistrationDao.getLatestTableId();

        if (latestId == null || latestId.trim().isEmpty()) {
            return "CSTB001";
        }

        Matcher matcher = Pattern.compile("^CSTB(\\d+)$")
                .matcher(latestId);

        if (!matcher.matches()) {
            throw new DiningOperationException(
                    "Invalid Table ID format: " + latestId);
        }

        int number = Integer.parseInt(matcher.group(1));

        return String.format("CSTB%03d", number + 1);
    }

    // ==========================================
    // 22. TABLE REQUEST VALIDATION
    // ==========================================

    private void validateTableRequest(
            RestaurantTable restaurantTable) {

        if (restaurantTable == null) {
            throw new InvalidDiningRequestException(
                    "Restaurant table request cannot be empty");
        }

        validateVendorId(restaurantTable.getVendorId());

        if (restaurantTable.getTableNumber() == null
                || restaurantTable.getTableNumber().trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Table number is required");
        }

        if (restaurantTable.getCapacity() <= 0) {
            throw new InvalidDiningRequestException(
                    "Seats must be greater than zero");
        }

        if (restaurantTable.getZoneName() == null
                || restaurantTable.getZoneName().trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Seating zone is required");
        }

        if (restaurantTable.getTableStatus() == null
                || restaurantTable.getTableStatus().trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Table status is required");
        }

        String status = restaurantTable.getTableStatus().trim();

        if (!status.equalsIgnoreCase("AVAILABLE")
                && !status.equalsIgnoreCase("RESERVED")) {

            throw new InvalidDiningRequestException(
                    "Status must be AVAILABLE or RESERVED");
        }
    }

    // ==========================================
    // 23. TABLE ID VALIDATION
    // ==========================================

    private void validateTableId(String tableId) {

        if (tableId == null
                || tableId.trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Table ID is required");
        }
    }

    // ==========================================
    // 24. SAVE OPENING HOURS
    // ==========================================

    @Override
    @Transactional
    public boolean saveOpeningHours(
            String vendorId,
            List<TimeSlot> openingHours) {

        validateVendorId(vendorId);

        if (openingHours == null || openingHours.isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Opening hours cannot be empty");
        }

        for (TimeSlot timeSlot : openingHours) {

            if (timeSlot == null) {
                throw new InvalidDiningRequestException(
                        "Opening hours entry cannot be null");
            }

            String day = validateDay(timeSlot.getDayOfWeek());

            timeSlot.setVendorId(vendorId);
            timeSlot.setDayOfWeek(day);

            validateTimeSlot(timeSlot);

            TimeSlot existingSlot = vendorDiningRegistrationDao.getOpeningHoursByDay(
                    vendorId,
                    day);

            if (existingSlot != null) {

                timeSlot.setSlotId(existingSlot.getSlotId());

                boolean updated = vendorDiningRegistrationDao.updateOpeningHours(
                        timeSlot);

                if (!updated) {
                    throw new DiningOperationException(
                            "Failed to update opening hours for " + day);
                }

            } else {

                timeSlot.setSlotId(generateSlotId());

                boolean saved = vendorDiningRegistrationDao.saveOpeningHours(
                        timeSlot);

                if (!saved) {
                    throw new DiningOperationException(
                            "Failed to save opening hours for " + day);
                }
            }
        }

        return true;
    }

    // ==========================================
    // 25. GET ALL OPENING HOURS
    // ==========================================

    @Override
    public List<TimeSlot> getOpeningHours(String vendorId) {

        validateVendorId(vendorId);

        return vendorDiningRegistrationDao.getOpeningHours(vendorId);
    }

    // ==========================================
    // 26. GET OPENING HOURS BY DAY
    // ==========================================

    @Override
    public TimeSlot getOpeningHoursByDay(
            String vendorId,
            String dayOfWeek) {

        validateVendorId(vendorId);

        String day = validateDay(dayOfWeek);

        TimeSlot timeSlot = vendorDiningRegistrationDao.getOpeningHoursByDay(
                vendorId,
                day);

        if (timeSlot == null) {
            throw new OpeningHoursNotFoundException(
                    "Opening hours not found for " + day);
        }

        return timeSlot;
    }

    // ==========================================
    // 27. UPDATE OPENING HOURS
    // ==========================================

    @Override
    @Transactional
    public boolean updateOpeningHours(TimeSlot timeSlot) {

        if (timeSlot == null) {
            throw new InvalidDiningRequestException(
                    "Opening hours details are required");
        }

        validateVendorId(timeSlot.getVendorId());

        String day = validateDay(timeSlot.getDayOfWeek());

        timeSlot.setDayOfWeek(day);

        validateTimeSlot(timeSlot);

        TimeSlot existingSlot = vendorDiningRegistrationDao.getOpeningHoursByDay(
                timeSlot.getVendorId(),
                day);

        if (existingSlot == null) {
            throw new OpeningHoursNotFoundException(
                    "Opening hours not found for " + day);
        }

        timeSlot.setSlotId(existingSlot.getSlotId());

        boolean updated = vendorDiningRegistrationDao.updateOpeningHours(timeSlot);

        if (!updated) {
            throw new DiningOperationException(
                    "Failed to update opening hours");
        }

        return true;
    }

    @Override
    public List<TimeSlot> getDiningSlots(String vendorId) {
        validateVendorId(vendorId);
        return vendorDiningRegistrationDao.getDiningSlots(vendorId);
    }

    @Override
    @Transactional
    public TimeSlot createDiningSlot(String vendorId, TimeSlot timeSlot) {
        validateVendorId(vendorId);
        if (timeSlot == null) {
            throw new InvalidDiningRequestException("Time slot details are required");
        }

        validateDiningBookingSlot(timeSlot);

        TimeSlot slot = new TimeSlot();
        slot.setSlotId(generateSlotId());
        slot.setVendorId(vendorId.trim());
        slot.setDayOfWeek("SLOT");
        slot.setSlotDate(timeSlot.getSlotDate());
        slot.setSlotStartTime(timeSlot.getSlotStartTime());
        slot.setSlotEndTime(timeSlot.getSlotEndTime());
        slot.setStatus(timeSlot.getStatus());

        if (!vendorDiningRegistrationDao.saveDiningSlot(slot)) {
            throw new DiningOperationException("Failed to create dining slot");
        }
        return slot;
    }

    @Override
    @Transactional
    public TimeSlot updateDiningSlot(String slotId, String vendorId, TimeSlot timeSlot) {
        validateVendorId(vendorId);
        if (slotId == null || slotId.trim().isEmpty()) {
            throw new InvalidDiningRequestException("Slot ID is required");
        }
        if (timeSlot == null) {
            throw new InvalidDiningRequestException("Time slot details are required");
        }

        TimeSlot existing = vendorDiningRegistrationDao.getDiningSlotById(slotId.trim(), vendorId.trim());
        if (existing == null) {
            throw new TimeSlotNotFoundException("Dining time slot not found");
        }

        validateDiningBookingSlot(timeSlot);

        existing.setSlotDate(timeSlot.getSlotDate());
        existing.setSlotStartTime(timeSlot.getSlotStartTime());
        existing.setSlotEndTime(timeSlot.getSlotEndTime());
        existing.setStatus(timeSlot.getStatus());

        if (!vendorDiningRegistrationDao.updateDiningSlot(existing)) {
            throw new DiningOperationException("Failed to update dining slot");
        }
        return existing;
    }

    @Override
    @Transactional
    public boolean deleteDiningSlot(String slotId, String vendorId) {
        validateVendorId(vendorId);
        if (slotId == null || slotId.trim().isEmpty()) {
            throw new InvalidDiningRequestException("Slot ID is required");
        }

        TimeSlot existing = vendorDiningRegistrationDao.getDiningSlotById(slotId.trim(), vendorId.trim());
        if (existing == null) {
            throw new TimeSlotNotFoundException("Dining time slot not found");
        }

        if (!vendorDiningRegistrationDao.deleteDiningSlot(slotId.trim(), vendorId.trim())) {
            throw new DiningOperationException("Failed to delete dining slot");
        }
        return true;
    }

    private void validateDiningBookingSlot(TimeSlot timeSlot) {
        String status = timeSlot.getStatus();
        if (status == null || status.trim().isEmpty()) {
            status = "ACTIVE";
        } else {
            status = status.trim().toUpperCase();
        }
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw new InvalidDiningRequestException("Slot status must be ACTIVE or INACTIVE");
        }
        timeSlot.setStatus(status);

        if (timeSlot.getSlotDate() != null && !timeSlot.getSlotDate().trim().isEmpty()) {
            try {
                LocalDate parsedDate = LocalDate.parse(timeSlot.getSlotDate().trim());

                // Validate that the selected date is not in the past
                if (parsedDate.isBefore(LocalDate.now())) {
                    throw new InvalidDiningRequestException(
                            "Cannot create a time slot for a past date. Please select today or a future date.");
                }

                timeSlot.setSlotDate(parsedDate.toString());

            } catch (DateTimeParseException e) {
                throw new InvalidDiningRequestException(
                        "Invalid date format. Use yyyy-MM-dd format");
            }
        } else {
            timeSlot.setSlotDate(null);
        }

        if (timeSlot.getSlotStartTime() == null || timeSlot.getSlotStartTime().trim().isEmpty()
                || timeSlot.getSlotEndTime() == null || timeSlot.getSlotEndTime().trim().isEmpty()) {
            throw new InvalidDiningRequestException("Start time and end time are required");
        }

        try {
            LocalTime startTime = LocalTime.parse(timeSlot.getSlotStartTime().trim());
            LocalTime endTime = LocalTime.parse(timeSlot.getSlotEndTime().trim());
            if (!startTime.isBefore(endTime)) {
                throw new InvalidDiningRequestException("Start time must be before end time");
            }
            timeSlot.setSlotStartTime(startTime.toString());
            timeSlot.setSlotEndTime(endTime.toString());
        } catch (DateTimeParseException e) {
            throw new InvalidDiningRequestException("Invalid time format. Use HH:mm format");
        }
    }

    // ==========================================
    // 28. GENERATE SLOT ID
    // ==========================================

    private String generateSlotId() {

        String latestSlotId = vendorDiningRegistrationDao.getLatestSlotId();

        if (latestSlotId == null || latestSlotId.trim().isEmpty()) {
            return "CSTS001";
        }

        Pattern pattern = Pattern.compile("^CSTS(\\d+)$");
        Matcher matcher = pattern.matcher(latestSlotId);

        if (!matcher.matches()) {
            throw new DiningOperationException(
                    "Invalid slot ID format: " + latestSlotId);
        }

        int nextId = Integer.parseInt(matcher.group(1)) + 1;

        return String.format("CSTS%03d", nextId);
    }

    // ==========================================
    // 29. VALIDATE DAY OF WEEK USING ENUM
    // ==========================================

    private String validateDay(String dayOfWeek) {

        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Day of week is required");
        }

        try {
            return DayOfWeek.valueOf(
                    dayOfWeek.trim().toUpperCase()).name();

        } catch (IllegalArgumentException e) {
            throw new InvalidDiningRequestException(
                    "Invalid day. Allowed values: " + DAYS);
        }
    }

    // ==========================================
    // 30. VALIDATE OPENING AND CLOSING TIME
    // ==========================================

    private void validateTimeSlot(TimeSlot timeSlot) {

        String status = timeSlot.getStatus();

        if (status == null || status.trim().isEmpty()) {
            throw new InvalidDiningRequestException(
                    "Status is required");
        }

        status = status.trim().toUpperCase();

        if (!status.equals("OPEN") && !status.equals("CLOSED")) {
            throw new InvalidDiningRequestException(
                    "Status must be OPEN or CLOSED");
        }

        timeSlot.setStatus(status);

        // If restaurant is closed on this day
        if (status.equals("CLOSED")) {

            timeSlot.setSlotStartTime(null);
            timeSlot.setSlotEndTime(null);

            return;
        }

        // If restaurant is open, both times are required
        if (timeSlot.getSlotStartTime() == null
                || timeSlot.getSlotStartTime().trim().isEmpty()
                || timeSlot.getSlotEndTime() == null
                || timeSlot.getSlotEndTime().trim().isEmpty()) {

            throw new InvalidDiningRequestException(
                    "Opening time and closing time are required");
        }

        try {

            LocalTime startTime = LocalTime.parse(
                    timeSlot.getSlotStartTime().trim());

            LocalTime endTime = LocalTime.parse(
                    timeSlot.getSlotEndTime().trim());

            if (startTime.equals(endTime)) {
                throw new InvalidDiningRequestException(
                        "Opening time and closing time cannot be the same");
            }

            timeSlot.setSlotStartTime(startTime.toString());
            timeSlot.setSlotEndTime(endTime.toString());

        } catch (DateTimeParseException e) {

            throw new InvalidDiningRequestException(
                    "Invalid time format. Use HH:mm format");
        }
    }

    // ==========================================
    // 31. SAVE EVENT
    // ==========================================

    // SAVE EVENT
    @Override
    @Transactional
    public boolean saveEvent(Event event) {

        if (event == null) {
            throw new InvalidDiningRequestException(
                    "Event details cannot be empty");
        }

        // Generate Event ID
        event.setId(generateEventId());

        event.setEventImages(null);

        event.setCreatedAt(LocalDateTime.now());
        event.setCreatedBy(event.getVendorId());

        return vendorDiningRegistrationDao.saveEvent(event);
    }

    // UPLOAD EVENT IMAGES
    // UPDATE EVENT IMAGES

    @Override
    @Transactional
    public Event uploadEventImages(
            String eventId,
            String vendorId,
            MultipartFile[] files) {

        validateVendorId(vendorId);

        if (eventId == null || eventId.isBlank()) {
            throw new InvalidDiningRequestException(
                    "Event ID is required");
        }

        Event existingEvent = vendorDiningRegistrationDao.getEventById(
                eventId, vendorId);

        if (existingEvent == null) {
            throw new EventNotFoundException(
                    "Event not found with ID: " + eventId);
        }

        // Upload images to Cloudinary
        List<String> imageUrls = cloudinaryImageUtil.storeFiles(
                "cityspace/dining/events/" + eventId,
                files);

        // Save Cloudinary URLs in database
        existingEvent.setEventImages(imageUrls);
        existingEvent.setUpdatedAt(LocalDateTime.now());
        existingEvent.setUpdatedBy(vendorId);

        boolean updated = vendorDiningRegistrationDao.updateEventImages(
                existingEvent);

        if (!updated) {
            throw new DiningOperationException(
                    "Unable to update event images");
        }

        existingEvent.setEventImages(cloudinaryImageUtil.toSignedUrls(imageUrls));
        return existingEvent;
    }

    // ==========================================
    // 32. GET ALL EVENTS BY VENDOR
    // ==========================================

    @Override
    public List<Event> getAllEvents(String vendorId) {

        List<Event> events = vendorDiningRegistrationDao.getAllEvents(vendorId);
        if (cloudinaryImageUtil != null) {
            events.forEach(ev -> {
                if (ev != null && ev.getEventImages() != null) {
                    ev.setEventImages(cloudinaryImageUtil.toSignedUrls(ev.getEventImages()));
                }
            });
        }
        return events;
    }

    // ==========================================
    // 33. GET EVENT BY ID AND VENDOR
    // ==========================================

    @Override
    public Event getEventById(String eventId, String vendorId) {

        Event ev = vendorDiningRegistrationDao.getEventById(
                eventId, vendorId);
        if (ev != null && cloudinaryImageUtil != null && ev.getEventImages() != null) {
            ev.setEventImages(cloudinaryImageUtil.toSignedUrls(ev.getEventImages()));
        }
        return ev;
    }

    // ==========================================
    // 34. UPDATE EVENT
    // ==========================================

    @Override
    public boolean updateEvent(Event event) {

        return vendorDiningRegistrationDao.updateEvent(event);
    }

    // ==========================================
    // 35. DELETE EVENT
    // ==========================================

    @Override
    public boolean deleteEvent(String eventId, String vendorId) {

        return vendorDiningRegistrationDao.deleteEvent(
                eventId, vendorId);
    }

    // ==========================================
    // 36. GET BOOKINGS BY VENDOR
    // ==========================================

    @Override
    public List<Booking> getBookingsByVendor(String vendorId) {

        return vendorDiningRegistrationDao.getBookingsByVendor(vendorId);
    }

    // ==========================================
    // 37. GET BOOKINGS BY VENDOR AND DATE
    // ==========================================

    @Override
    public List<Booking> getBookingsByVendorAndDate(
            String vendorId,
            String bookingDate) {

        return vendorDiningRegistrationDao.getBookingsByVendorAndDate(
                vendorId,
                bookingDate);
    }

    // ==========================================
    // 38. GET BOOKING BY ID AND VENDOR
    // ==========================================

    @Override
    public Booking getBookingById(
            String bookingId,
            String vendorId) {

        return vendorDiningRegistrationDao.getBookingById(
                bookingId, vendorId);
    }

    // ==========================================
    // 39. GET TABLE ALLOCATIONS BY BOOKING ID
    // ==========================================

    @Override
    public List<BookingTableAllocation> getTableAllocationsByBookingId(
            String bookingId,
            String vendorId) {

        Booking booking = vendorDiningRegistrationDao.getBookingById(
                bookingId,
                vendorId);

        if (booking == null) {
            return Collections.emptyList();
        }

        return vendorDiningRegistrationDao.getTableAllocationsByBookingId(
                bookingId);
    }

    // ==========================================
    // 40. GET DINING OVERVIEW
    // ==========================================

    @Override
    public DiningOverviewResponse getDiningOverview(
            String vendorId,
            LocalDate date) {

        validateVendorId(vendorId);

        if (date == null) {
            date = LocalDate.now();
        }

        DiningOverviewResponse response = new DiningOverviewResponse();

        response.setVendorId(vendorId);
        response.setOverviewDate(date);

        // ==========================================
        // SUMMARY
        // ==========================================

        Summary summary = new Summary();

        summary.setTotalBookings(
                vendorDiningRegistrationDao.getTotalBookings(
                        vendorId, date));

        summary.setTotalTables(
                vendorDiningRegistrationDao.getTotalTables(vendorId));

        summary.setTotalCuisines(
                vendorDiningRegistrationDao.getTotalCuisines(vendorId));

        summary.setTotalFacilities(
                vendorDiningRegistrationDao.getTotalFacilities(vendorId));

        response.setSummary(summary);

        // ==========================================
        // BOOKING STATISTICS
        // ==========================================

        BookingStatistics bookingStatistics = new BookingStatistics();

        Map<String, Integer> statusCounts = vendorDiningRegistrationDao.getBookingStatusCounts(
                vendorId, date);

        bookingStatistics.setPending(
                statusCounts.getOrDefault("PENDING", 0));

        bookingStatistics.setConfirmed(
                statusCounts.getOrDefault("CONFIRMED", 0));

        bookingStatistics.setCancelled(
                statusCounts.getOrDefault("CANCELLED", 0));

        // ==========================================
        // WEEKLY BOOKING STATISTICS
        // ==========================================

        LocalDate startDate = date.with(DayOfWeek.MONDAY);
        LocalDate endDate = date.with(DayOfWeek.SUNDAY);

        Map<LocalDate, Integer> weeklyData = vendorDiningRegistrationDao.getWeeklyBookings(
                vendorId,
                startDate,
                endDate);

        ArrayList<WeeklyBooking> weeklyBookings = new ArrayList<>();

        for (LocalDate currentDate = startDate; !currentDate.isAfter(endDate); currentDate = currentDate.plusDays(1)) {

            WeeklyBooking weeklyBooking = new WeeklyBooking();

            weeklyBooking.setDate(currentDate);

            weeklyBooking.setDay(
                    currentDate.getDayOfWeek().getDisplayName(
                            TextStyle.FULL,
                            Locale.ENGLISH));

            weeklyBooking.setCount(
                    weeklyData.getOrDefault(currentDate, 0));

            weeklyBookings.add(weeklyBooking);
        }

        bookingStatistics.setWeeklyBookings(weeklyBookings);

        response.setBookingStatistics(bookingStatistics);

        // ==========================================
        // RESTAURANT STATISTICS
        // ==========================================

        RestaurantStatistics restaurantStatistics = new RestaurantStatistics();

        restaurantStatistics.setTotalMenuImages(
                vendorDiningRegistrationDao.getTotalMenuImages(vendorId));

        response.setRestaurantStatistics(restaurantStatistics);

        // ==========================================
        // OFFER STATISTICS
        // ==========================================

        OfferStatistics offerStatistics = new OfferStatistics();

        offerStatistics.setTotalOffers(
                vendorDiningRegistrationDao.getTotalOffers(vendorId));

        offerStatistics.setActiveOffers(
                vendorDiningRegistrationDao.getActiveOffers(
                        vendorId, date));

        offerStatistics.setExpiredOffers(
                vendorDiningRegistrationDao.getExpiredOffers(
                        vendorId, date));

        response.setOfferStatistics(offerStatistics);

        return response;
    }

    // ==========================================
    // 41. GET DINING SETTINGS
    // ==========================================

    @Override
    public DiningSettingsResponse getDiningSettings(String vendorId) {

        validateVendorId(vendorId);

        Vendor vendor = vendorDiningRegistrationDao.getVendorById(vendorId);

        if (vendor == null) {
            return null;
        }

        Event event = vendorDiningRegistrationDao.getLatestEventByVendorId(
                vendorId);

        DiningSettingsResponse response = new DiningSettingsResponse();

        response.setVendorId(vendorId);

        // ==========================================
        // CONTACT INFORMATION
        // ==========================================

        ContactInformation contact = new ContactInformation();

        contact.setEmail(vendor.getVendorEmail());

        contact.setPhoneNumber(
                event != null ? event.getPhoneNo() : null);

        response.setContactInformation(contact);

        // ==========================================
        // BUSINESS LOCATION
        // ==========================================

        BusinessLocation location = new BusinessLocation();

        location.setAddress(
                event != null ? event.getEventLocation() : null);

        response.setBusinessLocation(location);

        // ==========================================
        // BUSINESS HOURS
        // ==========================================

        List<TimeSlot> businessHours = vendorDiningRegistrationDao.getOpeningHours(vendorId);

        response.setBusinessHours(businessHours);

        // ==========================================
        // DASHBOARD ACCESS
        // ==========================================

        DashboardAccess dashboardAccess = new DashboardAccess();

        dashboardAccess.setAccountStatus(vendor.getStatus());

        dashboardAccess.setMessage(
                "This workspace shows only your dining account.");

        response.setDashboardAccess(dashboardAccess);

        return response;
    }

    private String generateDetailsId(String latestId) {

        if (latestId == null) {
            return "CSRD001";
        }

        int number = Integer.parseInt(latestId.substring(4));

        return String.format("CSRD%03d", number + 1);
    }

    private String generateEventId() {

        String latestId = vendorDiningRegistrationDao.getLatestEventId();

        int nextNumber = 1;

        if (latestId != null) {
            nextNumber = Integer.parseInt(latestId.substring(5)) + 1;
        }

        return String.format("CSEVT%05d", nextNumber);
    }
}
