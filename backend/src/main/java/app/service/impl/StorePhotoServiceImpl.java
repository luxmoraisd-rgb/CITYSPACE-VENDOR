package app.service.impl;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.StorePhotoDAO;
import app.entity.StorePhoto;
import app.service.CloudinaryImageDeleteService;
import app.service.StorePhotoService;

import app.util.CloudinaryImageUtil;
import app.util.CloudinaryImageUtil.CloudinaryAsset;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StorePhotoServiceImpl implements StorePhotoService {

    private final StorePhotoDAO storePhotoDAO;
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;
   

    @Override
    public List<StorePhoto> createPhotos(
            String vendorId,
            String photoType,
            Integer displayOrder,
            String status,
            MultipartFile[] files) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Please select at least one image");
        }

        String normalizedType = StringUtils.hasText(photoType)
                ? photoType.trim().toUpperCase(Locale.ROOT)
                : "GALLERY";

        String folderName = "cityspace/stores/" + vendorId.trim() + "/"
                + normalizedType.toLowerCase(Locale.ROOT);

        List<String> imageUrls = cloudinaryImageUtil.storeFiles(folderName, files);
        List<StorePhoto> savedPhotos = new ArrayList<>();

        try {
            for (int i = 0; i < imageUrls.size(); i++) {
                MultipartFile file = files[i];
                String storedUrl = imageUrls.get(i);

                StorePhoto photo = new StorePhoto();
                photo.setPhotoId(UUID.randomUUID().toString());
                photo.setVendorId(vendorId.trim());
                photo.setPhotoUrl(storedUrl);
                photo.setPhotoType(normalizedType);
                photo.setDisplayOrder(displayOrder == null ? i + 1 : displayOrder + i);
                photo.setStatus(!StringUtils.hasText(status) ? "ACTIVE" : status.trim());

                String originalFilename = file.getOriginalFilename();
                photo.setOriginalFilename(originalFilename);
                photo.setFileSizeBytes(file.getSize());

                if (originalFilename != null && originalFilename.contains(".")) {
                    String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
                    photo.setFileFormat(extension.toLowerCase(Locale.ROOT));
                }

                CloudinaryAsset asset = CloudinaryImageUtil.parseAsset(storedUrl);
                photo.setPublicId(asset != null ? asset.publicId() : null);

                setImageDimensions(photo, file);

                int inserted = storePhotoDAO.save(photo);
                if (inserted <= 0) {
                    throw new IllegalStateException("Failed to save photo details in database");
                }

                StorePhoto saved = storePhotoDAO.findByPhotoId(photo.getPhotoId());
                if (saved == null) {
                    throw new IllegalStateException("Saved photo could not be retrieved");
                }

                savedPhotos.add(signPhoto(saved));
            }

            syncCustomerStorePhotos(vendorId.trim());
            return savedPhotos;

        } catch (Exception e) {
            for (String uploadedUrl : imageUrls) {
                try {
                    cloudinaryImageDeleteService.deleteFile(uploadedUrl);
                } catch (Exception ignored) {
                    // Preserve original error.
                }
            }
            throw new IllegalStateException("Photo upload completed but database save failed", e);
        }
    }

    private void setImageDimensions(StorePhoto photo, MultipartFile file) {
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image != null) {
                photo.setImageWidth(image.getWidth());
                photo.setImageHeight(image.getHeight());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read image dimensions", e);
        }
    }

    @Override
    public List<StorePhoto> getAllPhotos() {
        List<StorePhoto> photos = storePhotoDAO.findAll();
        photos.forEach(this::signPhoto);
        return photos;
    }

    @Override
    public StorePhoto getPhotoById(String photoId) {
        return signPhoto(storePhotoDAO.findByPhotoId(photoId));
    }

    @Override
    public List<StorePhoto> getPhotosByVendorId(String vendorId) {
        List<StorePhoto> photos = storePhotoDAO.findByVendorId(vendorId);
        photos.forEach(this::signPhoto);
        return photos;
    }

    @Override
    public StorePhoto updatePhoto(String photoId, StorePhoto photo) {
        photo.setPhotoId(photoId);
        if (StringUtils.hasText(photo.getPhotoUrl())) {
            String vendorSegment = StringUtils.hasText(photo.getVendorId())
                    ? photo.getVendorId().trim()
                    : "common";
            photo.setPhotoUrl(cloudinaryImageUtil.uploadIfDataUrl(
                    photo.getPhotoUrl(),
                    "cityspace/stores/" + vendorSegment + "/gallery"
            ));
        }

        int updated = storePhotoDAO.update(photo);
        if (updated > 0) {
            if (StringUtils.hasText(photo.getVendorId())) {
                syncCustomerStorePhotos(photo.getVendorId().trim());
            }
            return signPhoto(storePhotoDAO.findByPhotoId(photoId));
        }
        return null;
    }

    @Override
    public void deletePhoto(String photoId) {
        StorePhoto photo = storePhotoDAO.findByPhotoId(photoId);
        if (photo == null) {
            return;
        }

        if (StringUtils.hasText(photo.getPhotoUrl())) {
            cloudinaryImageDeleteService.deleteFile(photo.getPhotoUrl());
        }

        int deleted = storePhotoDAO.deleteByPhotoId(photoId);
        if (deleted <= 0) {
            throw new IllegalStateException("Cloudinary image deleted, but database record deletion failed");
        }

        if (StringUtils.hasText(photo.getVendorId())) {
            syncCustomerStorePhotos(photo.getVendorId().trim());
        }
    }

    private void syncCustomerStorePhotos(String vendorId) {
        List<StorePhoto> all = storePhotoDAO.findByVendorId(vendorId);
        List<String> galleryUrls = new ArrayList<>();
        List<String> catalogueUrls = new ArrayList<>();
        for (StorePhoto photo : all) {
            if (!StringUtils.hasText(photo.getPhotoUrl())) {
                continue;
            }
            if ("CATALOGUE".equalsIgnoreCase(photo.getPhotoType())) {
                catalogueUrls.add(photo.getPhotoUrl());
            } else {
                galleryUrls.add(photo.getPhotoUrl());
            }
        }
        
    }

    private StorePhoto signPhoto(StorePhoto photo) {
        if (photo != null && StringUtils.hasText(photo.getPhotoUrl())) {
            photo.setPhotoUrl(cloudinaryImageUtil.toSignedUrl(photo.getPhotoUrl()));
        }
        return photo;
    }
}
