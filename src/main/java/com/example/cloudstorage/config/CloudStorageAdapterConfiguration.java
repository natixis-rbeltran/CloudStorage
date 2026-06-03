package com.example.cloudstorage.config;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.file.datalake.DataLakeFileSystemClient;
import com.azure.storage.file.datalake.DataLakeServiceClientBuilder;
import com.example.cloudstorage.adapter.aws.S3CloudStorageAdapter;
import com.example.cloudstorage.adapter.azure.AzureBlobStorageAdapter;
import com.example.cloudstorage.adapter.azure.AzureDataLakeStorageAdapter;
import com.example.cloudstorage.domain.CloudStoragePort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class CloudStorageAdapterConfiguration {

    @Bean
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "S3", matchIfMissing = true)
    CloudStoragePort s3CloudStoragePort(CloudStorageProperties properties) {
        S3Client s3Client = S3Client.builder()
                .region(Region.of(properties.getS3().getRegion()))
                .build();

        return new S3CloudStorageAdapter(s3Client, properties.getS3().getBucket());
    }

    @Bean
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "AZURE_BLOB")
    CloudStoragePort azureBlobCloudStoragePort(CloudStorageProperties properties) {
        String endpoint = "https://" + properties.getAzure().getAccountName() + ".blob.core.windows.net";
        BlobContainerClient containerClient = new BlobServiceClientBuilder()
                .endpoint(endpoint)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient()
                .getBlobContainerClient(properties.getAzure().getContainerName());

        return new AzureBlobStorageAdapter(containerClient);
    }

    @Bean
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "AZURE_ADLS2")
    CloudStoragePort azureDataLakeCloudStoragePort(CloudStorageProperties properties) {
        String endpoint = "https://" + properties.getAzure().getAccountName() + ".dfs.core.windows.net";
        DataLakeFileSystemClient fileSystemClient = new DataLakeServiceClientBuilder()
                .endpoint(endpoint)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient()
                .getFileSystemClient(properties.getAzure().getFileSystemName());

        return new AzureDataLakeStorageAdapter(fileSystemClient);
    }
}
