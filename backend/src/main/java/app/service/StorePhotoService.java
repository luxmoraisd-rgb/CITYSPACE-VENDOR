
package app.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.entity.StorePhoto;

public interface StorePhotoService {

    List<StorePhoto> createPhotos(
            String vendorId,
            String photoType,
            Integer displayOrder,
            String status,
            MultipartFile[] files);

    List<StorePhoto> getAllPhotos();

    StorePhoto getPhotoById(String photoId);

    List<StorePhoto> getPhotosByVendorId(String vendorId);

    StorePhoto updatePhoto(String photoId, StorePhoto photo);

    void deletePhoto(String photoId);
}
