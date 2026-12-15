package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;
import app.service.ActivityImageService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/activities/images")
public class ActivityImageController {

    private final ActivityImageService activityImageService;

    public ActivityImageController(ActivityImageService activityImageService) {
        this.activityImageService = activityImageService;
    }

    @PostMapping
    public ResponseEntity<ActivityImageResponse> addImage(
            @Valid @RequestBody ActivityImageRequest request) {
        ActivityImageResponse response = activityImageService.addImage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ActivityImageResponse>> uploadImages(
            @RequestParam("activityId") String activityId,
            @RequestParam("files") MultipartFile[] files) {
        List<ActivityImageResponse> responses = activityImageService.addImages(activityId, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<ActivityImageResponse>> getImagesByActivityId(
            @PathVariable String activityId) {
        List<ActivityImageResponse> images = activityImageService.getImagesByActivityId(activityId);
        return ResponseEntity.ok(images);
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<ActivityImageResponse> getImageById(
            @PathVariable Long imageId) {
        ActivityImageResponse response = activityImageService.getImageById(imageId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<String> deleteImage(
            @PathVariable Long imageId) {
        activityImageService.deleteImage(imageId);
        return ResponseEntity.ok("Activity image deleted successfully");
    }
}
