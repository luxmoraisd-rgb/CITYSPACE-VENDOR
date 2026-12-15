package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PlayCourtDao;
import app.dto.PlayCourtRequest;
import app.dto.PlayCourtResponse;
import app.mapper.PlayCourtMapper;

@Repository
public class PlayCourtDaoImpl implements PlayCourtDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayCourtMapper mapper;

    @Value("${play.court.add}")
    private String addQuery;

    @Value("${play.court.getAll}")
    private String getAllQuery;

    @Value("${play.court.update}")
    private String updateQuery;

    @Value("${play.court.delete}")
    private String deleteQuery;

    public PlayCourtDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayCourtMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public int addCourt(PlayCourtRequest request) {

        return jdbcTemplate.update(
                addQuery,
                request.getVendorId(),
                request.getCourtName(),
                request.getPricePerHour(),
                request.getPeakPrice(),
                request.getWeekendPrice()
        );
    }

    @Override
    public List<PlayCourtResponse> getCourts(String vendorId) {

        return jdbcTemplate.query(
                getAllQuery,
                mapper,
                vendorId
        );
    }

    @Override
    public int updateCourt(PlayCourtRequest request) {

        return jdbcTemplate.update(
                updateQuery,
                request.getCourtName(),
                request.getPricePerHour(),
                request.getPeakPrice(),
                request.getWeekendPrice(),
                request.getCourtId(),
                request.getVendorId()
        );
    }

    @Override
    public int deleteCourt(Long courtId, String vendorId) {

        return jdbcTemplate.update(
                deleteQuery,
                courtId,
                vendorId
        );
    }
}