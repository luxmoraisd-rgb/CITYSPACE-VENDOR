package app.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileStorageUtil {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageUtil.class);

    @Value("${file.upload-dir:uploads}")
    private String uploadDirectory;

    @Value("${server.port:8081}")
    private String serverPort;

    public List<String> storeFilesAsUrls(String relativeDirectory, MultipartFile[] files) {
        String normalizedDir = relativeDirectory == null ? "uploads" : relativeDirectory.replace('\\', '/').replaceAll("^/+|/+$", "");
        List<String> storedPaths = storeFiles(normalizedDir, files);
        List<String> urls = new ArrayList<>(storedPaths.size());
        for (String path : storedPaths) {
            urls.add("http://localhost:" + serverPort + "/uploads/" + path);
        }
        return urls;
    }

    public List<String> storeFiles(String relativeDirectory, MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Select at least one file");
        }

        Path uploadRoot = Paths.get(uploadDirectory).toAbsolutePath().normalize();
        Path destinationDirectory = uploadRoot.resolve(relativeDirectory).normalize();
        if (!destinationDirectory.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid upload directory");
        }

        try {
            Files.createDirectories(destinationDirectory);
            List<String> storedPaths = new ArrayList<>(files.length);
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    throw new IllegalArgumentException("Uploaded files cannot be empty");
                }

                String originalName = Path.of(file.getOriginalFilename() == null
                        ? "upload"
                        : file.getOriginalFilename()).getFileName().toString();
                String extension = "";
                int extensionStart = originalName.lastIndexOf('.');
                if (extensionStart >= 0) {
                    extension = originalName.substring(extensionStart).replaceAll("[^.A-Za-z0-9]", "");
                }

                String storedName = UUID.randomUUID() + extension;
                Path destination = destinationDirectory.resolve(storedName).normalize();
                if (!destination.startsWith(destinationDirectory)) {
                    throw new IllegalArgumentException("Invalid upload filename");
                }
                Files.copy(file.getInputStream(), destination);
                storedPaths.add(relativeDirectory.replace('\\', '/') + "/" + storedName);
            }
            return storedPaths;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to store uploaded files", exception);
        }
    }

    public void deleteFile(String relativePath) {
        Path uploadRoot = Paths.get(uploadDirectory).toAbsolutePath().normalize();
        Path file = uploadRoot.resolve(relativePath).normalize();
        if (!file.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid upload path");
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to delete uploaded file", exception);
        }
    }

    public String saveIfDataUrl(String imageValue, String subFolder, String prefix) {
        if (imageValue == null || imageValue.isBlank()) {
            return imageValue;
        }
        String trimmed = imageValue.trim();
        if (!trimmed.startsWith("data:")) {
            return trimmed;
        }
        int commaIdx = trimmed.indexOf(',');
        if (commaIdx < 0) {
            return trimmed;
        }
        String meta = trimmed.substring(5, commaIdx);
        String base64Data = trimmed.substring(commaIdx + 1);
        String ext = "png";
        if (meta.startsWith("image/")) {
            String sub = meta.substring(6).split(";")[0].trim().toLowerCase();
            if ("jpeg".equals(sub)) ext = "jpg";
            else if (!sub.isBlank() && sub.matches("[a-z0-9]+")) ext = sub;
        }

        try {
            byte[] bytes = Base64.getDecoder().decode(base64Data);
            String folder = (subFolder != null && !subFolder.isBlank()) ? subFolder : "store";
            Path targetDir = Paths.get(uploadDirectory, folder).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);
            String filename = (prefix != null && !prefix.isBlank() ? prefix : folder)
                    + "_" + UUID.randomUUID() + "." + ext;
            Files.write(targetDir.resolve(filename), bytes);
            return "http://localhost:" + serverPort + "/uploads/" + folder + "/" + filename;
        } catch (IllegalArgumentException | IOException ex) {
            logger.warn("Failed to save image file: {}", ex.getMessage());
            return trimmed;
        }
    }
}
