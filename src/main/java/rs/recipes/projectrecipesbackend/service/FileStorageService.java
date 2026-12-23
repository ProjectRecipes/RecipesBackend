package rs.recipes.projectrecipesbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "webm", "mov");
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public void validateImage(MultipartFile file) {
        validate(file, "image/", IMAGE_EXTENSIONS, MAX_IMAGE_SIZE,
                "Photo must be a PNG, JPG, WebP or GIF image.", "Photo must be 10 MB or smaller.");
    }

    public void validateVideo(MultipartFile file) {
        validate(file, "video/", VIDEO_EXTENSIONS, MAX_VIDEO_SIZE,
                "Video must be an MP4, WebM or MOV file.", "Video must be 100 MB or smaller.");
    }

    public String store(MultipartFile file, String folder) {
        String fileName = UUID.randomUUID() + "." + extension(file);
        try (InputStream input = file.getInputStream()) {
            Path dir = Paths.get(uploadDir, folder).toAbsolutePath();
            Files.createDirectories(dir);
            Files.copy(input, dir.resolve(fileName));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "File could not be saved.", e);
        }
        return "/uploads/" + folder + "/" + fileName;
    }

    public void deleteAfterCommit(String storedPath) {
        if (storedPath == null || !storedPath.startsWith("/uploads/")) {
            return;
        }
        Path file = Paths.get(uploadDir).toAbsolutePath().resolve(storedPath.substring("/uploads/".length()));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException ignored) {
                }
            }
        });
    }

    private void validate(MultipartFile file, String typePrefix, Set<String> extensions, long maxSize,
                          String typeMessage, String sizeMessage) {
        String contentType = file.getContentType();
        if (file.isEmpty() || contentType == null || !contentType.startsWith(typePrefix)
                || !extensions.contains(extension(file))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, typeMessage);
        }
        if (file.getSize() > maxSize) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, sizeMessage);
        }
    }

    private static String extension(MultipartFile file) {
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        return extension == null ? "" : extension.toLowerCase();
    }
}