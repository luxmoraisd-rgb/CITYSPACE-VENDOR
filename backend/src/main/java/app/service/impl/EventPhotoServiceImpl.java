package app.service.impl;

import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.EventDao;
import app.dao.EventPhotoDao;
import app.dao.EventSettingsDao;
import app.dto.EventPhotoDto;
import app.entity.EventPhoto;
import app.service.CloudinaryImageDeleteService;
import app.service.EventPhotoService;
import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventPhotoServiceImpl implements EventPhotoService {

    private static final Logger logger = LoggerFactory.getLogger(EventPhotoServiceImpl.class);

    private final EventPhotoDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;
    private final CloudinaryImageUtil uploads;
    private final CloudinaryImageDeleteService cloudinaryDelete;

    private static final String IMAGE_TYPE = "gallery";

    @Override
    public List<EventPhotoDto> list(String vendorId, String eventId) {
        vendor(settings, vendorId, false);
        return dao.findAll(vendorId, eventId)
                .stream()
                .map(photo -> {
                    EventPhotoDto dto = copy(photo, new EventPhotoDto());
                    dto.setPhotoPath(uploads.toSignedUrl(dto.getPhotoPath()));
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public void save(String vendorId, String eventId, List<MultipartFile> files) {
        vendor(settings, vendorId, true);
        lock(events, vendorId, eventId);
        validateFiles(files);

        List<String> imageUrls = uploadPhotos(vendorId, eventId, files);
        for (int i = 0; i < imageUrls.size(); i++) {
            EventPhoto photo = new EventPhoto();
            photo.setEventId(eventId);
            setPhotoDetails(photo, imageUrls.get(i), files.get(i));
            changed(dao.add(vendorId, photo));
        }
    }

    @Override
    @Transactional
    public void update(String vendorId, String eventId, Long recordId, MultipartFile file) {
        vendor(settings, vendorId, true);
        lock(events, vendorId, eventId);
        require(recordId != null && recordId > 0, "Invalid recordId");

        EventPhoto photo = found(dao.findById(vendorId, eventId, recordId));
        String oldPath = photo.getPhotoPath();

        require(file != null && !file.isEmpty(), "Replacement image is required");

        List<String> imageUrls = uploadPhotos(vendorId, eventId, List.of(file));
        String newImageUrl = imageUrls.get(0);

        setPhotoDetails(photo, newImageUrl, file);
        changed(dao.update(vendorId, photo));

        if (StringUtils.hasText(oldPath) && !oldPath.equals(newImageUrl)) {
            deleteCloudinaryQuietly(oldPath);
        }
    }

    @Override
    @Transactional
    public void delete(String vendorId, String eventId, Long recordId) {
        vendor(settings, vendorId, true);
        lock(events, vendorId, eventId);
        require(recordId != null && recordId > 0, "Invalid recordId");

        EventPhoto existing = found(dao.findById(vendorId, eventId, recordId));
        changed(dao.delete(vendorId, eventId, recordId));

        if (StringUtils.hasText(existing.getPhotoPath())) {
            deleteCloudinaryQuietly(existing.getPhotoPath());
        }
    }

    @Override
    @Transactional
    public void save(String vendorId, String eventId, Long recordId, List<MultipartFile> files) {
        validateFiles(files);
        if (recordId == null) {
            save(vendorId, eventId, files);
        } else {
            require(recordId > 0, "Invalid recordId");
            require(files.size() == 1, "Only one replacement image allowed");
            update(vendorId, eventId, recordId, files.get(0));
        }
    }

    private List<String> uploadPhotos(String vendorId, String eventId, List<MultipartFile> files) {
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

    private void setPhotoDetails(EventPhoto photo, String imageUrl, MultipartFile file) {
        String photoName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
        photo.setPhotoPath(imageUrl);
        photo.setPhotoName(photoName);
        photo.setFileSize(file.getSize());
        photo.setFileType(getFileType(photoName));
    }

    private String getFileType(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);
        if (name.endsWith(".png")) {
            return "image/png";
        } else if (name.endsWith(".webp")) {
            return "image/webp";
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }

    private void deleteCloudinaryQuietly(String url) {
        try {
            cloudinaryDelete.deleteFile(url);
        } catch (Exception ex) {
            logger.warn("Failed to delete Cloudinary event photo {}: {}", url, ex.getMessage());
        }
    }
}
