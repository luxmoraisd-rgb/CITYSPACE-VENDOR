package app.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.dto.PlayVenuePhotoResponse;

public interface PlayVenuePhotoService {

    String uploadPhotos(String vendorId, MultipartFile[] files);

    List<PlayVenuePhotoResponse> getPhotos(String vendorId);

    String deletePhoto(Long photoId, String vendorId);
    
}