package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.OverallVendorRatingDto;

@Component
public class OverallVendorRatingRowMapper
        implements RowMapper<OverallVendorRatingDto> {

    @Override
    public OverallVendorRatingDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        OverallVendorRatingDto dto = new OverallVendorRatingDto();

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setOverallRating(rs.getDouble("overall_rating"));
        dto.setTotalReviews(rs.getInt("total_reviews"));

        dto.setFiveStar(rs.getInt("five_star"));
        dto.setFourStar(rs.getInt("four_star"));
        dto.setThreeStar(rs.getInt("three_star"));
        dto.setTwoStar(rs.getInt("two_star"));
        dto.setOneStar(rs.getInt("one_star"));

        return dto;
    }
}