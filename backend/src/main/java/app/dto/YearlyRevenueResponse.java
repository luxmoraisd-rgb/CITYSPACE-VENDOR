
package app.dto;

import java.math.BigDecimal;

public class YearlyRevenueResponse {

    private int year;
    private BigDecimal revenue;

    public YearlyRevenueResponse(int year, BigDecimal revenue) {
        this.year = year;
        this.revenue = revenue;
    }

    public int getYear() {
        return year;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}
