package app.service.impl;

import static app.util.EventServiceSupport.changed;
import static app.util.EventServiceSupport.copy;
import static app.util.EventServiceSupport.found;
import static app.util.EventServiceSupport.lock;
import static app.util.EventServiceSupport.require;
import static app.util.EventServiceSupport.text;
import static app.util.EventServiceSupport.vendor;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.EventArtistDao;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventArtistDto;
import app.entity.EventArtist;
import app.service.CloudinaryImageDeleteService;
import app.service.EventArtistService;
import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventArtistServiceImpl implements EventArtistService {

    private static final Logger logger = LoggerFactory.getLogger(EventArtistServiceImpl.class);

    private final EventArtistDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;
    private final CloudinaryImageUtil uploads;
    private final CloudinaryImageDeleteService cloudinaryDelete;

    private static final String IMAGE_TYPE = "artists";

    @Override
    public List<EventArtistDto> list(String vendorId, String eventId) {
        vendor(settings, vendorId, false);
        return dao.findAll(vendorId, eventId)
                .stream()
                .map(artist -> {
                    EventArtistDto dto = copy(artist, new EventArtistDto());
                    dto.setArtistImage(uploads.toSignedUrl(dto.getArtistImage()));
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public void add(String vendorId, String eventId, EventArtistDto dto, List<MultipartFile> files) {
        vendor(settings, vendorId, true);
        boolean hasEventId = StringUtils.hasText(eventId);
        if (hasEventId) {
            lock(events, vendorId, eventId);
        }
        require(dto != null, "Request is required");

        EventArtist artist = copy(dto, new EventArtist());
        artist.setEventId(hasEventId ? eventId.trim() : null);
        artist.setId(null);

        text(artist.getArtistName(), "artistName");
        validateFiles(files);

        String imageUrl = uploadArtistImage(vendorId, hasEventId ? eventId.trim() : "general", files);
        artist.setArtistImage(imageUrl);

        changed(dao.add(vendorId, artist));
        if (hasEventId) {
            events.syncPrimaryArtist(vendorId, eventId.trim());
        }
    }

    @Override
    @Transactional
    public void update(String vendorId, String eventId, Long recordId, EventArtistDto dto, List<MultipartFile> files) {
        vendor(settings, vendorId, true);
        boolean hasEventId = StringUtils.hasText(eventId);
        if (hasEventId) {
            lock(events, vendorId, eventId);
        }
        require(recordId != null && recordId > 0, "Invalid recordId");
        require(dto != null, "Request is required");

        EventArtist oldArtist = found(dao.findById(vendorId, eventId, recordId));
        EventArtist artist = copy(dto, new EventArtist());
        artist.setEventId(hasEventId ? eventId.trim() : oldArtist.getEventId());
        artist.setId(recordId);

        text(artist.getArtistName(), "artistName");
        validateFiles(files);

        String folderEventSegment = StringUtils.hasText(artist.getEventId()) ? artist.getEventId() : "general";
        String imageUrl = uploadArtistImage(vendorId, folderEventSegment, files);
        artist.setArtistImage(imageUrl != null ? imageUrl : oldArtist.getArtistImage());

        changed(dao.update(vendorId, artist));
        if (StringUtils.hasText(artist.getEventId())) {
            events.syncPrimaryArtist(vendorId, artist.getEventId());
        }
    }

    @Override
    @Transactional
    public void delete(String vendorId, String eventId, Long recordId) {
        vendor(settings, vendorId, true);
        boolean hasEventId = StringUtils.hasText(eventId);
        if (hasEventId) {
            lock(events, vendorId, eventId);
        }
        require(recordId != null && recordId > 0, "Invalid recordId");

        EventArtist existing = found(dao.findById(vendorId, eventId, recordId));
        changed(dao.delete(vendorId, eventId, recordId));

        if (StringUtils.hasText(existing.getArtistImage())) {
            try {
                cloudinaryDelete.deleteFile(existing.getArtistImage());
            } catch (Exception ex) {
                logger.warn("Failed to delete Cloudinary artist image {}: {}", existing.getArtistImage(), ex.getMessage());
            }
        }
        if (StringUtils.hasText(existing.getEventId())) {
            events.syncPrimaryArtist(vendorId, existing.getEventId());
        }
    }

    @Override
    @Transactional
    public void save(String vendorId, String eventId, Long recordId, EventArtistDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        require(
                dto.getId() == null || Objects.equals(dto.getId(), recordId),
                "Body ID must match the query parameter; omit both IDs for create");

        if (recordId == null) {
            add(vendorId, eventId, dto, files);
        } else {
            require(recordId > 0, "Invalid recordId");
            update(vendorId, eventId, recordId, dto, files);
        }
    }

    private String uploadArtistImage(String vendorId, String eventId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return null;
        }

        require(vendorId != null && vendorId.matches("[a-zA-Z0-9_-]+"), "Invalid vendorId");
        require(eventId != null && eventId.matches("[a-zA-Z0-9_-]+"), "Invalid eventId");

        String folderName = "vendors/" + vendorId + "/events/" + eventId + "/" + IMAGE_TYPE;
        MultipartFile[] imageFiles = files.toArray(new MultipartFile[0]);
        List<String> imageUrls = uploads.storeFiles(folderName, imageFiles);
        return imageUrls.isEmpty() ? null : imageUrls.get(0);
    }

    private void validateFiles(List<MultipartFile> files) {
        require(files == null || files.size() <= 1, "Only one artist photo allowed");
        if (files != null && !files.isEmpty()) {
            MultipartFile file = files.get(0);
            require(file != null && !file.isEmpty(), "Empty image is not allowed");
        }
    }
}
