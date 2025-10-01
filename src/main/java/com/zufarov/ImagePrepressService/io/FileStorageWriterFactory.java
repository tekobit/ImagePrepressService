package com.zufarov.ImagePrepressService.io;

import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Component
public class FileStorageWriterFactory {

    private final Path storageLocation;
    private final TaskRepository taskRepository;

    public FileStorageWriterFactory(@Value("${app.storage.path}") String path, TaskRepository taskRepository) throws IOException {
        this.storageLocation = Paths.get(path).toAbsolutePath().normalize();
        this.taskRepository = taskRepository;
        Files.createDirectories(storageLocation);
    }
    public ConvertedFileStorageWriter createConverted(TaskInfo taskInfo) throws IOException {
        String zipFileNameConverted = taskInfo.getTaskId()+"_converted"+".zip";

        Path targetPath = storageLocation.resolve(taskInfo.getTaskId());
        Files.createDirectories(targetPath);

        ConvertedFileStorageWriter convertedFileStorageWriter = new ConvertedFileStorageWriter(zipFileNameConverted, targetPath,taskInfo);
        taskRepository.save(taskInfo);
        return convertedFileStorageWriter;
    }

    public OriginalFileStorageWriter createOriginal(TaskInfo taskInfo) throws IOException {
        String zipFileNameOriginal = taskInfo.getTaskId()+"_original"+".zip";

        Path targetPath = storageLocation.resolve(taskInfo.getTaskId());
        Files.createDirectories(targetPath);
        OriginalFileStorageWriter originalFileStorageWriter = new OriginalFileStorageWriter(zipFileNameOriginal, targetPath,taskInfo);
        taskRepository.save(taskInfo);
        return originalFileStorageWriter;
    }

}
