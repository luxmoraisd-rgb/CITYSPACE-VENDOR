
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import app.dao.RequestDaoVendor;
import app.dto.RequestDto;
import app.mapper.RequestRowMapper;

@Component
public class RequestDaoImplVendor implements RequestDaoVendor {

    private final JdbcTemplate jdbcTemplate;
    private final RequestRowMapper requestRowMapper;

    @Value("${request.getRequestsByVendor}")
    private String getRequestsByVendorQuery;

    public RequestDaoImplVendor(
            JdbcTemplate jdbcTemplate,
            RequestRowMapper requestRowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.requestRowMapper = requestRowMapper;
    }

    @Override
    public List<RequestDto> getRequestsByVendor(String vendorId) {

        return jdbcTemplate.query(
                getRequestsByVendorQuery,
                requestRowMapper,
                vendorId
        );
    }
}
