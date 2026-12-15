
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import app.dto.PlayVenuePhotoResponse;
import app.service.PlayVenuePhotoService;

@RestController
@RequestMapping("/api/play/photos")
public class PlayVenuePhotoController {

    private final PlayVenuePhotoService service;

    public PlayVenuePhotoController(PlayVenuePhotoService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPhotos(
            @RequestParam("vendorId") String vendorId,
            @RequestParam("files") MultipartFile[] files) {

        return ResponseEntity.ok(
                service.uploadPhotos(vendorId, files));
    }

    @PostMapping("/list")
    public ResponseEntity<List<PlayVenuePhotoResponse>> getPhotos(
            @RequestParam("vendorId") String vendorId) {

        return ResponseEntity.ok(
                service.getPhotos(vendorId));
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deletePhoto(
            @RequestParam("photoId") Long photoId,
            @RequestParam("vendorId") String vendorId) {

        return ResponseEntity.ok(
                service.deletePhoto(photoId, vendorId));
    }
}
