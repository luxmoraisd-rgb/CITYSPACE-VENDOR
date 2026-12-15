package app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class AmountCalculationUtil {

    private static final BigDecimal ONE_HUNDRED =
            new BigDecimal("100");

    private static final int MONEY_SCALE = 2;

    private AmountCalculationUtil() {
    }

    public static BigDecimal calculateLineTotal(
            BigDecimal unitPrice,
            int quantity) {

        Objects.requireNonNull(unitPrice, "Unit price is required");

        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        return unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateCommission(
            BigDecimal eligibleAmount,
            BigDecimal commissionRate) {

        Objects.requireNonNull(
                eligibleAmount, "Eligible amount is required");
        Objects.requireNonNull(
                commissionRate, "Commission rate is required");

        if (eligibleAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Eligible amount cannot be negative");
        }

        if (commissionRate.signum() < 0
                || commissionRate.compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException(
                    "Commission rate must be between 0 and 100");
        }

        return eligibleAmount
                .multiply(commissionRate)
                .divide(ONE_HUNDRED, MONEY_SCALE,
                        RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateNetEarnings(
            BigDecimal eligibleSales,
            BigDecimal commissionAmount,
            BigDecimal deductions) {

        Objects.requireNonNull(eligibleSales, "Sales are required");
        Objects.requireNonNull(
                commissionAmount, "Commission is required");
        Objects.requireNonNull(deductions, "Deductions are required");

        BigDecimal net = eligibleSales
                .subtract(commissionAmount)
                .subtract(deductions);

        if (net.signum() < 0) {
            throw new IllegalArgumentException(
                    "Deductions cannot exceed eligible sales");
        }

        return net.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}