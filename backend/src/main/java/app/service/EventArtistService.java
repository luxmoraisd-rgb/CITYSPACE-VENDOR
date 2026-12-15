package app.service;

import java.util.List;
import app.dto.*;
import org.springframework.web.multipart.MultipartFile;

public interface EventArtistService {
    List<EventArtistDto> list(String vendorId, String eventId);

    void add(String vendorId, String eventId, EventArtistDto dto, List<MultipartFile> files);

    void update(String vendorId, String eventId, Long recordId, EventArtistDto dto, List<MultipartFile> files);

    void delete(String vendorId, String eventId, Long recordId);
    void save(String vendorId, String eventId, Long recordId, EventArtistDto dto, List<MultipartFile> files);
}

