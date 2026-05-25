package ua.edu.diploma.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ua.edu.diploma.config.UploadProperties;
import ua.edu.diploma.exception.ApiException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MaterialImageStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    private final UploadProperties uploadProperties;

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > uploadProperties.getMaxFileSizeBytes()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Image must be smaller than 5 MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Allowed formats: JPEG, PNG, WebP, GIF");
        }

        String extension = extensionFor(contentType);
        String fileName = UUID.randomUUID() + extension;

        try {
            Path dir = materialsDir();
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName).normalize();
            if (!target.startsWith(dir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path");
            }
            file.transferTo(target);
            return "/api/files/materials/" + fileName;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save image");
        }
    }

    public Path resolve(String fileName) {
        String safeName = Path.of(fileName).getFileName().toString();
        Path file = materialsDir().resolve(safeName).normalize();
        Path dir = materialsDir().normalize();
        if (!file.startsWith(dir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file name");
        }
        return file;
    }

    private Path materialsDir() {
        return Path.of(uploadProperties.getDirectory()).resolve("materials").toAbsolutePath().normalize();
    }

    private static String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }
}
