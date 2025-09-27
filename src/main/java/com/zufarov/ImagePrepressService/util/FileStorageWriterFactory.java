package com.zufarov.ImagePrepressService.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class FileStorageWriterFactory {

    private final Path storageLocation;

    public FileStorageWriterFactory(@Value("${app.storage.path}") String path) throws IOException {
        this.storageLocation = Paths.get(path).toAbsolutePath().normalize();
        Files.createDirectories(storageLocation);
    }
    public FileStorageWriter create(String taskId) throws IOException {
        String zipFileName = taskId+".zip";
        Path targetPath = storageLocation.resolve(taskId);
        Files.createDirectories(targetPath);

        return new FileStorageWriter(targetPath.resolve(zipFileName));
    }
}
