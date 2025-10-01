package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.models.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.io.ConvertedFileStorageWriter;
import com.zufarov.ImagePrepressService.io.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.util.ImageRejectedException;
import com.zufarov.ImagePrepressService.util.NotFoundException;
import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import static com.zufarov.ImagePrepressService.io.ZipUtils.getImageStreamFromZip;

@RequiredArgsConstructor
@Service
public class AsyncImageOrchestratorService {
    private final ImageConversionService imageConversionService;
    private final TaskRepository taskRepository;

    @Async
    public void processSavedImages(List<String> fileNames, FileStorageWriterFactory fileStorageWriterFactory, String taskId, ProcessingSettingsDto settings) throws IOException, ImageRejectedException {
        boolean criticalErrorOccurred = false;
        int processedFilesNumber = 0;

        TaskInfo taskInfo = taskRepository.findById(taskId).orElseThrow(() -> new IllegalStateException("Task with id " + taskId + " not found"));

        try (ConvertedFileStorageWriter convertedFileStorageWriter = fileStorageWriterFactory.createConverted(taskInfo)){
            taskInfo.setTaskStatus(TaskStatus.PROCESSING);

            for (String fileName : fileNames) {
                processedFilesNumber++;

                try {
                    BufferedImage sourceImage = getImageStreamFromZip(Paths.get(taskInfo.getArchiveOriginalPath()), fileName);
                    BufferedImage bufferedImage;

                    try {
                        bufferedImage = imageConversionService.processImage(sourceImage, settings);
                    } catch (ImageRejectedException | IOException e) {
                        System.out.println(e.getMessage() +" "+ fileName);
                        continue;
                    }

                    convertedFileStorageWriter.saveConvertedImage(fileName,bufferedImage,settings);
                }catch (Exception e) {
                    criticalErrorOccurred = true;
                    e.printStackTrace();
                    break;
                } finally {
                    controlProgress(fileNames.size(), taskInfo, processedFilesNumber);

                }

            }

            if (!criticalErrorOccurred) {
                taskInfo.setTaskStatus(TaskStatus.COMPLETED);
            } else {
                taskInfo.setTaskStatus(TaskStatus.ERROR);
            }

        } catch (Exception e) {
            taskInfo.setTaskStatus(TaskStatus.ERROR);
            e.printStackTrace();
        }
        taskRepository.save(taskInfo);

    }

    private void controlProgress(int totalFilesNumber, TaskInfo taskInfo, int processedFilesNumber) {
        taskInfo.setProgress((int) (processedFilesNumber / (double) totalFilesNumber*100));
        System.out.println(taskInfo.getProgress());
        taskRepository.save(taskInfo);
    }
}
