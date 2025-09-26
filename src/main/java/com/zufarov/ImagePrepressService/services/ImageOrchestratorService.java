package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.util.FileStorageWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class ImageOrchestratorService {
    private final FileStorageWriterFactory fileStorageWriterFactory;
    private final TaskIdGeneratorService taskIdGeneratorService;


    //TODO add logic here
    public String convertImages(List<MultipartFile> images) {
        String taskId = taskIdGeneratorService.generateTaskId();

        //TODO add dynamic type of file, it should be returned after converting image
        try (FileStorageWriter fileStorageWriter = fileStorageWriterFactory.create(taskId)){
            for (MultipartFile image : images) {
                fileStorageWriter.saveImage(image.getOriginalFilename(),image,"jpg");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        return taskId;
    }

}
