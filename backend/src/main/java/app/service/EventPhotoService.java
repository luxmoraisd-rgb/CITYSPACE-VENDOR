package app.service;

import java.util.List;
import app.dto.*;
import org.springframework.web.multipart.MultipartFile;

public interface EventPhotoService {
    List<EventPhotoDto> list(String vendorId, String eventId);

    void save(String vendorId, String eventId, List<MultipartFile> files);

    void update(String vendorId, String eventId, Long recordId, MultipartFile file);

    void delete(String vendorId, String eventId, Long recordId);
    void save(String vendorId, String eventId, Long recordId, List<MultipartFile> files);
}

