
package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorAuthDao;
import app.dto.VendorKycRequest;
import app.entity.VendorAuth;
import app.repository.VendorKycRepository;
import app.service.VendorKycEncryptionService;
import app.service.VendorKycFileStorageService;
import app.util.KycValidationUtil;
@Service
public class VendorKycServiceImpl {

    private final VendorAuthDao vendorAuthDao;
    private final VendorKycRepository vendorKycRepository;
    private final VendorKycEncryptionService encryptionService;
    private final VendorKycFileStorageService fileStorageService;

    public VendorKycServiceImpl(
            VendorAuthDao vendorAuthDao,
            VendorKycRepository vendorKycRepository,
            VendorKycEncryptionService encryptionService,
            VendorKycFileStorageService fileStorageService) {

        this.vendorAuthDao = vendorAuthDao;
        this.vendorKycRepository = vendorKycRepository;
        this.encryptionService = encryptionService;
        this.fileStorageService = fileStorageService;
    }

     @Transactional
    public String submitKyc(VendorKycRequest request) {

        // 1. Validate PAN number and PAN name
        if (!KycValidationUtil.isValidPan(
                request.getPanNumber(),
                request.getPanName())) {

            throw new IllegalArgumentException(
                    "Invalid PAN number or PAN name");
        }

        // 2. Validate uploaded documents
        if (request.getAadhaarFront() == null
                || request.getAadhaarFront().isEmpty()
                || request.getAadhaarBack() == null
                || request.getAadhaarBack().isEmpty()
                || request.getPanDocument() == null
                || request.getPanDocument().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please upload all required KYC documents");
        }

        VendorAuth vendor = vendorAuthDao.findByVendorId(request.getVendorId())
                .or(() -> vendorAuthDao.findByUsername(request.getVendorId()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vendor account was not found"));

        // 3. Encrypt sensitive information
        String encryptedAadhaar =
                encryptionService.encrypt(request.getAadhaarNumber());

        String encryptedPan =
                encryptionService.encrypt(request.getPanNumber());

        // 4. Store documents privately
        String aadhaarFrontPath =
                fileStorageService.storeFile(
                        request.getAadhaarFront(), "aadhaar-front");

        String aadhaarBackPath =
                fileStorageService.storeFile(
                        request.getAadhaarBack(), "aadhaar-back");

        String panDocumentPath =
                fileStorageService.storeFile(
                        request.getPanDocument(), "pan-document");

        // 5. Save KYC details
        int result = vendorKycRepository.saveKyc(
                vendor.getVendorId(),
                encryptedAadhaar,
                request.getAadhaarName(),
                request.getDateOfBirth(),
                aadhaarFrontPath,
                aadhaarBackPath,
                encryptedPan,
                request.getPanName(),
                panDocumentPath
        );

        if (result != 1) {
            throw new IllegalStateException(
                    "Unable to submit KYC details");
        }

        return "KYC details submitted successfully";
    }
}
