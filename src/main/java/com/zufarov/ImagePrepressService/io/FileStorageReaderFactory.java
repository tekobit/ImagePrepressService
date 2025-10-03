package com.zufarov.ImagePrepressService.io;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class FileStorageReaderFactory {
    private final Path storagePath;
    public FileStorageReaderFactory(@Value("${app.storage.path}") String path) {
        this.storagePath = Paths.get(path).toAbsolutePath().normalize();
    }

    public FileStorageReader createReader(String taskId,boolean convertedFilesNeeded) throws IOException {
        Path targetPath = storagePath.resolve(taskId);
        if (!Files.exists(targetPath) ||  !Files.isDirectory(targetPath)) {
            throw new FileNotFoundException("archive" + taskId + " not found");
        }

        String zipName = convertedFilesNeeded? taskId+"_converted.zip" : taskId + "_original.zip";

        return new FileStorageReader(zipName,targetPath);
    }

}
