package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.dtos.TaskResultDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.services.DownloadService;
import com.zufarov.ImagePrepressService.util.TaskResultMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskResultMapper taskResultMapper;
    private final TaskRepository taskRepository;
    private final DownloadService downloadService;


    @GetMapping("{taskId}/result")
    public ResponseEntity<TaskResultDto> getTaskResult(@PathVariable String taskId){
        TaskInfo taskInfo = taskRepository.findById(taskId)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, taskId + " not found"
                ));
        return ResponseEntity.ok(taskResultMapper.toTaskResultDto(taskInfo));
    }

    @GetMapping("{taskId}/files/original/{filename}")
    public ResponseEntity<byte[]> getImageOriginal(@PathVariable String taskId, @PathVariable String filename){
        try {
            byte[] image = downloadService.getFileFromStorage(taskId,filename,false);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(image);

        } catch (RuntimeException e) {

            throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());
        }
    }

    @GetMapping("{taskId}/files/converted_preview/{filename}")
    public ResponseEntity<byte[]> getImageConvertedPreview(@PathVariable String taskId, @PathVariable String filename){
        try {
            byte[] image = downloadService.getFileFromStorage(taskId,filename,true);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(image);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());
        }
    }

    @GetMapping("{taskId}/download/archive")
    public ResponseEntity<Resource> getConvertedImagesArchive(@PathVariable String taskId){
        try {
            Resource archive = downloadService.getTaskArchiveAsResource(taskId);
            String archiveName = archive.getFilename();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archiveName + "\"")
                    .body(archive);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());
        }
    }

    @GetMapping("{taskId}/download/report")
    public ResponseEntity<byte[]> getTaskReport(@PathVariable String taskId){
        return null;
    }



}
