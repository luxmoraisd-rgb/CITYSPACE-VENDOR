package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.dto.response.CustomerGrowthResponse;

public interface VendorCustomerGrowthDao {

    CustomerGrowthResponse getCustomerSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<CustomerGrowthResponse> getMonthlyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<CustomerGrowthResponse> getWeeklyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<CustomerGrowthResponse> getDailyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );
}
