package com.artcenter.common.ports;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Local filesystem fallback adapter for artwork media during offline development.
 * Production/demo deployments swap in a Cloudinary implementation of {@link MediaStoragePort}.
 */
@Component
public class LocalMediaStorageAdapter implements MediaStoragePort {

    private final Path rootDir;

    public LocalMediaStorageAdapter(@Value("${artcenter.storage.local-dir:./uploads}") String localDir) {
        this.rootDir = Path.of(localDir).toAbsolutePath().normalize();
    }

    @Override
    public StoredMedia store(String folder, String filename, String contentType, byte[] bytes) {
        String safeName = UUID.randomUUID() + "-" + filename.replaceAll("[^a-zA-Z0-9._-]", "_");
        String objectKey = folder + "/" + safeName;
        Path target = rootDir.resolve(objectKey).normalize();
        if (!target.startsWith(rootDir)) {
            throw new IllegalArgumentException("Invalid storage path.");
        }
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to persist media locally.", ex);
        }
        return new StoredMedia(objectKey, "/uploads/" + objectKey, bytes.length, contentType);
    }

    @Override
    public void delete(String objectKey) {
        Path target = rootDir.resolve(objectKey).normalize();
        if (target.startsWith(rootDir)) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
            }
        }
    }
}
