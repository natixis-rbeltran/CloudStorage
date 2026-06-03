package com.example.cloudstorage.config;

import com.example.cloudstorage.adapter.aws.S3CloudStorageAdapter;
import com.example.cloudstorage.adapter.azure.AzureBlobStorageAdapter;
import com.example.cloudstorage.adapter.azure.AzureDataLakeStorageAdapter;
import com.example.cloudstorage.domain.CloudStoragePort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class CloudStorageAdapterConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(CloudStorageAdapterConfiguration.class)
            .withBean(CloudStorageProperties.class, this::properties);

    @Test
    void selectsS3Adapter() {
        contextRunner
                .withPropertyValues("cloud.storage.provider=S3")
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(S3CloudStorageAdapter.class));
    }

    @Test
    void selectsAzureBlobAdapter() {
        contextRunner
                .withPropertyValues("cloud.storage.provider=AZURE_BLOB")
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(AzureBlobStorageAdapter.class));
    }

    @Test
    void selectsAzureDataLakeAdapter() {
        contextRunner
                .withPropertyValues("cloud.storage.provider=AZURE_ADLS2")
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(AzureDataLakeStorageAdapter.class));
    }

    private CloudStorageProperties properties() {
        CloudStorageProperties properties = new CloudStorageProperties();
        properties.getS3().setBucket("bucket");
        properties.getS3().setRegion("us-east-1");
        properties.getAzure().setAccountName("account");
        properties.getAzure().setContainerName("container");
        properties.getAzure().setFileSystemName("filesystem");
        return properties;
    }
}
