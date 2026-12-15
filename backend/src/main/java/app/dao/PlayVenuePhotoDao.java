package app.dao;

import java.util.List;

import app.dto.PlayVenuePhotoResponse;

public interface PlayVenuePhotoDao {

    int savePhoto(
            String vendorId,
            String imageName,
            String imagePath);

    List<PlayVenuePhotoResponse> getPhotos(String vendorId);

    int deletePhoto(Long photoId, String vendorId);
}