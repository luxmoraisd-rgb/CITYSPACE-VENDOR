
package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewReplyRequestDto {

    @NotBlank(message = "Reply comment is required")
    @Size(max = 500, message = "Reply cannot exceed 500 characters")
    private String replyComment;

    public String getReplyComment() {
        return replyComment;
    }

    public void setReplyComment(String replyComment) {
        this.replyComment = replyComment;
    }
}
