package com.example.cloudstorage.domain;

import java.time.Instant;

public record CloudObjectInfo(
        String key,
        long contentLength,
        String contentType,
        Instant lastModified
) {
}
