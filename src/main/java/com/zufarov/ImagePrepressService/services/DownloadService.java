package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.io.FileStorageReader;
import com.zufarov.ImagePrepressService.io.FileStorageReaderFactory;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@RequiredArgsConstructor
@Service
public class DownloadService {
    private final FileStorageReaderFactory fileStorageReaderFactory;
    private final ImageConversionService imageConversionService;
    private final TaskRepository taskRepository;

    public byte[] getFileFromStorage(String taskId, String fileName, boolean convertedFilesNeeded) {
        TaskInfo taskInfo = taskRepository.findById(taskId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try (FileStorageReader fileStorageReader = fileStorageReaderFactory.createReader(taskId,convertedFilesNeeded)) {

            try (InputStream in = fileStorageReader.getEntryAsStream(fileName) ) {
                BufferedImage image = ImageIO.read(in);
                if (image.getType() == BufferedImage.TYPE_INT_ARGB ||
                        image.getType() == BufferedImage.TYPE_4BYTE_ABGR) {
                    image = imageConversionService.fixTransparency(image);
                }
                if (convertedFilesNeeded) {
                    image = imageConversionService.convertToRgb(image,taskInfo.getPrintProfileType().getProfilePath());
                }
                try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    ImageIO.write(image, "jpg", out);
                    return out.toByteArray();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading file " + fileName, e);
        }
    }

    public Resource getTaskArchiveAsResource(String taskId) {
        // true, because service realizes downloading only converted images archive
        try (FileStorageReader fileStorageReader = fileStorageReaderFactory.createReader(taskId,true)){
            Path archivePath = fileStorageReader.getArchivePath();
            Resource resource = new UrlResource(archivePath.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else  {
                throw new IOException("Error reading archive " + archivePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading archive " + taskId, e);
        }
    }

}
