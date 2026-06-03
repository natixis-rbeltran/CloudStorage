package com.example.cloudstorage.adapter.azure;

import com.example.cloudstorage.domain.CloudObject;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AzureDataLakeStorageAdapterTest {

    @Test
    void createsHttpHeadersWithContentType() {
        byte[] content = "report".getBytes(StandardCharsets.UTF_8);
        CloudObject object = new CloudObject(
                "documents/report.txt",
                new ByteArrayInputStream(content),
                content.length,
                "text/plain",
                Map.of("source", "test")
        );

        assertThat(AzureDataLakeStorageAdapter.httpHeadersFor(object).getContentType())
                .isEqualTo("text/plain");
    }
}
