
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ReviewResponseDto;

@Component
public class ReviewRowMapper
        implements RowMapper<ReviewResponseDto> {

    @Override
    public ReviewResponseDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ReviewResponseDto dto = new ReviewResponseDto();

        dto.setReviewId(rs.getString("review_id"));
        dto.setUserId(rs.getString("user_id"));
        dto.setUserName(rs.getString("user_name"));
        dto.setCategoryName(rs.getString("category_name"));
        dto.setRating(rs.getBigDecimal("rating"));
        dto.setReviewComment(rs.getString("review_comment"));
        dto.setStatus(rs.getString("status"));
        dto.setReplyComment(rs.getString("reply_comment"));
        dto.setEventId(rs.getString("event_id"));

        if (rs.getTimestamp("created_at") != null) {
            dto.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return dto;
    }
}
