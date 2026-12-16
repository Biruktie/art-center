package com.artcenter.common.ports;

/**
 * Abstraction over external object/media storage (ART-105: Cloudinary vs. local dev).
 */
public interface MediaStoragePort {

    StoredMedia store(String folder, String filename, String contentType, byte[] bytes);

    void delete(String objectKey);

    record StoredMedia(String objectKey, String url, long sizeBytes, String contentType) {
    }
}
