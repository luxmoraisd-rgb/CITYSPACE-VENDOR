
package app.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import app.dto.CustomerMonthlyCount;

public interface CustomerAnalyticsDao {

    Long getTotalCustomers(String vendorId, LocalDate start, LocalDate end);

    Long getNewCustomers(String vendorId, LocalDate start, LocalDate end);

    Long getRepeatCustomers(String vendorId, LocalDate start, LocalDate end);

    Long getRetainedCustomers(
            String vendorId,
            LocalDate baseStart,
            LocalDate baseEnd,
            LocalDate activeStart,
            LocalDate activeEnd);

    List<CustomerMonthlyCount> getMonthlyCustomerCounts(
            String vendorId, LocalDate start, LocalDate end);

    Map<LocalDate, Long> getWeeklyCustomerCounts(
            String vendorId, LocalDate start, LocalDate end);
}
