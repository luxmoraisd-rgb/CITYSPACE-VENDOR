package app.service.impl;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventDto;
import app.entity.Event;
import app.service.CloudinaryImageDeleteService;
import app.service.EventService;
import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventServiceImpl.class);

    private final EventDao dao;
    private final EventSettingsDao settings;
    private final CloudinaryImageUtil uploads;
    private final CloudinaryImageDeleteService cloudinaryDelete;

    private static final String IMAGE_TYPE = "banner";

    @Override
    public List<EventDto> list(String vendorId, String eventId) {
        vendor(settings, vendorId, false);
        return dao.findAll(vendorId, eventId)
                .stream()
                .map(event -> {
                    EventDto dto = copy(event, new EventDto());
                    dto.setEventId(event.getId());
                    dto.setEventImages(uploads.toSignedUrls(dto.getEventImages()));
                    if (StringUtils.hasText(dto.getArtistImage())) {
                        dto.setArtistImage(uploads.toSignedUrl(dto.getArtistImage()));
                    }
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public String add(String vendorId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        vendor(settings, vendorId, true);

        Event event = copy(dto, new Event());
        event.setId(dao.nextEventId());
        event.setVendorId(vendorId);
        event.setArtistImage(null);

        validateEvent(event);

        List<String> imageUrls = uploadBannerImages(vendorId, event.getId(), files);
        event.setEventImages(imageUrls);

        changed(dao.add(vendorId, event));
        return event.getId();
    }

    @Override
    @Transactional
    public String update(String vendorId, String eventId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        text(eventId, "eventId");
        vendor(settings, vendorId, true);

        Event event = lock(dao, vendorId, eventId);

        BeanUtils.copyProperties(
                dto,
                event,
                "id",
                "eventId",
                "vendorId",
                "userId",
                "eventImages",
                "createdAt",
                "createdBy",
                "updatedAt",
                "updatedBy",
                "rating",
                "mostVisited",
                "artistImage",
                "artistName",
                "artistBio",
                "artistHighlights",
                "vipMultiplier",
                "premiumMultiplier"
        );

        validateEvent(event);

        if (files != null && !files.isEmpty()) {
            List<String> newImages = uploadBannerImages(vendorId, eventId, files);
            event.setEventImages(newImages);
        } else if (dto.getEventImages() != null) {
            event.setEventImages(uploads.toStorageUrls(dto.getEventImages()));
        }

        changed(dao.update(vendorId, event));
        return eventId;
    }

    @Override
    @Transactional
    public void delete(String vendorId, String eventId) {
        text(eventId, "eventId");
        vendor(settings, vendorId, true);

        Event existing = found(dao.lockEventForDelete(vendorId, eventId));

        if (dao.countEventBookings(vendorId, eventId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event cannot be permanently deleted because booking history exists");
        }

        List<String> artistPaths = dao.findArtistImagePaths(vendorId, eventId);
        List<String> photoPaths = dao.findPhotoPaths(vendorId, eventId);

        dao.deleteEventChildren(vendorId, eventId);

        if (dao.delete(vendorId, eventId) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event deletion failed");
        }

        if (existing.getEventImages() != null) {
            existing.getEventImages().forEach(this::deleteCloudinaryQuietly);
        }
        if (artistPaths != null) {
            artistPaths.forEach(this::deleteCloudinaryQuietly);
        }
        if (photoPaths != null) {
            photoPaths.forEach(this::deleteCloudinaryQuietly);
        }
    }

    @Override
    @Transactional
    public String save(String vendorId, String eventId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        require(
                dto.getEventId() == null || Objects.equals(dto.getEventId(), eventId),
                "Body ID must match the query parameter; omit both IDs for create");

        if (eventId == null) {
            return add(vendorId, dto, files);
        }

        require(!eventId.isBlank(), "Invalid eventId");
        return update(vendorId, eventId, dto, files);
    }

    private List<String> uploadBannerImages(String vendorId, String eventId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }

        validateFiles(files);

        require(vendorId != null && vendorId.matches("[a-zA-Z0-9_-]+"), "Invalid vendorId");
        require(eventId != null && eventId.matches("[a-zA-Z0-9_-]+"), "Invalid eventId");

        String folderName = "vendors/" + vendorId + "/events/" + eventId + "/" + IMAGE_TYPE;
        MultipartFile[] imageFiles = files.toArray(new MultipartFile[0]);
        List<String> imageUrls = uploads.storeFiles(folderName, imageFiles);

        require(imageUrls != null && imageUrls.size() == files.size(), "Cloudinary image upload failed");
        return imageUrls;
    }

    private void validateFiles(List<MultipartFile> files) {
        require(files != null && !files.isEmpty(), "Files required");
        require(files.stream().allMatch(file -> file != null && !file.isEmpty()), "Empty file is not allowed");
    }

    private void validateEvent(Event event) {
        text(event.getEventName(), "eventName");
        text(event.getCategoryName(), "categoryName");
        require(event.getDurationMinutes() != null && event.getDurationMinutes() > 0, "Duration must be positive");
        require(event.getAgeLimit() == null || event.getAgeLimit() >= 0, "Invalid age limit");
        date(event.getEventDate());
        time(event.getEventTime());
        price(event.getEventPrice());
        event.setEventStatus(status(event.getEventStatus()));
    }

    private void deleteCloudinaryQuietly(String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        try {
            cloudinaryDelete.deleteFile(url);
        } catch (Exception ex) {
            logger.warn("Failed to delete Cloudinary event image {}: {}", url, ex.getMessage());
        }
    }
}
