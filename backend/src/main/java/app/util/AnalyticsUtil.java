
package app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.dto.YearlyRevenueResponse;

public class AnalyticsUtil {
	
	

    // For Booking Analytics (integer)
    public static Double calculateGrowth(int current, int previous) {
        return calculateGrowth((long) current, (long) previous);
    }

    // For Customer Analytics (Long)
    public static Double calculateGrowth(Long current, Long previous) {

        current = current == null ? 0L : current;
        previous = previous == null ? 0L : previous;

        if (previous == 0) {
            return current == 0 ? 0.0 : 100.0;
        }

        double growth =
                ((current - previous) / (double) previous) * 100;

        return Math.round(growth * 100.0) / 100.0;
    }
    
    public static Double calculateGrowth(
            BigDecimal current,
            BigDecimal previous) {

        current = current == null ? BigDecimal.ZERO : current;
        previous = previous == null ? BigDecimal.ZERO : previous;

        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0 ? 0.0 : 100.0;
        }

        double growth = current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP)
                .doubleValue();

        return growth;
    }
    
    
 // Calculate retention percentage
    public static Double calculateRate(Long retained, Long base) {

        if (base == null || base == 0) {
            return 0.0;
        }

        return (retained * 100.0) / base;
    }

    // Calculate retention growth difference
    public static Double calculateDifference(Double current, Double previous) {

        current = current == null ? 0.0 : current;
        previous = previous == null ? 0.0 : previous;

        return Math.round((current - previous) * 100.0) / 100.0;
    }
    
 

    // Calculate Starting Month for Revenue Chart
    public static LocalDate getStartMonth(
            LocalDate currentMonth, int months) {

        return currentMonth.minusMonths(months - 1);
    }

    // Get Current Month
    public static LocalDate getCurrentMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    // Get Next Month
    public static LocalDate getNextMonth(LocalDate currentMonth) {
        return currentMonth.plusMonths(1);
    }

    // Get Previous Month
    public static LocalDate getPreviousMonth(LocalDate currentMonth) {
        return currentMonth.minusMonths(1);
    }
    
    public static int getRevenuePeriodMonths(String period) {

        if ("6months".equalsIgnoreCase(period)) {
            return 6;
        }

        if ("12months".equalsIgnoreCase(period)) {
            return 12;
        }

        if ("maximum".equalsIgnoreCase(period)) {
            return 0;
        }

        throw new IllegalArgumentException(
                "Period must be 6months, 12months or maximum");
    }
    public static LocalDate getYearlyStartDate() {
        return LocalDate.of(LocalDate.now().getYear() - 5, 1, 1);
    }

    public static LocalDate getYearlyEndDate() {
        return LocalDate.of(LocalDate.now().getYear() + 1, 1, 1);
    }
    
    public static List<YearlyRevenueResponse> calculateYearlyRevenue(
            List<YearlyRevenueResponse> dbRevenue) {

        int currentYear = LocalDate.now().getYear();

        Map<Integer, BigDecimal> revenueMap = new HashMap<>();

        for (YearlyRevenueResponse item : dbRevenue) {
            revenueMap.put(item.getYear(), item.getRevenue());
        }

        List<YearlyRevenueResponse> result = new ArrayList<>();

        for (int year = currentYear - 5; year <= currentYear; year++) {

            BigDecimal revenue = revenueMap.getOrDefault(
                    year, BigDecimal.ZERO);

            result.add(new YearlyRevenueResponse(year, revenue));
        }

        return result;
    }
    
 // Get current period start date
    public static LocalDate getPeriodStart(LocalDate date, String period) {

        if ("weekly".equalsIgnoreCase(period)) {
            return date.with(DayOfWeek.MONDAY);
        }

        if ("monthly".equalsIgnoreCase(period)) {
            return date.withDayOfMonth(1);
        }

        throw new IllegalArgumentException(
                "Period must be weekly or monthly");
    }

    // Add or subtract periods
    public static LocalDate addPeriod(
            LocalDate date, String period, int amount) {

        if ("weekly".equalsIgnoreCase(period)) {
            return date.plusWeeks(amount);
        }

        if ("monthly".equalsIgnoreCase(period)) {
            return date.plusMonths(amount);
        }

        throw new IllegalArgumentException(
                "Period must be weekly or monthly");
    }
    
    public static LocalDate getCurrentStart(LocalDate today, String period) {

        if ("weekly".equalsIgnoreCase(period)) {
            return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }

        if ("monthly".equalsIgnoreCase(period)) {
            return today.withDayOfMonth(1);
        }

        return today.withDayOfYear(1);
    }

    public static LocalDate getCurrentEnd(LocalDate currentStart, String period) {

        if ("weekly".equalsIgnoreCase(period)) {
            return currentStart.plusWeeks(1);
        }

        if ("monthly".equalsIgnoreCase(period)) {
            return currentStart.plusMonths(1);
        }

        return currentStart.plusYears(1);
    }

    public static LocalDate getPreviousStart(LocalDate currentStart, String period) {

        if ("weekly".equalsIgnoreCase(period)) {
            return currentStart.minusWeeks(3);
        }

        if ("monthly".equalsIgnoreCase(period)) {
            return currentStart.minusMonths(3);
        }

        return currentStart.minusYears(1);
    }
}
