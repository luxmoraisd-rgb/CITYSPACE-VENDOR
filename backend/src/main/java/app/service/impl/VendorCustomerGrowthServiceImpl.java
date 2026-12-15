package app.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.VendorCustomerGrowthDao;
import app.dto.response.CustomerGrowthResponse;
import app.service.VendorCustomerGrowthService;

@Service
public class VendorCustomerGrowthServiceImpl implements VendorCustomerGrowthService {

    @Autowired
    private VendorCustomerGrowthDao vendorCustomerGrowthDao;


    // 1. Customer Summary
    @Override
    public CustomerGrowthResponse getCustomerSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        CustomerGrowthResponse response =
                vendorCustomerGrowthDao.getCustomerSummary(
                        vendorId,
                        startDate,
                        endDate
                );

        if (response == null) {
            return new CustomerGrowthResponse();
        }

        // Calculate customer retention rate
        Integer eligibleCustomers = response.getPreviousCustomers();
        Integer retainedCustomers = response.getRepeatCustomers();

        double retentionRate = 0.0;

        if (eligibleCustomers != null && eligibleCustomers > 0
        		&& retainedCustomers != null) {
            retentionRate = ((double) retainedCustomers
                    / eligibleCustomers) * 100;
        }

        response.setRetentionRate(
                Math.round(retentionRate * 100.0) / 100.0
        );

        return response;
    }


    // 2. Monthly Customer Growth
    @Override
    public List<CustomerGrowthResponse> getMonthlyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        return vendorCustomerGrowthDao.getMonthlyCustomerGrowth(
                vendorId,
                startDate,
                endDate
        );
    }


    // 3. Weekly Customer Growth
    @Override
    public List<CustomerGrowthResponse> getWeeklyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        return vendorCustomerGrowthDao.getWeeklyCustomerGrowth(
                vendorId,
                startDate,
                endDate
        );
    }


    // 4. Daily Customer Growth
    @Override
    public List<CustomerGrowthResponse> getDailyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        return vendorCustomerGrowthDao.getDailyCustomerGrowth(
                vendorId,
                startDate,
                endDate
        );
    }


    // Common Validation
    private void validateRequest(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vendor ID cannot be empty"
            );
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (!startDate.isBefore(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must be earlier than end date"
            );
        }
    }
}