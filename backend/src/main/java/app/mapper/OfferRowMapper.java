package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Offer;

@Component
public class OfferRowMapper implements RowMapper<Offer> {

    @Override
    public Offer mapRow(ResultSet rs, int rowNum) throws SQLException {

        Set<String> cols = columnNames(rs);
        Offer offer = new Offer();

        offer.setOfferId(rs.getString("offer_id"));
        offer.setId(hasColumn(cols, "id") ? rs.getString("id") : null);
        offer.setVendorId(hasColumn(cols, "vendor_id") ? rs.getString("vendor_id") : null);

        String title = hasColumn(cols, "offer_title") ? rs.getString("offer_title") : null;
        if ((title == null || title.isBlank()) && hasColumn(cols, "offer_name")) {
            title = rs.getString("offer_name");
        }
        offer.setOfferTitle(title);

        String desc = hasColumn(cols, "offer_description") ? rs.getString("offer_description") : null;
        if ((desc == null || desc.isBlank()) && hasColumn(cols, "description")) {
            desc = rs.getString("description");
        }
        offer.setOfferDescription(desc);

        offer.setDiscountType(hasColumn(cols, "discount_type") ? rs.getString("discount_type") : null);
        offer.setDiscountValue(hasColumn(cols, "discount_value") ? rs.getBigDecimal("discount_value") : null);

        offer.setCouponCode(hasColumn(cols, "coupon_code") ? rs.getString("coupon_code") : null);
        offer.setMinimumOrderAmount(
                hasColumn(cols, "minimum_order_amount") ? rs.getBigDecimal("minimum_order_amount") : null);

        // Offer dates: Database DATETIME -> Java LocalDateTime
        Timestamp startDate = hasColumn(cols, "start_date") ? rs.getTimestamp("start_date") : null;
        if (startDate != null) {
            offer.setStartDate(startDate.toLocalDateTime());
        }

        Timestamp endDate = hasColumn(cols, "end_date") ? rs.getTimestamp("end_date") : null;
        if (endDate != null) {
            offer.setEndDate(endDate.toLocalDateTime());
        }

        // Offer time fields
        if (hasColumn(cols, "start_time") && rs.getTime("start_time") != null) {
            offer.setStartTime(
                    rs.getTime("start_time").toLocalTime());
        }

        if (hasColumn(cols, "end_time") && rs.getTime("end_time") != null) {
            offer.setEndTime(
                    rs.getTime("end_time").toLocalTime());
        }

        offer.setValidAllDay(
                hasColumn(cols, "valid_all_day") ? rs.getObject("valid_all_day", Boolean.class) : null);

        offer.setSlotsLeft(hasColumn(cols, "slots_left") ? rs.getObject("slots_left", Integer.class) : null);

        offer.setBookingRequired(
                hasColumn(cols, "booking_required") ? rs.getObject("booking_required", Boolean.class) : null);

        offer.setStatus(hasColumn(cols, "status") ? rs.getString("status") : null);

        // Audit details
        Timestamp createdAt = hasColumn(cols, "created_at") ? rs.getTimestamp("created_at") : null;
        if (createdAt != null) {
            offer.setCreatedAt(createdAt.toLocalDateTime());
        }

        offer.setCreatedBy(hasColumn(cols, "created_by") ? rs.getString("created_by") : null);

        Timestamp updatedAt = hasColumn(cols, "updated_at") ? rs.getTimestamp("updated_at") : null;
        if (updatedAt != null) {
            offer.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        offer.setUpdatedBy(hasColumn(cols, "updated_by") ? rs.getString("updated_by") : null);

        return offer;
    }

    private static Set<String> columnNames(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        Set<String> cols = new HashSet<>(count);
        for (int i = 1; i <= count; i++) {
            cols.add(meta.getColumnLabel(i).toLowerCase());
        }
        return cols;
    }

    private static boolean hasColumn(Set<String> cols, String name) {
        return cols.contains(name.toLowerCase());
    }
}
