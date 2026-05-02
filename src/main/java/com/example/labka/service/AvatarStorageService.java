package com.example.labka.service;

import com.example.labka.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;

@Service
public class AvatarStorageService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    private final Path avatarDirectory;

    public AvatarStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.avatarDirectory = Paths.get(uploadDir, "avatars").toAbsolutePath().normalize();
    }

    public String storeAvatar(String username, MultipartFile avatarFile, String currentAvatarUrl) {
        if (avatarFile == null || avatarFile.isEmpty()) {
            return currentAvatarUrl;
        }
        validate(avatarFile);

        try {
            Files.createDirectories(avatarDirectory);
            String extension = resolveExtension(avatarFile.getOriginalFilename());
            String sanitizedUsername = sanitizeUsername(username);
            String fileName = sanitizedUsername + "-" + System.currentTimeMillis() + extension;
            Path targetFile = avatarDirectory.resolve(fileName).normalize();

            if (!targetFile.startsWith(avatarDirectory)) {
                throw new BadRequestException("Invalid avatar file name");
            }

            Files.copy(avatarFile.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            deletePreviousAvatar(currentAvatarUrl);
            return "/uploads/avatars/" + fileName;
        } catch (IOException ex) {
            throw new BadRequestException("Avatar file could not be saved");
        }
    }

    private void validate(MultipartFile avatarFile) {
        if (avatarFile.getSize() > MAX_SIZE_BYTES) {
            throw new BadRequestException("Avatar file size must be at most 5 MB");
        }
        String extension = resolveExtension(avatarFile.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Avatar must be JPG, PNG, WEBP, or GIF");
        }
        String contentType = avatarFile.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BadRequestException("Avatar file must be an image");
        }
    }

    private void deletePreviousAvatar(String currentAvatarUrl) throws IOException {
        if (currentAvatarUrl == null || !currentAvatarUrl.startsWith("/uploads/avatars/")) {
            return;
        }
        String currentFileName = currentAvatarUrl.substring("/uploads/avatars/".length());
        if (currentFileName.isBlank()) {
            return;
        }
        Path existingFile = avatarDirectory.resolve(currentFileName).normalize();
        if (existingFile.startsWith(avatarDirectory)) {
            Files.deleteIfExists(existingFile);
        }
    }

    private String resolveExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new BadRequestException("Avatar file name is required");
        }
        int extensionIndex = originalFilename.lastIndexOf('.');
        if (extensionIndex < 0) {
            throw new BadRequestException("Avatar file extension is required");
        }
        return originalFilename.substring(extensionIndex).toLowerCase(Locale.ROOT);
    }

    private String sanitizeUsername(String username) {
        if (username == null || username.isBlank()) {
            return "user";
        }
        return username.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }
}
