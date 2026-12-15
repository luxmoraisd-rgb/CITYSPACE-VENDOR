package app.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class StorePhoto {

    private String photoId;
    private String vendorId;
    private String photoUrl;
    private String photoType;
    private Integer displayOrder;
    private String status;
    private LocalDateTime createdAt;

    // Cloudinary Metadata
    private String originalFilename;
    private String publicId;
    private String fileFormat;
    private Long fileSizeBytes;
    private Integer imageWidth;
    private Integer imageHeight;
}


