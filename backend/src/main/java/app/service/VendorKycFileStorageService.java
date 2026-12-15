package app.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryDocumentUtil;

@Service
public class VendorKycFileStorageService {

    private final CloudinaryDocumentUtil cloudinaryDocumentUtil;

    public VendorKycFileStorageService(
            CloudinaryDocumentUtil cloudinaryDocumentUtil) {

        this.cloudinaryDocumentUtil = cloudinaryDocumentUtil;
    }

    public String storeFile(
            MultipartFile file,
            String documentType) {

        return cloudinaryDocumentUtil.uploadDocument(
                file,
                "cityspace/vendor-registration/kyc",
                documentType
        );
    }
}