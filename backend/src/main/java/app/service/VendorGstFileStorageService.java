
package app.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryDocumentUtil;

@Service
public class VendorGstFileStorageService {

    private final CloudinaryDocumentUtil cloudinaryDocumentUtil;

    public VendorGstFileStorageService(
            CloudinaryDocumentUtil cloudinaryDocumentUtil) {

        this.cloudinaryDocumentUtil = cloudinaryDocumentUtil;
    }

    public String storeFile(MultipartFile file) {

        return cloudinaryDocumentUtil.uploadDocument(
                file,
                "cityspace/vendor-registration/gst",
                "gst-certificate"
        );
    }
}
