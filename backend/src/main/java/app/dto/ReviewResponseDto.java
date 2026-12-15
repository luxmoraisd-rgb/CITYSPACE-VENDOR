
package app.dto;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

public class ReviewResponseDto {

    private String reviewId;
    private String userId;
    private String userName;
    private String categoryName;
    private BigDecimal rating;
    private String reviewComment;
    private String status;
    private String replyComment;

    // CHANGE 1: Add the Jackson 3 serializer annotation.
    @JsonSerialize(using = RelativeTimeSerializer.class)
    private LocalDateTime createdAt;

    private String eventId;

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReplyComment() {
        return replyComment;
    }

    public void setReplyComment(String replyComment) {
        this.replyComment = replyComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    // CHANGE 2: Jackson 3 relative-time serializer.
    public static class RelativeTimeSerializer
            extends JsonSerializer<LocalDateTime> {

        @Override
        public void serialize(
                LocalDateTime createdAt,
                JsonGenerator generator,
                SerializerProvider context) throws IOException {

            if (createdAt == null) {
                generator.writeNull();
                return;
            }

            Duration duration = Duration.between(
                    createdAt,
                    LocalDateTime.now()
            );

            long seconds = duration.getSeconds();

            if (seconds < 60) {
                generator.writeString("Just now");
                return;
            }

            long minutes = seconds / 60;

            if (minutes < 60) {
                generator.writeString(
                        minutes + (minutes == 1
                                ? " minute ago" : " minutes ago")
                );
                return;
            }

            long hours = minutes / 60;

            if (hours < 24) {
                generator.writeString(
                        hours + (hours == 1
                                ? " hour ago" : " hours ago")
                );
                return;
            }

            long days = hours / 24;

            if (days < 30) {
                generator.writeString(
                        days + (days == 1
                                ? " day ago" : " days ago")
                );
                return;
            }

            long months = days / 30;

            if (months < 12) {
                generator.writeString(
                        months + (months == 1
                                ? " month ago" : " months ago")
                );
                return;
            }

            long years = days / 365;

            generator.writeString(
                    years + (years == 1
                            ? " year ago" : " years ago")
            );
        }
    }
}
