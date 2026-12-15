package app.controller;

import java.util.*;
import app.dto.*;
import app.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vendor/events")
public class EventDashboardController {
    private final ObjectMapper objectMapper;

    private <T> T parseRequest(String request, Class<T> type) {
        try {
            T dto = objectMapper.readValue(request, type);

            if (dto == null) {
                throw new IllegalArgumentException("Null JSON");
            }

            return dto;

        } catch (JsonProcessingException | RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request JSON", ex);

        }
    }

    private final EventOverviewService overviewService;
    private final EventBookingService bookingsService;
    private final EventService eventService;
    private final EventTicketCategoryService ticketCategoryService;
    private final EventSlotService slotsService;
    private final EventArtistService artistsService;
    private final EventGuidelinesService guidelinesService;
    private final EventOfferService offersService;
    private final EventPhotoService photosService;
    private final EventSettingsService settingsService;

    public EventDashboardController(
            ObjectMapper objectMapper,
            EventOverviewService overviewService,
            EventBookingService bookingsService,
            EventService eventService,
            EventTicketCategoryService ticketCategoryService,
            EventSlotService slotsService,
            EventArtistService artistsService,
            EventGuidelinesService guidelinesService,
            EventOfferService offersService,
            EventPhotoService photosService,
            EventSettingsService settingsService) {
        this.objectMapper = objectMapper;
        this.overviewService = overviewService;

        this.bookingsService = bookingsService;

        this.eventService = eventService;

        this.ticketCategoryService = ticketCategoryService;

        this.slotsService = slotsService;

        this.artistsService = artistsService;

        this.guidelinesService = guidelinesService;

        this.offersService = offersService;

        this.photosService = photosService;

        this.settingsService = settingsService;
    }

    // Reject blank or malformed numeric IDs instead of treating them as create.
    private Long optionalRecordId(String value) {
        if (value == null) return null;
        try {
            long id = Long.parseLong(value);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid recordId", ex);
        }
    }

