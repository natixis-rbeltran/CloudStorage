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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class CloudStorageAdapterConfiguration {

    @Bean
    @ConditionalOnProperty(name = {"cloud.storage.s3.bucket", "cloud.storage.s3.region"})
    CloudStoragePort s3StoragePort(CloudStorageProperties properties) {
        S3Client s3Client = S3Client.builder()
                .region(Region.of(properties.getS3().getRegion()))
                .build();

        return new S3CloudStorageAdapter(s3Client, properties.getS3().getBucket());
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "S3", matchIfMissing = true)
    CloudStoragePort s3CloudStoragePort(
            @Qualifier("s3StoragePort") CloudStoragePort s3StoragePort) {
        return s3StoragePort;
    }

    @Bean
    @ConditionalOnProperty(name = {
            "cloud.storage.azure.blob.account-name",
            "cloud.storage.azure.blob.container-name"
    })
    CloudStoragePort azureBlobStoragePort(CloudStorageProperties properties) {
        String endpoint = "https://" + properties.getAzure().getBlob().getAccountName() + ".blob.core.windows.net";
        BlobContainerClient containerClient = new BlobServiceClientBuilder()
                .endpoint(endpoint)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient()
                .getBlobContainerClient(properties.getAzure().getBlob().getContainerName());

        return new AzureBlobStorageAdapter(containerClient);
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "AZURE_BLOB")
    CloudStoragePort azureBlobCloudStoragePort(
            @Qualifier("azureBlobStoragePort") CloudStoragePort azureBlobStoragePort) {
        return azureBlobStoragePort;
    }

    @Bean
    @ConditionalOnProperty(name = {
            "cloud.storage.azure.adls.account-name",
            "cloud.storage.azure.adls.file-system-name"
    })
    CloudStoragePort azureAdlsStoragePort(CloudStorageProperties properties) {
        String endpoint = "https://" + properties.getAzure().getAdls().getAccountName() + ".dfs.core.windows.net";
        DataLakeFileSystemClient fileSystemClient = new DataLakeServiceClientBuilder()
                .endpoint(endpoint)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient()
                .getFileSystemClient(properties.getAzure().getAdls().getFileSystemName());

        return new AzureDataLakeStorageAdapter(fileSystemClient);
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "cloud.storage.provider", havingValue = "AZURE_ADLS2")
    CloudStoragePort azureDataLakeCloudStoragePort(
            @Qualifier("azureAdlsStoragePort") CloudStoragePort azureAdlsStoragePort) {
        return azureAdlsStoragePort;
    }
}
