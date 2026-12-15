package app.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponseDto<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> ApiResponseDto<T> success(
        String message, T data) {
        return new ApiResponseDto<>(
            true,
            message,
            data,
            LocalDateTime.now()
            );

    }

    public static <T> ApiResponseDto<T> failure(
        String message) {
        return new ApiResponseDto<>(
            false,
            message,
            null,
            LocalDateTime.now()
            );

    }

}
