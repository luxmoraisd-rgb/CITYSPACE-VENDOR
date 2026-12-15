package app.util;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Component
public class CloudinaryImageUtil {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryImageUtil.class);

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final List<String> ALLOWED_EXTENSIONS =
            List.of("png", "jpg", "jpeg", "webp");

    private static final Set<String> DELIVERY_TYPES =
            Set.of("upload", "private", "authenticated");

    private final Cloudinary cloudinary;
    private final String deliveryType;
    private final long signedUrlTtlSeconds;
    private final FileStorageUtil fileStorageUtil;

    @Autowired
    public CloudinaryImageUtil(
            Cloudinary cloudinary,
            @Value("${cloudinary.delivery-type:private}") String deliveryType,
            @Value("${cloudinary.signed-url-ttl-seconds:3600}") long signedUrlTtlSeconds,
            FileStorageUtil fileStorageUtil) {
        this.cloudinary = cloudinary;
        String normalizedType = StringUtils.hasText(deliveryType)
                ? deliveryType.trim().toLowerCase(Locale.ROOT)
                : "private";
        this.deliveryType = DELIVERY_TYPES.contains(normalizedType) ? normalizedType : "private";
        this.signedUrlTtlSeconds = signedUrlTtlSeconds > 0 ? signedUrlTtlSeconds : 3600L;
        this.fileStorageUtil = fileStorageUtil;
    }

    public CloudinaryImageUtil(
            Cloudinary cloudinary,
            String deliveryType,
            long signedUrlTtlSeconds) {
        this(cloudinary, deliveryType, signedUrlTtlSeconds, null);
    }

    public record CloudinaryAsset(String cloudName, String deliveryType, String publicId, String format) {}

    public List<String> storeFiles(String folderName, MultipartFile[] files) {
        validateFolder(folderName);

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Please select at least one image");
        }

        for (MultipartFile file : files) {
            validateFile(file);
        }

        if (!hasCredentials()) {
            if (fileStorageUtil != null) {
                logger.warn("Cloudinary credentials are not configured; storing files locally in {}", folderName);
                return fileStorageUtil.storeFilesAsUrls(folderName, files);
            }
            ensureConfigured();
        }

        List<String> imageUrls = new ArrayList<>();
        List<String> uploadedPublicIds = new ArrayList<>();

        try {
            for (MultipartFile file : files) {
                Map<String, Object> uploaded = uploadBytes(folderName, file.getBytes());
                String secureUrl = (String) uploaded.get("secure_url");
                String uploadedId = (String) uploaded.get("public_id");
                imageUrls.add(secureUrl);
                if (StringUtils.hasText(uploadedId)) {
                    uploadedPublicIds.add(uploadedId);
                }
            }
            return imageUrls;
        } catch (Exception e) {
            cleanupUploads(uploadedPublicIds);
            throw new IllegalStateException("Failed to upload images to Cloudinary", e);
        }
    }

    public String uploadIfDataUrl(String imageValue, String folderName) {
        if (!StringUtils.hasText(imageValue)) {
            return imageValue;
        }
        String trimmed = imageValue.trim();
        if (!trimmed.startsWith("data:")) {
            return toStorageUrl(trimmed);
        }

        validateFolder(folderName);
        int commaIdx = trimmed.indexOf(',');
        if (commaIdx < 0) {
            throw new IllegalArgumentException("Invalid image data URL");
        }

        String meta = trimmed.substring(5, commaIdx);
        String base64Data = trimmed.substring(commaIdx + 1).replaceAll("\\s+", "");
        String ext = extractExtensionFromMime(meta);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Only PNG, JPG, JPEG and WEBP images are allowed");
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64Data);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid Base64 image payload", ex);
        }

        if (bytes.length == 0) {
            throw new IllegalArgumentException("Image file cannot be empty");
        }
        if (bytes.length > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Each image must be 5 MB or smaller");
        }

        if (!hasCredentials()) {
            if (fileStorageUtil != null) {
                logger.warn("Cloudinary credentials are not configured; saving data URL locally in {}", folderName);
                return fileStorageUtil.saveIfDataUrl(trimmed, folderName, "img");
            }
            ensureConfigured();
        }

        try {
            Map<String, Object> uploaded = uploadBytes(folderName, bytes);
            return (String) uploaded.get("secure_url");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to upload image to Cloudinary", e);
        }
    }

    public String toSignedUrl(String storedValue) {
        if (!StringUtils.hasText(storedValue)) {
            return storedValue;
        }
        String trimmed = storedValue.trim();
        if (trimmed.startsWith("data:") || trimmed.startsWith("blob:")) {
            return trimmed;
        }

        CloudinaryAsset asset = parseAsset(trimmed);
        if (asset == null) {
            return trimmed;
        }

        if ("upload".equals(asset.deliveryType())) {
            return trimmed;
        }

        if (!hasCredentials()) {
            logger.warn("Cloudinary credentials are not configured; returning raw stored URL");
            return trimmed;
        }

        try {
            long expiresAt = Instant.now().getEpochSecond() + signedUrlTtlSeconds;
            Map<String, Object> options = ObjectUtils.asMap(
                    "resource_type", "image",
                    "type", asset.deliveryType(),
                    "expires_at", expiresAt,
                    "attachment", false
            );
            String format = StringUtils.hasText(asset.format()) ? asset.format() : "";
            return cloudinary.privateDownload(asset.publicId(), format, options);
        } catch (Exception e) {
            logger.warn("Failed to sign Cloudinary URL for public_id={}: {}", asset.publicId(), e.getMessage());
            return trimmed;
        }
    }

    public List<String> toSignedUrls(List<String> storedValues) {
        if (storedValues == null) {
            return null;
        }
        List<String> signed = new ArrayList<>(storedValues.size());
        for (String value : storedValues) {
            signed.add(toSignedUrl(value));
        }
        return signed;
    }

    public String toStorageUrl(String valueOrSignedUrl) {
        if (!StringUtils.hasText(valueOrSignedUrl)) {
            return valueOrSignedUrl;
        }
        String trimmed = valueOrSignedUrl.trim();
        if (trimmed.startsWith("data:") || trimmed.startsWith("blob:")) {
            return trimmed;
        }

        CloudinaryAsset asset = parseAsset(trimmed);
        if (asset == null) {
            return trimmed;
        }

        String cloudName = StringUtils.hasText(asset.cloudName())
                ? asset.cloudName()
                : cloudinary.config.cloudName;
        if (!StringUtils.hasText(cloudName)) {
            return trimmed;
        }

        String suffix = StringUtils.hasText(asset.format()) ? "." + asset.format() : "";
        return "https://res.cloudinary.com/"
                + cloudName
                + "/image/"
                + asset.deliveryType()
                + "/"
                + asset.publicId()
                + suffix;
    }

    public List<String> toStorageUrls(List<String> values) {
        if (values == null) {
            return null;
        }
        List<String> normalized = new ArrayList<>(values.size());
        for (String value : values) {
            normalized.add(toStorageUrl(value));
        }
        return normalized;
    }

    public static CloudinaryAsset parseAsset(String url) {
        if (!StringUtils.hasText(url)) {
            return null;
        }
        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }

        String host = uri.getHost();
        if (host == null) {
            return null;
        }

        if ("res.cloudinary.com".equalsIgnoreCase(host)) {
            return parseCdnAsset(uri.getPath());
        }
        if ("api.cloudinary.com".equalsIgnoreCase(host)) {
            return parseApiDownloadAsset(uri);
        }
        return null;
    }

    private static CloudinaryAsset parseCdnAsset(String rawPath) {
        if (!StringUtils.hasText(rawPath)) {
            return null;
        }
        String path = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;
        String[] segments = path.split("/");
        // Expected: <cloudName>/image/<deliveryType>/[s--...--/][v123/]<publicId...>.<ext>
        if (segments.length < 4 || !"image".equalsIgnoreCase(segments[1])) {
            return null;
        }

        String cloudName = segments[0];
        String deliveryType = segments[2].toLowerCase(Locale.ROOT);
        if (!DELIVERY_TYPES.contains(deliveryType)) {
            return null;
        }

        int index = 3;
        if (index < segments.length && segments[index].startsWith("s--") && segments[index].endsWith("--")) {
            index++;
        }
        if (index < segments.length && segments[index].matches("v\\d+")) {
            index++;
        }
        if (index >= segments.length) {
            return null;
        }

        StringBuilder remainder = new StringBuilder();
        for (int i = index; i < segments.length; i++) {
            if (!remainder.isEmpty()) {
                remainder.append('/');
            }
            remainder.append(segments[i]);
        }

        String fullPublicId = remainder.toString();
        String format = "";
        int lastSlash = fullPublicId.lastIndexOf('/');
        int lastDot = fullPublicId.lastIndexOf('.');
        if (lastDot > lastSlash) {
            format = fullPublicId.substring(lastDot + 1).toLowerCase(Locale.ROOT);
            fullPublicId = fullPublicId.substring(0, lastDot);
        }

        if (!StringUtils.hasText(fullPublicId)) {
            return null;
        }
        return new CloudinaryAsset(cloudName, deliveryType, fullPublicId, format);
    }

    private static CloudinaryAsset parseApiDownloadAsset(URI uri) {
        String path = uri.getPath();
        if (!StringUtils.hasText(path) || !path.contains("/image/download")) {
            return null;
        }
        String trimmedPath = path.startsWith("/") ? path.substring(1) : path;
        String[] segments = trimmedPath.split("/");
        // Expected: v1_1/<cloudName>/image/download
        String cloudName = segments.length >= 2 ? segments[1] : "";

        Map<String, String> params = parseQueryParams(uri.getRawQuery());
        String publicId = params.get("public_id");
        if (!StringUtils.hasText(publicId)) {
            return null;
        }
        String deliveryType = params.getOrDefault("type", "private").toLowerCase(Locale.ROOT);
        if (!DELIVERY_TYPES.contains(deliveryType)) {
            deliveryType = "private";
        }
        String format = params.getOrDefault("format", "").toLowerCase(Locale.ROOT);
        return new CloudinaryAsset(cloudName, deliveryType, publicId, format);
    }

    private static Map<String, String> parseQueryParams(String rawQuery) {
        Map<String, String> params = new LinkedHashMap<>();
        if (!StringUtils.hasText(rawQuery)) {
            return params;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                params.put(key, val);
            }
        }
        return params;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> uploadBytes(String folderName, byte[] bytes) throws Exception {
        String publicId = UUID.randomUUID().toString();
        Map<String, Object> uploadResult = cloudinary.uploader().upload(
                bytes,
                ObjectUtils.asMap(
                        "folder", folderName,
                        "public_id", publicId,
                        "resource_type", "image",
                        "type", deliveryType,
                        "overwrite", false
                )
        );
        String secureUrl = (String) uploadResult.get("secure_url");
        if (!StringUtils.hasText(secureUrl)) {
            throw new IllegalStateException("Cloudinary did not return an image URL");
        }
        return uploadResult;
    }

    private void cleanupUploads(List<String> uploadedPublicIds) {
        for (String publicId : uploadedPublicIds) {
            try {
                cloudinary.uploader().destroy(
                        publicId,
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "type", deliveryType
                        )
                );
            } catch (Exception ignored) {
                // Preserve the original upload failure.
            }
        }
    }

    private boolean hasCredentials() {
        return cloudinary != null
                && cloudinary.config != null
                && StringUtils.hasText(cloudinary.config.cloudName)
                && StringUtils.hasText(cloudinary.config.apiKey)
                && StringUtils.hasText(cloudinary.config.apiSecret);
    }

    private void ensureConfigured() {
        if (!hasCredentials()) {
            throw new IllegalStateException(
                    "Cloudinary credentials are not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, and CLOUDINARY_API_SECRET."
            );
        }
    }

    private static String extractExtensionFromMime(String meta) {
        if (!StringUtils.hasText(meta)) {
            return "png";
        }
        String normalized = meta.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("image/")) {
            String sub = normalized.substring(6).split(";")[0].trim();
            if ("jpeg".equals(sub)) {
                return "jpg";
            }
            return sub;
        }
        return "";
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Each image must be 5 MB or smaller");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "" : file.getOriginalFilename()
        );

        if (!StringUtils.hasText(originalFilename) || originalFilename.contains("..")) {
            throw new IllegalArgumentException("Invalid image filename");
        }

        String extension = StringUtils.getFilenameExtension(originalFilename);

        if (!StringUtils.hasText(extension)
                || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Only PNG, JPG, JPEG and WEBP images are allowed");
        }
    }

    private void validateFolder(String folderName) {
        if (!StringUtils.hasText(folderName)) {
            throw new IllegalArgumentException("Cloudinary folder name cannot be empty");
        }

        String normalizedFolder = folderName.replace("\\", "/");
        for (String segment : normalizedFolder.split("/")) {
            if ("..".equals(segment)) {
                throw new IllegalArgumentException("Invalid Cloudinary folder name");
            }
        }
    }
}
