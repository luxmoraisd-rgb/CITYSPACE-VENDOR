package app.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "restaurantdetails")
public class RestaurantDetails {

    @Id
    @Column(name = "details_id")
    private String detailsId;

    @Column(name = "id")
    private String id;

    @Column(columnDefinition = "JSON")
    private List<String> cuisine;

    @Column(columnDefinition = "JSON")
    private List<String> facilities;

    @Column(name = "menu_images", columnDefinition = "JSON")
    private List<String> menuImages;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;
}