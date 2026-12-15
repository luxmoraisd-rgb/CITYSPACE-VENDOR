package app.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryDocumentUtil;

@Service
public class VendorBankFileStorageService {

    private final CloudinaryDocumentUtil cloudinaryDocumentUtil;

    public VendorBankFileStorageService(
            CloudinaryDocumentUtil cloudinaryDocumentUtil) {

        this.cloudinaryDocumentUtil = cloudinaryDocumentUtil;
    }

    public String storeBankDocument(MultipartFile file) {

        return cloudinaryDocumentUtil.uploadDocument(
                file,
                "cityspace/vendor-registration/bank",
                "bank-document"
        );
    }
}