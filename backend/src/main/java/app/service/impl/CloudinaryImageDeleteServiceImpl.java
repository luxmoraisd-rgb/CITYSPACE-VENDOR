package app.service.impl;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import app.service.CloudinaryImageDeleteService;
import app.util.CloudinaryImageUtil;
import app.util.CloudinaryImageUtil.CloudinaryAsset;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CloudinaryImageDeleteServiceImpl implements CloudinaryImageDeleteService {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryImageDeleteServiceImpl.class);

    private final Cloudinary cloudinary;

    @Override
    public void deleteFile(String secureUrl) {
        if (!StringUtils.hasText(secureUrl)) {
            throw new IllegalArgumentException("Cloudinary image URL is required");
        }

        CloudinaryAsset asset = CloudinaryImageUtil.parseAsset(secureUrl);
        if (asset == null) {
            logger.debug("Skipping Cloudinary delete for non-Cloudinary image URL: {}", secureUrl);
            return;
        }

        if (cloudinary == null
                || cloudinary.config == null
                || !StringUtils.hasText(cloudinary.config.apiKey)
                || !StringUtils.hasText(cloudinary.config.apiSecret)) {
            throw new IllegalStateException(
                    "Cloudinary credentials are not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, and CLOUDINARY_API_SECRET."
            );
        }

        try {
            Map<?, ?> result = cloudinary.uploader().destroy(
                    asset.publicId(),
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "type", asset.deliveryType(),
                            "invalidate", true
                    )
            );

            Object deleteStatusObj = result.get("result");
            String deleteStatus = deleteStatusObj == null ? "" : deleteStatusObj.toString();
            if (!"ok".equals(deleteStatus) && !"not found".equals(deleteStatus)) {
                throw new IllegalStateException("Cloudinary deletion failed: " + deleteStatus);
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to delete image from Cloudinary", e);
        }
    }
}
