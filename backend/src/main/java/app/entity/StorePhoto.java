package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_photos")
public class StorePhoto {

    @Id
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


