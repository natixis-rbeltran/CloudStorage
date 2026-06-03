package com.example.cloudstorage.domain;

import java.io.InputStream;
import java.util.Map;
import java.util.Objects;

public record CloudObject(
        String key,
        InputStream content,
        long contentLength,
        String contentType,
        Map<String, String> metadata
) {

    public CloudObject {
        Objects.requireNonNull(key, "key is required");
        Objects.requireNonNull(content, "content is required");
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
