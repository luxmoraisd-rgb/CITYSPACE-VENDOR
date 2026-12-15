package app.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.UpcommingEventDao;
import app.dto.UpcommingEventDto;
import app.entity.UpcommingEvent;
import app.service.UpcommingEventService;
import app.util.CloudinaryImageUtil;

@Service
@Transactional(readOnly = true)
public class UpcommingEventServiceImpl implements UpcommingEventService {

    private static final LocalDate DATE_RANGE_END = LocalDate.of(9999, 12, 31);

    private final UpcommingEventDao upcommingEventDao;
    private final CloudinaryImageUtil cloudinaryImageUtil;

    public UpcommingEventServiceImpl(
            UpcommingEventDao upcommingEventDao,
            CloudinaryImageUtil cloudinaryImageUtil) {
        this.upcommingEventDao = upcommingEventDao;
        this.cloudinaryImageUtil = cloudinaryImageUtil;
    }

    @Override
    public List<UpcommingEventDto> getUpcomingEvents(
            String vendorId, Integer year, Integer month, LocalDate date) {

        LocalDate startDate;
        LocalDate endDate;

        if (date != null) {
            startDate = date;
            endDate = date.plusDays(1);
        } else if (month != null) {
            YearMonth selectedMonth = YearMonth.of(
                    year != null ? year : LocalDate.now().getYear(), month);
            startDate = selectedMonth.atDay(1);
            endDate = selectedMonth.plusMonths(1).atDay(1);
        } else if (year != null) {
            startDate = LocalDate.of(year, 1, 1);
            endDate = startDate.plusYears(1);
        } else {
            startDate = LocalDate.now();
            endDate = DATE_RANGE_END;
        }

        return upcommingEventDao
                .getUpcomingEvents(vendorId, startDate, endDate)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private UpcommingEventDto toDto(UpcommingEvent event) {
        UpcommingEventDto dto = new UpcommingEventDto();
        dto.setEventId(event.getId());
        dto.setImage(cloudinaryImageUtil.toSignedUrl(event.getImage()));
        dto.setCreatedAt(event.getCreatedAt() == null
                ? null
                : event.getCreatedAt().toString());
        dto.setName(event.getName());
        dto.setLocation(event.getLocation());
        dto.setEventDate(event.getEventDate());
        dto.setStatus(event.getStatus());
        dto.setPrice(event.getPrice());
        dto.setRating(event.getRating());
        dto.setBookedSeats(event.getBookedSeats());
        dto.setTotalSeats(event.getTotalSeats());
        return dto;
    }
}
