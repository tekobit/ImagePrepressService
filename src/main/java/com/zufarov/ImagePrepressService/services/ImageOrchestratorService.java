package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.models.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.io.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.io.OriginalFileStorageWriter;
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

    public String convertImages(List<MultipartFile> images, ProcessingSettingsDto settings) {
        TaskInfo taskInfo = new TaskInfo();

        String taskId = taskIdGeneratorService.generateTaskId();
        taskInfo.setTaskId(taskId);
        taskInfo.setTaskStatus(TaskStatus.QUEUED);

        try (OriginalFileStorageWriter originalFileStorageWriter = fileStorageWriterFactory.createOriginal(taskInfo)){
            taskInfo.setTaskStatus(TaskStatus.PROCESSING);

            List<String> fileNames = originalFileStorageWriter.saveOriginalFiles(images);
            originalFileStorageWriter.close();
            //// async
            asyncImageOrchestratorService.processSavedImages(fileNames,fileStorageWriterFactory,taskInfo,settings);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }


        return taskId;
    }

}
