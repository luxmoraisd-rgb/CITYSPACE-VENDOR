package app.service;

import java.util.List;
import app.dto.EventDto;

import org.springframework.web.multipart.MultipartFile;

public interface EventService {

    List<EventDto> list(
            String vendorId,
            String eventId
    );

    String add(
            String vendorId,
            EventDto dto,
            List<MultipartFile> files
    );

    String update(
            String vendorId,
            String eventId,
            EventDto dto,
            List<MultipartFile> files
    );

    String save(
            String vendorId,
            String eventId,
            EventDto dto,
            List<MultipartFile> files
    );

    void delete(
            String vendorId,
            String eventId
    );
}