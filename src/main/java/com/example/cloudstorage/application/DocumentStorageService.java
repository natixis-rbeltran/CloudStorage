package com.example.cloudstorage.application;

import com.example.cloudstorage.domain.CloudObject;
import com.example.cloudstorage.domain.CloudObjectInfo;
import com.example.cloudstorage.domain.CloudStoragePort;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

@Service
public class DocumentStorageService {

    private final CloudStoragePort storage;

    public DocumentStorageService(CloudStoragePort storage) {
        this.storage = storage;
    }

    public void storeDocument(String key, InputStream content, long contentLength, String contentType) {
        storage.put(new CloudObject(key, content, contentLength, contentType, Map.of()));
    }

    public Optional<InputStream> readDocument(String key) {
        return storage.get(key);
    }

    public Optional<CloudObjectInfo> describeDocument(String key) {
        return storage.describe(key);
    }

    public void deleteDocument(String key) {
        storage.delete(key);
    }
}
