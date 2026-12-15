
package app.service.impl;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import app.dao.VendorProfileSummaryDao;
import app.dto.VendorBankSummary;
import app.dto.VendorGstSummary;
import app.dto.VendorKycSummary;
import app.dto.VendorProfileSummaryResponse;
import app.service.VendorKycEncryptionService;
import app.service.VendorProfileSummaryService;

@Service
public class VendorProfileSummaryServiceImpl
        implements VendorProfileSummaryService {

    private final VendorProfileSummaryDao profileSummaryDao;
    private final VendorKycEncryptionService encryptionService;

    public VendorProfileSummaryServiceImpl(
            VendorProfileSummaryDao profileSummaryDao,
            VendorKycEncryptionService encryptionService) {

        this.profileSummaryDao = profileSummaryDao;
        this.encryptionService = encryptionService;
    }

    @Override
    public VendorProfileSummaryResponse getProfileSummary(String vendorId) {

        VendorProfileSummaryResponse response =
                new VendorProfileSummaryResponse();

        // 1. KYC Details
        List<Map<String, Object>> kycRows =
                profileSummaryDao.getLatestKyc(vendorId);

        if (!kycRows.isEmpty()) {

            Map<String, Object> row = kycRows.get(0);

            VendorKycSummary kyc = new VendorKycSummary();

            String encryptedAadhaar =
                    (String) row.get("aadhaar_number_encrypted");

            String encryptedPan =
                    (String) row.get("pan_number_encrypted");

            String aadhaar =
                    encryptionService.decrypt(encryptedAadhaar);

            String pan =
                    encryptionService.decrypt(encryptedPan);

            // Return full Aadhaar number
            kyc.setAadhaarNumber(aadhaar);

            kyc.setAadhaarName(
                    (String) row.get("aadhaar_name"));

            Date dob = (Date) row.get("date_of_birth");

            if (dob != null) {
                kyc.setDateOfBirth(dob.toLocalDate());
            }

            kyc.setAadhaarFrontDocument("Uploaded");
            kyc.setAadhaarBackDocument("Uploaded");

            // Return full PAN number
            kyc.setPanNumber(pan);

            kyc.setPanName(
                    (String) row.get("pan_name"));

            kyc.setPanDocument("Uploaded");

            kyc.setStatus(
                    (String) row.get("kyc_status"));

            response.setKycDetails(kyc);
        }

        // 2. GST Details
        List<Map<String, Object>> gstRows =
                profileSummaryDao.getLatestGst(vendorId);

        if (!gstRows.isEmpty()) {

            Map<String, Object> row = gstRows.get(0);

            VendorGstSummary gst = new VendorGstSummary();

            gst.setGstNumber(
                    (String) row.get("gst_number"));

            gst.setLegalName(
                    (String) row.get("legal_name"));

            gst.setBusinessType(
                    (String) row.get("business_type"));

            gst.setRegistrationNumber(
                    (String) row.get("registration_number"));

            gst.setBusinessAddress(
                    (String) row.get("business_address"));

            gst.setGstCertificate("Uploaded");

            gst.setStatus(
                    (String) row.get("gst_status"));

            response.setGstDetails(gst);
        }

        // 3. Bank Details
        List<Map<String, Object>> bankRows =
                profileSummaryDao.getLatestBank(vendorId);

        if (!bankRows.isEmpty()) {

            Map<String, Object> row = bankRows.get(0);

            VendorBankSummary bank = new VendorBankSummary();

            String accountNumber =
                    (String) row.get("account_number");

            // Return full bank account number
            bank.setAccountNumber(accountNumber);

            bank.setAccountHolderName(
                    (String) row.get("account_holder_name"));

            bank.setBankName(
                    (String) row.get("bank_name"));

            bank.setIfscCode(
                    (String) row.get("ifsc_code"));

            bank.setBranchAddress(
                    (String) row.get("branch_address"));

            bank.setBankDocument("Uploaded");

            bank.setStatus(
                    (String) row.get("bank_status"));

            response.setBankDetails(bank);
        }

        return response;
    }
}
