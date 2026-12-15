
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import app.entity.StorePhoto;
import app.service.StorePhotoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/store-photos")
@RequiredArgsConstructor
public class StorePhotoController {

    private final StorePhotoService storePhotoService;

    // Upload multiple photos to Cloudinary
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<List<StorePhoto>> createPhotos(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("photoType") String photoType,
            @RequestParam(value = "displayOrder", required = false)
            Integer displayOrder,
            @RequestParam(value = "status", required = false)
            String status,
            @RequestParam("files") MultipartFile[] files) {

        List<StorePhoto> savedPhotos =
                storePhotoService.createPhotos(
                        vendorId,
                        photoType,
                        displayOrder,
                        status,
                        files);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPhotos);
    }

    @GetMapping
    public ResponseEntity<List<StorePhoto>> getAllPhotos() {

        return ResponseEntity.ok(storePhotoService.getAllPhotos());
    }

    @GetMapping("/{photoId}")
    public ResponseEntity<StorePhoto> getPhotoById(
            @PathVariable String photoId) {

        StorePhoto photo = storePhotoService.getPhotoById(photoId);

        return photo != null
                ? ResponseEntity.ok(photo)
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<StorePhoto>> getPhotosByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                storePhotoService.getPhotosByVendorId(vendorId));
    }

    @PutMapping("/{photoId}")
    public ResponseEntity<StorePhoto> updatePhoto(
            @PathVariable String photoId,
            @RequestBody StorePhoto photo) {

        StorePhoto updatedPhoto =
                storePhotoService.updatePhoto(photoId, photo);

        return updatedPhoto != null
                ? ResponseEntity.ok(updatedPhoto)
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{photoId}")
    public ResponseEntity<Void> deletePhoto(
            @PathVariable String photoId) {

        storePhotoService.deletePhoto(photoId);

        return ResponseEntity.noContent().build();
    }
}
