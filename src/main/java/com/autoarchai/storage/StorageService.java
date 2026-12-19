package com.autoarchai.storage;

import org.springframework.core.io.Resource;

import java.io.InputStream;
import java.nio.file.Path;

public interface StorageService {

    String store(InputStream inputStream, String storedFilename, long contentLength);

    Resource loadAsResource(String storagePath);

    Path loadPath(String storagePath);

    void delete(String storagePath);

    boolean exists(String storagePath);

    String getStorageLocation();

}
