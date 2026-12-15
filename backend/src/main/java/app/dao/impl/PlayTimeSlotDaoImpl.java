package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PlayTimeSlotDao;
import app.dto.PlayTimeSlotRequest;
import app.dto.PlayTimeSlotResponse;
import app.mapper.PlayTimeSlotMapper;

@Repository
public class PlayTimeSlotDaoImpl implements PlayTimeSlotDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayTimeSlotMapper mapper;

    @Value("${play.time.slot.add}")
    private String addQuery;

    @Value("${play.time.slot.getAll}")
    private String getAllQuery;

    @Value("${play.time.slot.update}")
    private String updateQuery;

    @Value("${play.time.slot.delete}")
    private String deleteQuery;

    public PlayTimeSlotDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayTimeSlotMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public int addTimeSlot(PlayTimeSlotRequest request) {

        return jdbcTemplate.update(
                addQuery,
                request.getVendorId(),
                request.getCourtId(),
                request.getSlotDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getPrice(),
                request.getAvailability()
        );
    }

    @Override
    public List<PlayTimeSlotResponse> getTimeSlots(
            String vendorId, Long courtId) {

        return jdbcTemplate.query(
                getAllQuery,
                mapper,
                vendorId,
                courtId
        );
    }

    @Override
    public int updateTimeSlot(PlayTimeSlotRequest request) {

        return jdbcTemplate.update(
                updateQuery,
                request.getSlotDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getPrice(),
                request.getAvailability(),
                request.getSlotId(),
                request.getVendorId()
        );
    }

    @Override
    public int deleteTimeSlot(Long slotId, String vendorId) {

        return jdbcTemplate.update(
                deleteQuery,
                slotId,
                vendorId
        );
    }
}