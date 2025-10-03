package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.dtos.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.io.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.io.OriginalFileStorageWriter;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageOrchestratorService {
    private final FileStorageWriterFactory fileStorageWriterFactory;
    private final TaskIdGeneratorService taskIdGeneratorService;
    private final AsyncImageOrchestratorService asyncImageOrchestratorService;
    private final TaskRepository taskRepository;

    public String convertImages(List<MultipartFile> images, ProcessingSettingsDto settings) {

        String taskId = taskIdGeneratorService.generateTaskId();

        TaskInfo taskInfo = new TaskInfo();
        taskInfo.setTaskId(taskId);
        taskInfo.setTaskStatus(TaskStatus.QUEUED);
        taskInfo.setTotalFiles(images.size());
        taskInfo.setPrintProfileType(settings.getCmykProfilePath());

        taskRepository.save(taskInfo);

        try (OriginalFileStorageWriter originalFileStorageWriter = fileStorageWriterFactory.createOriginal(taskInfo)){
            List<String> fileNames = originalFileStorageWriter.saveOriginalFiles(images);
            originalFileStorageWriter.close();

            //// async
            asyncImageOrchestratorService.processSavedImages(fileNames,fileStorageWriterFactory,taskInfo.getTaskId(),settings);
        }
        catch (Exception e) {
            taskInfo.setTaskStatus(TaskStatus.ERROR);
            System.out.println(e.getMessage());
        }


        return taskId;
    }

}
