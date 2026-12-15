package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dto.VendorBankRequest;
import app.repository.VendorBankRepository;
import app.service.VendorBankFileStorageService;
import app.service.VendorBankService;

@Service
public class VendorBankServiceImpl implements VendorBankService {

    private final VendorBankRepository vendorBankRepository;
    private final VendorBankFileStorageService fileStorageService;

    public VendorBankServiceImpl(
            VendorBankRepository vendorBankRepository,
            VendorBankFileStorageService fileStorageService) {

        this.vendorBankRepository = vendorBankRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public String submitBankDetails(VendorBankRequest request) {

        String bankDocumentPath =
                fileStorageService.storeBankDocument(request.getBankDocument());

        int rowsInserted = vendorBankRepository.saveBankDetails(
            request.getVendorId().trim(),
            request.getAccountNumber().trim(),
            request.getAccountHolderName().trim(),
            request.getBankName().trim(),
            request.getIfscCode().trim().toUpperCase(),
            request.getBranchAddress().trim(),
            bankDocumentPath
        );

        if (rowsInserted == 0) {
            throw new RuntimeException("Failed to save bank details");
        }

        return "Bank details submitted successfully";
    }
}