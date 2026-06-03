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
                .withPropertyValues(propertiesFor("S3"))
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(S3CloudStorageAdapter.class));
    }

    @Test
    void selectsAzureBlobAdapter() {
        contextRunner
                .withPropertyValues(propertiesFor("AZURE_BLOB"))
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(AzureBlobStorageAdapter.class));
    }

    @Test
    void selectsAzureDataLakeAdapter() {
        contextRunner
                .withPropertyValues(propertiesFor("AZURE_ADLS2"))
                .run(context -> assertThat(context.getBean(CloudStoragePort.class))
                        .isInstanceOf(AzureDataLakeStorageAdapter.class));
    }

    @Test
    void exposesNamedStorageAdaptersSideBySide() {
        contextRunner
                .withPropertyValues(propertiesFor("AZURE_BLOB"))
                .run(context -> {
                    assertThat(context.getBean("s3StoragePort"))
                            .isInstanceOf(S3CloudStorageAdapter.class);
                    assertThat(context.getBean("azureBlobStoragePort"))
                            .isInstanceOf(AzureBlobStorageAdapter.class);
                    assertThat(context.getBean("azureAdlsStoragePort"))
                            .isInstanceOf(AzureDataLakeStorageAdapter.class);
                });
    }

    private CloudStorageProperties properties() {
        CloudStorageProperties properties = new CloudStorageProperties();
        properties.getS3().setBucket("bucket");
        properties.getS3().setRegion("us-east-1");
        properties.getAzure().getBlob().setAccountName("blobaccount");
        properties.getAzure().getBlob().setContainerName("container");
        properties.getAzure().getAdls().setAccountName("adlsaccount");
        properties.getAzure().getAdls().setFileSystemName("filesystem");
        return properties;
    }

    private String[] propertiesFor(String provider) {
        return new String[] {
                "cloud.storage.provider=" + provider,
                "cloud.storage.s3.bucket=bucket",
                "cloud.storage.s3.region=us-east-1",
                "cloud.storage.azure.blob.account-name=blobaccount",
                "cloud.storage.azure.blob.container-name=container",
                "cloud.storage.azure.adls.account-name=adlsaccount",
                "cloud.storage.azure.adls.file-system-name=filesystem"
        };
    }
}
