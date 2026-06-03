package com.example.cloudstorage.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cloud.storage")
public class CloudStorageProperties {

    @NotNull
    private Provider provider = Provider.S3;

    private final S3 s3 = new S3();

    private final Azure azure = new Azure();

    public Provider getProvider() {
        return provider;
    }

    public void setProvider(Provider provider) {
        this.provider = provider;
    }

    public S3 getS3() {
        return s3;
    }

    public Azure getAzure() {
        return azure;
    }

    public enum Provider {
        S3,
        AZURE_BLOB,
        AZURE_ADLS2
    }

    public static class S3 {
        private String bucket;

        private String region;

        public String getBucket() {
            return bucket;
        }

        public void setBucket(String bucket) {
            this.bucket = bucket;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }
    }

    public static class Azure {
        private final Blob blob = new Blob();

        private final Adls adls = new Adls();

        public Blob getBlob() {
            return blob;
        }

        public Adls getAdls() {
            return adls;
        }
    }

    public static class Blob {
        private String accountName;

        private String containerName;

        public String getAccountName() {
            return accountName;
        }

        public void setAccountName(String accountName) {
            this.accountName = accountName;
        }

        public String getContainerName() {
            return containerName;
        }

        public void setContainerName(String containerName) {
            this.containerName = containerName;
        }
    }

    public static class Adls {
        private String accountName;

        private String fileSystemName;

        public String getAccountName() {
            return accountName;
        }

        public void setAccountName(String accountName) {
            this.accountName = accountName;
        }

        public String getFileSystemName() {
            return fileSystemName;
        }

        public void setFileSystemName(String fileSystemName) {
            this.fileSystemName = fileSystemName;
        }
    }
}
