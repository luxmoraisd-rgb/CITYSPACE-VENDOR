
package app.service.impl;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import app.dao.CustomerAnalyticsDao;
import app.dto.CustomerAnalyticsResponse;
import app.dto.CustomerGrowthResponse;
import app.dto.CustomerMonthlyCount;
import app.dto.MonthlyCustomerResponse;
import app.service.CustomerAnalyticsService;
import app.util.AnalyticsUtil;

@Service
public class CustomerAnalyticsServiceImpl implements CustomerAnalyticsService {

    private final CustomerAnalyticsDao customerAnalyticsDao;

    public CustomerAnalyticsServiceImpl(
            CustomerAnalyticsDao customerAnalyticsDao) {
        this.customerAnalyticsDao = customerAnalyticsDao;
    }

    @Override
    public CustomerAnalyticsResponse getCustomerAnalytics(
            String vendorId, String period) {

        if (!"weekly".equalsIgnoreCase(period)
                && !"monthly".equalsIgnoreCase(period)) {
            throw new IllegalArgumentException(
                    "Period must be weekly or monthly");
        }

        LocalDate today = LocalDate.now();

        // Current period
        LocalDate currentStart =
                AnalyticsUtil.getPeriodStart(today, period);

        LocalDate currentEnd =
        		AnalyticsUtil.addPeriod(currentStart, period, 1);

        // Previous three periods
        LocalDate previousThreeStart =
        		AnalyticsUtil.addPeriod(currentStart, period, -3);

        // Current period metrics
        Long totalCustomers =
                customerAnalyticsDao.getTotalCustomers(
                        vendorId, currentStart, currentEnd);

        Long newCustomers =
                customerAnalyticsDao.getNewCustomers(
                        vendorId, currentStart, currentEnd);

        Long repeatCustomers =
                customerAnalyticsDao.getRepeatCustomers(
                        vendorId, currentStart, currentEnd);

        // Previous three periods metrics
        Long previousTotalCustomers =
                customerAnalyticsDao.getTotalCustomers(
                        vendorId, previousThreeStart, currentStart);

        Long previousNewCustomers =
                customerAnalyticsDao.getNewCustomers(
                        vendorId, previousThreeStart, currentStart);

        Long previousRepeatCustomers =
                customerAnalyticsDao.getRepeatCustomers(
                        vendorId, previousThreeStart, currentStart);

        // Current retention
        LocalDate previousStart =
        		AnalyticsUtil.addPeriod(currentStart, period, -1);

        Long currentBaseCustomers =
                customerAnalyticsDao.getTotalCustomers(
                        vendorId, previousStart, currentStart);

        Long currentRetainedCustomers =
                customerAnalyticsDao.getRetainedCustomers(
                        vendorId,
                        previousStart,
                        currentStart,
                        currentStart,
                        currentEnd);

        Double retentionRate =
                AnalyticsUtil.calculateRate(
                        currentRetainedCustomers,
                        currentBaseCustomers);

        // Previous retention: previous three transitions
        Long previousRetainedTotal = 0L;
        Long previousBaseTotal = 0L;

        for (int i = 4; i >= 2; i--) {

            LocalDate baseStart =
            		AnalyticsUtil.addPeriod(currentStart, period, -i);

            LocalDate baseEnd =
            		AnalyticsUtil.addPeriod(currentStart, period, -(i - 1));

            LocalDate activeStart = baseEnd;

            LocalDate activeEnd =
            		AnalyticsUtil.addPeriod(activeStart, period, 1);

            Long baseCustomers =
                    customerAnalyticsDao.getTotalCustomers(
                            vendorId, baseStart, baseEnd);

            Long retainedCustomers =
                    customerAnalyticsDao.getRetainedCustomers(
                            vendorId,
                            baseStart,
                            baseEnd,
                            activeStart,
                            activeEnd);

            previousBaseTotal += baseCustomers == null
                    ? 0L : baseCustomers;

            previousRetainedTotal += retainedCustomers == null
                    ? 0L : retainedCustomers;
        }

        Double previousRetentionRate =
                AnalyticsUtil.calculateRate(
                        previousRetainedTotal,
                        previousBaseTotal);

        // Build response
        CustomerAnalyticsResponse response =
                new CustomerAnalyticsResponse();

        response.setTotalCustomers(totalCustomers);

        response.setTotalCustomersGrowth(
                AnalyticsUtil.calculateGrowth(
                        totalCustomers, previousTotalCustomers));

        response.setNewCustomers(newCustomers);

        response.setNewCustomersGrowth(
                AnalyticsUtil.calculateGrowth(
                        newCustomers, previousNewCustomers));

        response.setRepeatCustomers(repeatCustomers);

        response.setRepeatCustomersGrowth(
                AnalyticsUtil.calculateGrowth(
                        repeatCustomers, previousRepeatCustomers));

        response.setRetentionRate(retentionRate);

        response.setRetentionGrowth(
                AnalyticsUtil.calculateDifference(
                        retentionRate, previousRetentionRate));

        // Charts
        if ("weekly".equalsIgnoreCase(period)) {
            response.setGrowthStats(
                    getWeeklyCustomerStats(vendorId));
        } else {
            response.setGrowthStats(
                    getYearlyMonthlyCustomerStats(vendorId));
        }

        return response;
    }

