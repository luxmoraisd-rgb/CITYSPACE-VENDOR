package app.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.PlayVenuePhotoDao;
import app.dto.PlayVenuePhotoResponse;
import app.service.CloudinaryImageDeleteService;

import app.service.PlayVenuePhotoService;
import app.util.CloudinaryImageUtil;

@Service
public class PlayVenuePhotoServiceImpl implements PlayVenuePhotoService {

    private static final Logger logger = LoggerFactory.getLogger(PlayVenuePhotoServiceImpl.class);

    private final PlayVenuePhotoDao dao;
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;
    

    public PlayVenuePhotoServiceImpl(
            PlayVenuePhotoDao dao,
            CloudinaryImageUtil cloudinaryImageUtil,
            CloudinaryImageDeleteService cloudinaryImageDeleteService
            ) {
        this.dao = dao;
        this.cloudinaryImageUtil = cloudinaryImageUtil;
        this.cloudinaryImageDeleteService = cloudinaryImageDeleteService;
        
    }

    @Override
    @Transactional
    public String uploadPhotos(String vendorId, MultipartFile[] files) {
        validateVendorId(vendorId);

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Select at least one image");
        }

        List<String> originalNames = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("Uploaded image cannot be empty");
            }
            String originalName = StringUtils.cleanPath(
                    file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
            originalNames.add(originalName);
        }

        String folderName = "cityspace/play-venue/" + vendorId;
        List<String> imageUrls = cloudinaryImageUtil.storeFiles(folderName, files);

        try {
            if (imageUrls.size() != originalNames.size()) {
                throw new IllegalStateException("Image upload result mismatch");
            }

            for (int i = 0; i < imageUrls.size(); i++) {
                int saved = dao.savePhoto(vendorId, originalNames.get(i), imageUrls.get(i));
                if (saved == 0) {
                    throw new IllegalStateException("Unable to save photo details");
                }
            }

           
            return "Venue photos uploaded successfully";
        } catch (RuntimeException exception) {
            for (String imageUrl : imageUrls) {
                try {
                    cloudinaryImageDeleteService.deleteFile(imageUrl);
                } catch (Exception ignored) {
                    // Preserve the original database/upload error.
                }
            }
            throw exception;
        }
    }

    @Override
    public List<PlayVenuePhotoResponse> getPhotos(String vendorId) {
        validateVendorId(vendorId);
        List<PlayVenuePhotoResponse> photos = dao.getPhotos(vendorId);
        for (PlayVenuePhotoResponse photo : photos) {
            if (photo != null && StringUtils.hasText(photo.getImagePath())) {
                photo.setImagePath(cloudinaryImageUtil.toSignedUrl(photo.getImagePath()));
            }
        }
        return photos;
    }

    @Override
    @Transactional
    public String deletePhoto(Long photoId, String vendorId) {
        validateVendorId(vendorId);

        if (photoId == null || photoId <= 0) {
            throw new IllegalArgumentException("Invalid Photo ID");
        }

        List<PlayVenuePhotoResponse> photos = dao.getPhotos(vendorId);
        PlayVenuePhotoResponse photo = photos.stream()
                .filter(item -> photoId.equals(item.getPhotoId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Photo not found"));

        int deleted = dao.deletePhoto(photoId, vendorId);
        if (deleted == 0) {
            throw new IllegalArgumentException("Unable to delete photo");
        }

        if (StringUtils.hasText(photo.getImagePath())) {
            try {
                cloudinaryImageDeleteService.deleteFile(photo.getImagePath());
            } catch (Exception exception) {
                logger.warn("Photo record deleted, but Cloudinary image cleanup warned for {}: {}",
                        photo.getImagePath(), exception.getMessage());
            }
        }

       return "photo deleted successfully";
    }

    private void validateVendorId(String vendorId) {
        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }
        if (!vendorId.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid Vendor ID");
        }
    }
}
