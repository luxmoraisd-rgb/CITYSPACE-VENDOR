package app.util;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Component
public class CloudinaryDocumentUtil {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryDocumentUtil.class);

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "png", "jpg", "jpeg", "webp");

    private static final Set<String> IMAGE_CONTENT_TYPES =
            Set.of("image/png", "image/jpeg", "image/jpg", "image/webp");

    private static final Set<String> DELIVERY_TYPES =
            Set.of("upload", "private", "authenticated");

    private static final Set<String> RESOURCE_TYPES =
            Set.of("image", "raw");

    private final Cloudinary cloudinary;
    private final String deliveryType;
    private final long signedUrlTtlSeconds;

    public CloudinaryDocumentUtil(
            Cloudinary cloudinary,
            @Value("${cloudinary.delivery-type:private}") String deliveryType,
            @Value("${cloudinary.signed-url-ttl-seconds:3600}") long signedUrlTtlSeconds) {
        this.cloudinary = cloudinary;
        String normalizedType = StringUtils.hasText(deliveryType)
                ? deliveryType.trim().toLowerCase(Locale.ROOT)
                : "private";
        this.deliveryType = DELIVERY_TYPES.contains(normalizedType) ? normalizedType : "private";
        this.signedUrlTtlSeconds = signedUrlTtlSeconds > 0 ? signedUrlTtlSeconds : 3600L;
    }

    public record CloudinaryDocumentAsset(
            String cloudName,
            String resourceType,
            String deliveryType,
            String publicId,
            String format) {}

    public String uploadDocument(
            MultipartFile file,
            String folderName,
            String documentType) {

        validateFolder(folderName);
        String extension = validateDocument(file, documentType);
        ensureConfigured();

        boolean isPdf = "pdf".equals(extension);
        String resourceType = isPdf ? "raw" : "image";
        String prefix = sanitizePrefix(documentType);
        String publicId = prefix + "_" + UUID.randomUUID() + (isPdf ? ".pdf" : "");

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", normalizeFolder(folderName),
                            "public_id", publicId,
                            "resource_type", resourceType,
                            "type", deliveryType,
                            "overwrite", false
                    )
            );
            String secureUrl = (String) uploadResult.get("secure_url");
            if (!StringUtils.hasText(secureUrl)) {
                throw new IllegalStateException("Cloudinary did not return a document URL");
            }
            return secureUrl;
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to upload " + prefix + " document to Cloudinary", ex);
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

        CloudinaryDocumentAsset asset = parseDocumentAsset(trimmed);
        if (asset == null) {
            return trimmed;
        }

        if ("upload".equals(asset.deliveryType())) {
            return trimmed;
        }

        if (!hasCredentials()) {
            logger.warn("Cloudinary credentials are not configured; returning raw stored document URL");
            return trimmed;
        }

        try {
            long expiresAt = Instant.now().getEpochSecond() + signedUrlTtlSeconds;
            Map<String, Object> options = ObjectUtils.asMap(
                    "resource_type", asset.resourceType(),
                    "type", asset.deliveryType(),
                    "expires_at", expiresAt,
                    "attachment", false
            );
            String format = "raw".equals(asset.resourceType())
                    ? ""
                    : (StringUtils.hasText(asset.format()) ? asset.format() : "");
            return cloudinary.privateDownload(asset.publicId(), format, options);
        } catch (Exception ex) {
            logger.warn("Failed to sign Cloudinary document URL for public_id={}: {}",
                    asset.publicId(), ex.getMessage());
            return trimmed;
        }
    }

    public String toStorageUrl(String valueOrSignedUrl) {
        if (!StringUtils.hasText(valueOrSignedUrl)) {
            return valueOrSignedUrl;
        }
        String trimmed = valueOrSignedUrl.trim();
        if (trimmed.startsWith("data:") || trimmed.startsWith("blob:")) {
            return trimmed;
        }

        CloudinaryDocumentAsset asset = parseDocumentAsset(trimmed);
        if (asset == null) {
            return trimmed;
        }

        String cloudName = StringUtils.hasText(asset.cloudName())
                ? asset.cloudName()
                : cloudinary.config.cloudName;
        if (!StringUtils.hasText(cloudName)) {
            return trimmed;
        }

        String suffix = !"raw".equals(asset.resourceType()) && StringUtils.hasText(asset.format())
                ? "." + asset.format()
                : "";
        return "https://res.cloudinary.com/"
                + cloudName
                + "/"
                + asset.resourceType()
                + "/"
                + asset.deliveryType()
                + "/"
                + asset.publicId()
                + suffix;
    }

    public static CloudinaryDocumentAsset parseDocumentAsset(String url) {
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

    private static CloudinaryDocumentAsset parseCdnAsset(String rawPath) {
        if (!StringUtils.hasText(rawPath)) {
            return null;
        }
        String path = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;
        String[] segments = path.split("/");
        // Expected: <cloudName>/<resourceType>/<deliveryType>/[s--...--/][v123/]<publicId...>
        if (segments.length < 4) {
            return null;
        }

        String cloudName = segments[0];
        String resourceType = segments[1].toLowerCase(Locale.ROOT);
        String deliveryType = segments[2].toLowerCase(Locale.ROOT);
        if (!RESOURCE_TYPES.contains(resourceType) || !DELIVERY_TYPES.contains(deliveryType)) {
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
            if (!"raw".equals(resourceType)) {
                fullPublicId = fullPublicId.substring(0, lastDot);
            }
        }

        if (!StringUtils.hasText(fullPublicId)) {
            return null;
        }
        return new CloudinaryDocumentAsset(cloudName, resourceType, deliveryType, fullPublicId, format);
    }

    private static CloudinaryDocumentAsset parseApiDownloadAsset(URI uri) {
        String path = uri.getPath();
        if (!StringUtils.hasText(path) || (!path.contains("/image/download") && !path.contains("/raw/download"))) {
            return null;
        }
        String trimmedPath = path.startsWith("/") ? path.substring(1) : path;
        String[] segments = trimmedPath.split("/");
        // Expected: v1_1/<cloudName>/<resourceType>/download
        String cloudName = segments.length >= 2 ? segments[1] : "";
        String resourceType = segments.length >= 3 && "raw".equalsIgnoreCase(segments[2]) ? "raw" : "image";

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
        return new CloudinaryDocumentAsset(cloudName, resourceType, deliveryType, publicId, format);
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

    private String validateDocument(MultipartFile file, String documentType) {
        String label = StringUtils.hasText(documentType) ? documentType.trim() : "document";
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(label + " document is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(label + " file size must not exceed 5 MB");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "" : file.getOriginalFilename()
        );
        if (!StringUtils.hasText(originalFilename) || originalFilename.contains("..")) {
            throw new IllegalArgumentException("Invalid " + label + " filename");
        }

        String rawExtension = StringUtils.getFilenameExtension(originalFilename);
        String extension = rawExtension != null ? rawExtension.toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(label + " must be a PDF, PNG, JPG, JPEG, or WEBP file");
        }

        String contentType = file.getContentType() != null
                ? file.getContentType().trim().toLowerCase(Locale.ROOT)
                : "";
        if (StringUtils.hasText(contentType) && !"application/octet-stream".equals(contentType)) {
            if ("pdf".equals(extension) && !"application/pdf".equals(contentType)) {
                throw new IllegalArgumentException("Invalid PDF content type for " + label);
            }
            if (!"pdf".equals(extension) && !IMAGE_CONTENT_TYPES.contains(contentType)) {
                throw new IllegalArgumentException("Invalid image content type for " + label);
            }
        }

        return extension;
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

    private void validateFolder(String folderName) {
        if (!StringUtils.hasText(folderName)) {
            throw new IllegalArgumentException("Cloudinary folder name cannot be empty");
        }
        String normalizedFolder = normalizeFolder(folderName);
        for (String segment : normalizedFolder.split("/")) {
            if ("..".equals(segment)) {
                throw new IllegalArgumentException("Invalid Cloudinary folder name");
            }
        }
    }

    private static String normalizeFolder(String folderName) {
        return folderName.trim().replace("\\", "/").replaceAll("^/+|/+$", "");
    }

    private static String sanitizePrefix(String documentType) {
        if (!StringUtils.hasText(documentType)) {
            return "document";
        }
        String sanitized = documentType.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-");
        return StringUtils.hasText(sanitized) ? sanitized : "document";
    }
}