    // Last six weeks including current week
    private List<CustomerGrowthResponse> getWeeklyCustomerStats(
            String vendorId) {

        LocalDate currentWeekStart =
                AnalyticsUtil.getPeriodStart(
                        LocalDate.now(), "weekly");

        LocalDate start = currentWeekStart.minusWeeks(5);
        LocalDate end = currentWeekStart.plusWeeks(1);

        Map<LocalDate, Long> customerMap =
                customerAnalyticsDao.getWeeklyCustomerCounts(
                        vendorId, start, end);

        List<CustomerGrowthResponse> result =
                new ArrayList<>();

        for (int i = 0; i < 6; i++) {

            LocalDate weekStart = start.plusWeeks(i);

            CustomerGrowthResponse weekResponse =
                    new CustomerGrowthResponse();

            weekResponse.setWeek("Week " + (i + 1));

            weekResponse.setTotalCustomers(
                    customerMap.getOrDefault(weekStart, 0L));

            result.add(weekResponse);
        }

        return result;
    }

    // Previous year and current year monthly statistics
    private List<CustomerGrowthResponse> getYearlyMonthlyCustomerStats(
            String vendorId) {

        int currentYear = LocalDate.now().getYear();
        int previousYear = currentYear - 1;

        LocalDate start =
                LocalDate.of(previousYear, 1, 1);

        LocalDate end =
                LocalDate.of(currentYear + 1, 1, 1);

        List<CustomerMonthlyCount> dbResults =
                customerAnalyticsDao.getMonthlyCustomerCounts(
                        vendorId, start, end);

        Map<String, Long> customerMap =
                new HashMap<>();

        for (CustomerMonthlyCount item : dbResults) {

            String key = item.getYear()
                    + "-" + item.getMonthNumber();

            customerMap.put(key, item.getTotalCustomers());
        }

        List<CustomerGrowthResponse> result =
                new ArrayList<>();

        for (int year = previousYear; year <= currentYear; year++) {

            CustomerGrowthResponse yearResponse =
                    new CustomerGrowthResponse();

            yearResponse.setYear(year);

            List<MonthlyCustomerResponse> monthlyList =
                    new ArrayList<>();

            for (int month = 1; month <= 12; month++) {

                String key = year + "-" + month;

                MonthlyCustomerResponse monthResponse =
                        new MonthlyCustomerResponse();

                monthResponse.setMonth(
                        Month.of(month).name().substring(0, 1)
                        + Month.of(month).name()
                                .substring(1, 3).toLowerCase());

                monthResponse.setTotalCustomers(
                        customerMap.getOrDefault(key, 0L));

                monthlyList.add(monthResponse);
            }

            yearResponse.setMonthlyCustomers(monthlyList);

            result.add(yearResponse);
        }

        return result;
    }
}
