package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.models.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.io.ConvertedFileStorageWriter;
import com.zufarov.ImagePrepressService.io.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.util.ImageRejectedException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import static com.zufarov.ImagePrepressService.io.ZipUtils.getImageStreamFromZip;

@RequiredArgsConstructor
@Service
public class AsyncImageOrchestratorService {
    private final ImageConversionService imageConversionService;

    @Async
    public void processSavedImages(List<String> fileNames, FileStorageWriterFactory fileStorageWriterFactory, TaskInfo taskInfo, ProcessingSettingsDto settings) throws IOException, ImageRejectedException {
        try (ConvertedFileStorageWriter convertedFileStorageWriter = fileStorageWriterFactory.createConverted(taskInfo)){
            for (String fileName : fileNames) {
                try {

//                    settings.setOutputFormat(ProcessingSettingsDto.OutputFormat.TIFF);
                    BufferedImage bufferedImage = imageConversionService.
                            processImage(getImageStreamFromZip(taskInfo.getArchiveOriginalPath(),fileName),settings);
                    convertedFileStorageWriter.saveConvertedImage(fileName,bufferedImage,settings);
                }catch (ImageRejectedException e) {
                    System.out.println("troubles converting image " + fileName);
                }catch (Exception e) {
                    System.out.println("error converting image " + fileName);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
