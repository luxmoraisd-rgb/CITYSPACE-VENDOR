package app.service;

import java.time.LocalDate;
import java.util.List;

import app.dto.UpcommingEventDto;

public interface UpcommingEventService {

	List<UpcommingEventDto> getUpcomingEvents(
			String vendorId, Integer year,
            Integer month,
            LocalDate date);

}
