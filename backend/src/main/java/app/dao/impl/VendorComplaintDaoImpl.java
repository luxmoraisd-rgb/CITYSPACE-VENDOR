
package app.dao.impl;

import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorComplaintDao;
import app.entity.VendorComplaint;

@Repository
public class VendorComplaintDaoImpl implements VendorComplaintDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorcomplaint.register}")
    private String registerQuery;

    @Value("${vendorcomplaint.getCountByPrefix}")
    private String countQuery;

    public VendorComplaintDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int registerComplaint(VendorComplaint complaint) {

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        return jdbcTemplate.update(
                registerQuery,
                complaint.getComplaintId(),
                complaint.getVendorId(),
                complaint.getFullName(),
                complaint.getEmail(),
                complaint.getMobileNumber(),
                complaint.getCategory(),
                complaint.getDescription(),
                complaint.getStatus(),
                createdAt,
                complaint.getCreatedBy()
        );
    }

    @Override
    public int getComplaintCount(String prefix) {

        Integer count = jdbcTemplate.queryForObject(
                countQuery,
                Integer.class,
                prefix + "%"
        );

        return count == null ? 0 : count;
    }
}