    private void requireCreate(String recordId) {
        if (recordId != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "recordId must be omitted when creating a record");
        }
    }

    private String requireUpdate(String recordId) {
        if (recordId == null || recordId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "recordId is required when updating a record");
        }
        return recordId;
    }

    @GetMapping(value = "/overview/list")
    public ApiResponseDto<EventOverviewDto> overviewServiceList(
        @RequestParam(value = "vendorId") String vendorId) {
        return ApiResponseDto.success("Success", overviewService.list(vendorId));
    }

    @GetMapping(value = "/bookings/list")
    public ApiResponseDto<List<EventBookingDto>> bookingsServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", bookingsService.list(vendorId, eventId));
    }

    @GetMapping(value = "/my-events/list")
    public ApiResponseDto<List<EventDto>> eventServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", eventService.list(vendorId, eventId));
    }
    @PostMapping(value = "/my-events/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<String> eventServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestPart("request") String request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        EventDto dto = parseRequest(request, EventDto.class);
        if (dto.getEventId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "eventId must be omitted when creating an event");
        }
        String savedId = eventService.add(vendorId, dto, files);
        return ApiResponseDto.success("Event added successfully", savedId);
    }

    @PutMapping(value = "/my-events/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<String> eventServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestPart("request") String request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        EventDto dto = parseRequest(request, EventDto.class);
        String savedId = eventService.save(vendorId, eventId, dto, files);
        return ApiResponseDto.success("Event updated successfully", savedId);
    }
    @DeleteMapping("/my-events/delete")
    public ApiResponseDto<Void> eventServiceDelete(

            @RequestParam("vendorId")
            String vendorId,

            @RequestParam("eventId")
            String eventId) {

        eventService.delete(
                vendorId,
                eventId
        );

        return ApiResponseDto.success(
                "Event and associated records deleted successfully",
                null
        );
    }

    @GetMapping(value = "/ticket-categories/list")
    public ApiResponseDto<List<EventTicketCategoryDto>> ticketCategoryServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", ticketCategoryService.list(vendorId, eventId));
    }

    @PostMapping(value = "/ticket-categories/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> ticketCategoryServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam(value = "recordId", required = false) String recordId,
            @RequestBody EventTicketCategoryDto dto) {
        requireCreate(recordId);
        String savedId = ticketCategoryService.save(vendorId, eventId, null, dto);
        return ApiResponseDto.success("Ticket category added successfully", savedId);
    }

    @PutMapping(value = "/ticket-categories/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> ticketCategoryServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam("recordId") String recordId,
            @RequestBody EventTicketCategoryDto dto) {
        String savedId = ticketCategoryService.save(vendorId, eventId, requireUpdate(recordId), dto);
        return ApiResponseDto.success("Ticket category updated successfully", savedId);
    }

    @DeleteMapping(value = "/ticket-categories/delete")
    public ApiResponseDto<Void> ticketCategoryServiceDelete(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId,
        @RequestParam(value = "recordId") String recordId) {
        ticketCategoryService.delete(vendorId, eventId, recordId);

        return ApiResponseDto.success("Ticket category deleted successfully", null);
    }

    @GetMapping(value = "/slots/list")
    public ApiResponseDto<List<EventSlotDto>> slotsServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", slotsService.list(vendorId, eventId));
    }

    @PostMapping(value = "/slots/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> slotsServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam(value = "recordId", required = false) String recordId,
            @RequestBody EventSlotDto dto) {
        requireCreate(recordId);
        String savedId = slotsService.save(vendorId, eventId, null, dto);
        return ApiResponseDto.success("Slot added successfully", savedId);
    }

    @PutMapping(value = "/slots/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> slotsServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam("recordId") String recordId,
            @RequestBody EventSlotDto dto) {
        String savedId = slotsService.save(vendorId, eventId, requireUpdate(recordId), dto);
        return ApiResponseDto.success("Slot updated successfully", savedId);
    }

    @DeleteMapping(value = "/slots/delete")
    public ApiResponseDto<Void> slotsServiceDelete(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId,
        @RequestParam(value = "recordId") String recordId) {
        slotsService.delete(vendorId, eventId, recordId);

        return ApiResponseDto.success("Slot deleted successfully", null);
    }

    @GetMapping(value = "/artists/list")
    public ApiResponseDto<List<EventArtistDto>> artistsServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", artistsService.list(vendorId, eventId));
    }

    @PostMapping(value = "/artists/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<Void> artistsServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestParam(value = "eventId", required = false) String eventId,
            @RequestParam(value = "recordId", required = false) String rawRecordId,
            @RequestPart("request") String request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        requireCreate(rawRecordId);
        EventArtistDto dto = parseRequest(request, EventArtistDto.class);
        artistsService.save(vendorId, eventId, null, dto, files);
        return ApiResponseDto.success("Artist added successfully", null);
    }

    @PutMapping(value = "/artists/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<Void> artistsServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam(value = "eventId", required = false) String eventId,
            @RequestParam("recordId") String rawRecordId,
            @RequestPart("request") String request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        Long recordId = optionalRecordId(requireUpdate(rawRecordId));
        EventArtistDto dto = parseRequest(request, EventArtistDto.class);
        artistsService.save(vendorId, eventId, recordId, dto, files);
        return ApiResponseDto.success("Artist updated successfully", null);
    }

    @DeleteMapping(value = "/artists/delete")
    public ApiResponseDto<Void> artistsServiceDelete(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId,
        @RequestParam(value = "recordId") Long recordId) {
        artistsService.delete(vendorId, eventId, recordId);

        return ApiResponseDto.success("Artist deleted successfully", null);
    }

    @GetMapping(value = "/guidelines/list")
    public ApiResponseDto<EventGuidelinesDto> guidelinesServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId) {
        return ApiResponseDto.success("Success", guidelinesService.list(vendorId, eventId));
    }

    @PutMapping(value = "/guidelines/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<Void> guidelinesServiceSave(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId,
        @RequestBody EventGuidelinesDto dto) {
        guidelinesService.save(vendorId, eventId, dto);

        return ApiResponseDto.success("Guidelines saved successfully", null);
    }

    @GetMapping(value = "/offers/list")
    public ApiResponseDto<List<EventOfferDto>> offersServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", offersService.list(vendorId, eventId));
    }

    @PostMapping(value = "/offers/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> offersServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam(value = "recordId", required = false) String recordId,
            @RequestBody EventOfferDto dto) {
        requireCreate(recordId);
        String savedId = offersService.save(vendorId, eventId, null, dto);
        return ApiResponseDto.success("Offer added successfully", savedId);
    }

    @PutMapping(value = "/offers/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<String> offersServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam("recordId") String recordId,
            @RequestBody EventOfferDto dto) {
        String savedId = offersService.save(vendorId, eventId, requireUpdate(recordId), dto);
        return ApiResponseDto.success("Offer updated successfully", savedId);
    }

    @DeleteMapping(value = "/offers/delete")
    public ApiResponseDto<Void> offersServiceDelete(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId,
        @RequestParam(value = "recordId") String recordId) {
        offersService.delete(vendorId, eventId, recordId);

        return ApiResponseDto.success("Offer deleted successfully", null);
    }

    @GetMapping(value = "/photos/list")
    public ApiResponseDto<List<EventPhotoDto>> photosServiceList(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId", required = false) String eventId) {
        return ApiResponseDto.success("Success", photosService.list(vendorId, eventId));
    }

    @PostMapping(value = "/photos/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<Void> photosServiceAdd(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam(value = "recordId", required = false) String rawRecordId,
            @RequestPart("files") List<MultipartFile> files) {
        requireCreate(rawRecordId);
        photosService.save(vendorId, eventId, null, files);
        return ApiResponseDto.success("Photo added successfully", null);
    }

    @PutMapping(value = "/photos/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponseDto<Void> photosServiceUpdate(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("eventId") String eventId,
            @RequestParam("recordId") String rawRecordId,
            @RequestPart("files") List<MultipartFile> files) {
        Long recordId = optionalRecordId(requireUpdate(rawRecordId));
        photosService.save(vendorId, eventId, recordId, files);
        return ApiResponseDto.success("Photo updated successfully", null);
    }

    @DeleteMapping(value = "/photos/delete")
    public ApiResponseDto<Void> photosServiceDelete(
        @RequestParam(value = "vendorId") String vendorId,
        @RequestParam(value = "eventId") String eventId,
        @RequestParam(value = "recordId") Long recordId) {
        photosService.delete(vendorId, eventId, recordId);

        return ApiResponseDto.success("Photo deleted successfully", null);
    }

    @GetMapping(value = "/settings/list")
    public ApiResponseDto<EventSettingsDto> settingsServiceList(
        @RequestParam(value = "vendorId") String vendorId) {
        return ApiResponseDto.success("Success", settingsService.list(vendorId));
    }
}
