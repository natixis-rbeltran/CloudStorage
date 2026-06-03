package com.example.cloudstorage.adapter.aws;

import com.example.cloudstorage.domain.CloudObject;
import com.example.cloudstorage.domain.CloudObjectInfo;
import com.example.cloudstorage.domain.CloudStoragePort;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.InputStream;
import java.util.Optional;

public class S3CloudStorageAdapter implements CloudStoragePort {

    private final S3Client s3Client;
    private final String bucket;

    public S3CloudStorageAdapter(S3Client s3Client, String bucket) {
        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    @Override
    public void put(CloudObject object) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(object.key())
                .contentType(object.contentType())
                .metadata(object.metadata())
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(object.content(), object.contentLength()));
    }

    @Override
    public Optional<InputStream> get(String key) {
        try {
            ResponseInputStream<GetObjectResponse> response = s3Client.getObject(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build());
            return Optional.of(response);
        } catch (NoSuchKeyException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<CloudObjectInfo> describe(String key) {
        try {
            var response = s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build());

            return Optional.of(new CloudObjectInfo(
                    key,
                    response.contentLength(),
                    response.contentType(),
                    response.lastModified()
            ));
        } catch (NoSuchKeyException exception) {
            return Optional.empty();
        } catch (S3Exception exception) {
            if (exception.statusCode() == 404) {
                return Optional.empty();
            }
            throw exception;
        }
    }

    @Override
    public void delete(String key) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }
}
