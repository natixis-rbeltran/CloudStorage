# Cloud Storage Ports and Adapters

This project shows a Spring Boot cloud-storage abstraction that lets application code use one port while configuration selects the backing provider.

## Design

- `CloudStoragePort` is the domain-facing port.
- `DocumentStorageService` is application code and depends only on `CloudStoragePort`.
- `S3CloudStorageAdapter`, `AzureBlobStorageAdapter`, and `AzureDataLakeStorageAdapter` are infrastructure adapters.
- `CloudStorageAdapterConfiguration` selects exactly one adapter from `cloud.storage.provider`.
- `application.xml` provides the application configuration.

## Configuration

Spring Boot does not load `application.xml` by default, so `XmlPropertySourceFactory` loads the XML properties file explicitly.

Set one of these values:

```xml
<entry key="cloud.storage.provider">S3</entry>
<entry key="cloud.storage.provider">AZURE_BLOB</entry>
<entry key="cloud.storage.provider">AZURE_ADLS2</entry>
```

S3 uses the default AWS SDK credential chain. Azure Blob and ADLS2 use `DefaultAzureCredential`, so the same code works with managed identity, workload identity, Azure CLI login, or environment credentials.

## Usage

Inject `DocumentStorageService` or `CloudStoragePort` into your Spring components:

```java
@Service
class InvoiceService {
    private final CloudStoragePort storage;

    InvoiceService(CloudStoragePort storage) {
        this.storage = storage;
    }
}
```

Run tests with:

```bash
mvn test
```
