
package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dto.VendorGstRequest;
import app.repository.VendorGstRepository;
import app.service.VendorGstFileStorageService;

@Service
public class VendorGstServiceImpl {

    private final VendorGstRepository vendorGstRepository;
    private final VendorGstFileStorageService fileStorageService;

    public VendorGstServiceImpl(
            VendorGstRepository vendorGstRepository,
            VendorGstFileStorageService fileStorageService) {

        this.vendorGstRepository = vendorGstRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public String submitGst(VendorGstRequest request) {

        // Validate GST certificate
        if (request.getGstCertificate() == null
                || request.getGstCertificate().isEmpty()) {

            throw new IllegalArgumentException(
                    "GST certificate is required");
        }

        String registrationNumber = request.getRegistrationNumber().trim();

        if (registrationNumber.length() > 20) {
            throw new IllegalArgumentException(
                    "Registration number cannot exceed 20 characters");
        }

        if (!registrationNumber.matches("^[A-Za-z0-9]+$")) {
            throw new IllegalArgumentException(
                    "Registration number must contain only letters and numbers");
        }

        // Store GST certificate privately
        String gstCertificatePath = fileStorageService.storeFile(
                request.getGstCertificate());

        // Save GST details
        int result = vendorGstRepository.saveGst(
                request.getVendorId().trim(),
                request.getGstNumber().trim().toUpperCase(),
                request.getLegalName().trim(),
                request.getBusinessType().trim(),
                registrationNumber,
                request.getBusinessAddress().trim(),
                gstCertificatePath);

        if (result != 1) {
            throw new IllegalStateException(
                    "Unable to submit GST details");
        }

        return "GST details submitted successfully";
    }
}
