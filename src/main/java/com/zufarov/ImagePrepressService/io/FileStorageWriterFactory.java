package com.zufarov.ImagePrepressService.io;

import com.zufarov.ImagePrepressService.models.TaskInfo;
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
    public ConvertedFileStorageWriter createConverted(TaskInfo taskInfo) throws IOException {
        String zipFileNameConverted = taskInfo.getTaskId()+"_converted"+".zip";

        Path targetPath = storageLocation.resolve(taskInfo.getTaskId());
        Files.createDirectories(targetPath);

        return new ConvertedFileStorageWriter(zipFileNameConverted, targetPath,taskInfo);
    }

    public OriginalFileStorageWriter createOriginal(TaskInfo taskInfo) throws IOException {
        String zipFileNameOriginal = taskInfo.getTaskId()+"_original"+".zip";

        Path targetPath = storageLocation.resolve(taskInfo.getTaskId());
        Files.createDirectories(targetPath);

        return new OriginalFileStorageWriter(zipFileNameOriginal, targetPath,taskInfo);
    }

}
