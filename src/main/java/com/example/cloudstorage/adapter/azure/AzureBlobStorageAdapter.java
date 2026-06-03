package com.example.cloudstorage.adapter.azure;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobProperties;
import com.example.cloudstorage.domain.CloudObject;
import com.example.cloudstorage.domain.CloudObjectInfo;
import com.example.cloudstorage.domain.CloudStoragePort;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Optional;

public class AzureBlobStorageAdapter implements CloudStoragePort {

    private final BlobContainerClient containerClient;

    public AzureBlobStorageAdapter(BlobContainerClient containerClient) {
        this.containerClient = containerClient;
    }

    @Override
    public void put(CloudObject object) {
        var blobClient = containerClient.getBlobClient(object.key());
        blobClient.upload(object.content(), object.contentLength(), true);
        blobClient.setHttpHeaders(new com.azure.storage.blob.models.BlobHttpHeaders()
                .setContentType(object.contentType()));
        blobClient.setMetadata(object.metadata());
    }

    @Override
    public Optional<InputStream> get(String key) {
        var blobClient = containerClient.getBlobClient(key);
        if (!blobClient.exists()) {
            return Optional.empty();
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        blobClient.downloadStream(output);
        return Optional.of(new ByteArrayInputStream(output.toByteArray()));
    }

    @Override
    public Optional<CloudObjectInfo> describe(String key) {
        var blobClient = containerClient.getBlobClient(key);
        if (!blobClient.exists()) {
            return Optional.empty();
        }

        BlobProperties properties = blobClient.getProperties();
        return Optional.of(new CloudObjectInfo(
                key,
                properties.getBlobSize(),
                properties.getContentType(),
                properties.getLastModified().toInstant()
        ));
    }

    @Override
    public void delete(String key) {
        containerClient.getBlobClient(key).deleteIfExists();
    }
}
