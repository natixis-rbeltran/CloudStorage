package com.example.cloudstorage.domain;

import java.io.InputStream;
import java.util.Optional;

public interface CloudStoragePort {

    void put(CloudObject object);

    Optional<InputStream> get(String key);

    Optional<CloudObjectInfo> describe(String key);

    void delete(String key);
}
