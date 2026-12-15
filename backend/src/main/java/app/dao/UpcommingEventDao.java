package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.entity.UpcommingEvent;

public interface UpcommingEventDao {

	List<UpcommingEvent> getUpcomingEvents(String vendorId, LocalDate startDate, LocalDate endDate);

}
