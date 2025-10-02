package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.models.FileInfo;
import com.zufarov.ImagePrepressService.dtos.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.io.ConvertedFileStorageWriter;
import com.zufarov.ImagePrepressService.io.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.repositories.FileRepository;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.util.FileStatus;
import com.zufarov.ImagePrepressService.util.ImageRejectedException;
import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.RequiredArgsConstructor;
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
    private final FileRepository fileRepository;

    @Async
    public void processSavedImages(List<String> fileNames, FileStorageWriterFactory fileStorageWriterFactory, String taskId, ProcessingSettingsDto settings) throws IOException, ImageRejectedException {
        boolean criticalErrorOccurred = false;
        int processedFilesNumber = 0;

        TaskInfo taskInfo = taskRepository.findById(taskId).orElseThrow(() -> new IllegalStateException("Task with id " + taskId + " not found"));

        try (ConvertedFileStorageWriter convertedFileStorageWriter = fileStorageWriterFactory.createConverted(taskInfo)){
            taskInfo.setTaskStatus(TaskStatus.PROCESSING);

            for (String fileName : fileNames) {
                FileInfo fileInfo = null;
                processedFilesNumber++;

                try {
                    BufferedImage sourceImage = getImageStreamFromZip(Paths.get(taskInfo.getArchiveOriginalPath()), fileName);
                    BufferedImage bufferedImage;

                    try {
                        bufferedImage = imageConversionService.processImage(sourceImage, settings);
                    } catch (ImageRejectedException | IOException e) {
                        fileInfo = new FileInfo(fileName,FileStatus.REJECTED,taskInfo);
                        fileInfo.setRejectReason(e.getMessage());
                        continue;
                    }

                    String convertedFileName = convertedFileStorageWriter.saveConvertedImage(fileName,bufferedImage,settings);
                    fileInfo = new FileInfo(fileName, FileStatus.PROCESSED,taskInfo);
                    fileInfo.setConvertedFileName(convertedFileName);

                }catch (Exception e) {
                    criticalErrorOccurred = true;
                    e.printStackTrace();
                    break;
                } finally {
                    taskInfo.setProcessedFiles(processedFilesNumber);
                    taskRepository.save(taskInfo);
                    if (fileInfo!= null) {
                        fileRepository.save(fileInfo);
                    }
                }

            }

            if (!criticalErrorOccurred) {
                taskInfo.setTaskStatus(TaskStatus.COMPLETED);
            } else {
                taskInfo.setTaskStatus(TaskStatus.ERROR);
                taskInfo.setMessage("Критическая ошибка во время обработки файлов");
            }

        } catch (Exception e) {
            taskInfo.setTaskStatus(TaskStatus.ERROR);
            taskInfo.setMessage("Критическая ошибка во время обработки файлов");
        }
        taskRepository.save(taskInfo);

    }

}
