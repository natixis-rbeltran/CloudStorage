package com.example.cloudstorage.adapter.azure;

import com.azure.storage.file.datalake.DataLakeFileSystemClient;
import com.azure.storage.file.datalake.models.PathHttpHeaders;
import com.azure.storage.file.datalake.models.PathProperties;
import com.example.cloudstorage.domain.CloudObject;
import com.example.cloudstorage.domain.CloudObjectInfo;
import com.example.cloudstorage.domain.CloudStoragePort;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Optional;

public class AzureDataLakeStorageAdapter implements CloudStoragePort {

    private final DataLakeFileSystemClient fileSystemClient;

    public AzureDataLakeStorageAdapter(DataLakeFileSystemClient fileSystemClient) {
        this.fileSystemClient = fileSystemClient;
    }

    @Override
    public void put(CloudObject object) {
        var fileClient = fileSystemClient.getFileClient(object.key());
        fileClient.create(true);
        fileClient.append(object.content(), 0, object.contentLength());
        fileClient.flush(object.contentLength(), true);
        fileClient.setHttpHeaders(httpHeadersFor(object));
        fileClient.setMetadata(object.metadata());
    }

    static PathHttpHeaders httpHeadersFor(CloudObject object) {
        return new PathHttpHeaders()
                .setContentType(object.contentType());
    }

    @Override
    public Optional<InputStream> get(String key) {
        var fileClient = fileSystemClient.getFileClient(key);
        if (!fileClient.exists()) {
            return Optional.empty();
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        fileClient.read(output);
        return Optional.of(new ByteArrayInputStream(output.toByteArray()));
    }

    @Override
    public Optional<CloudObjectInfo> describe(String key) {
        var fileClient = fileSystemClient.getFileClient(key);
        if (!fileClient.exists()) {
            return Optional.empty();
        }

        PathProperties properties = fileClient.getProperties();
        return Optional.of(new CloudObjectInfo(
                key,
                properties.getFileSize(),
                properties.getContentType(),
                properties.getLastModified().toInstant()
        ));
    }

    @Override
    public void delete(String key) {
        fileSystemClient.getFileClient(key).deleteIfExists();
    }
}
