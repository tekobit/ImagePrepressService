package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.models.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.util.FileStorageWriter;
import com.zufarov.ImagePrepressService.util.FileStorageWriterFactory;
import com.zufarov.ImagePrepressService.util.ImageRejectedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageOrchestratorService {
    private final FileStorageWriterFactory fileStorageWriterFactory;
    private final TaskIdGeneratorService taskIdGeneratorService;
    private final ImageConversionService imageConversionService;

    public String convertImages(List<MultipartFile> images, ProcessingSettingsDto settings) {
        String taskId = taskIdGeneratorService.generateTaskId();

        try (FileStorageWriter fileStorageWriter = fileStorageWriterFactory.create(taskId)){
            for (MultipartFile image : images) {

                try {
//                    settings.setOutputFormat(ProcessingSettingsDto.OutputFormat.TIFF);
                    BufferedImage bufferedImage = imageConversionService.processImage(image,settings);
                    fileStorageWriter.saveImage(image.getOriginalFilename(),bufferedImage,settings);
                }catch (ImageRejectedException e) {
                    System.out.println("troubles converting image " + image.getOriginalFilename());
                }
            }
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }


        return taskId;
    }

}
