package com.zufarov.ImagePrepressService.util;

import com.zufarov.ImagePrepressService.dtos.ProcessedFileDto;
import com.zufarov.ImagePrepressService.dtos.RejectedFileDto;
import com.zufarov.ImagePrepressService.dtos.TaskResultDto;
import com.zufarov.ImagePrepressService.models.FileInfo;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TaskResultMapper {
    public TaskResultDto toTaskResultDto(TaskInfo taskInfo) {
        List<ProcessedFileDto> processedFiles = new ArrayList<>();
        List<RejectedFileDto> rejectedFiles = new ArrayList<>();

        for (FileInfo fileInfo : taskInfo.getFileInfos()) {
            if (fileInfo.getStatus().equals(FileStatus.PROCESSED)) {
                processedFiles.add(toProcessedFileDto(taskInfo.getTaskId(),fileInfo));
            } else {
                rejectedFiles.add(toRejectedFileDto(taskInfo.getTaskId(),fileInfo));
            }
        }

        return TaskResultDto.builder()
                .taskId(taskInfo.getTaskId())
                .taskStatus(taskInfo.getTaskStatus())
                .totalFiles(taskInfo.getTotalFiles())
                .processedFilesCount(processedFiles.size())
                .rejectedFilesCount(rejectedFiles.size())
                .processedFileDtoList(processedFiles)
                .rejectedFileDtoList(rejectedFiles)
                .archiveUrl(generateArchiveUrl(taskInfo.getTaskId()))
                .reportUrl(generateTaskReportUrl(taskInfo.getTaskId()))
                .build();
    }

    private ProcessedFileDto toProcessedFileDto(String taskId,FileInfo fileInfo) {
        return new ProcessedFileDto(
                fileInfo.getOriginalFileName(),
                generateOriginalImageUrl(taskId, fileInfo.getOriginalFileName()),
                fileInfo.getConvertedFileName(),
                generateConvertedPreviewImageUrl(taskId,fileInfo.getConvertedFileName())
        );
    }
    private RejectedFileDto toRejectedFileDto(String taskId,FileInfo fileInfo) {
        return new RejectedFileDto(
                fileInfo.getOriginalFileName(),
                generateOriginalImageUrl(taskId, fileInfo.getOriginalFileName()),
                fileInfo.getRejectReason()
        );
    }

    private String generateTaskResultUrl(String taskId) {
        return "/api/tasks/" + taskId +"/result";
    }
    private String generateOriginalImageUrl(String taskId,String filename) {
        return "/api/tasks/" + taskId +"/files/original/" + filename;
    }
    private String generateConvertedPreviewImageUrl(String taskId,String filename) {
        return "/api/tasks/" + taskId +"/files/converted_preview/" + filename;
    }
    private String generateArchiveUrl(String taskId) {
        return "/api/tasks/" + taskId +"/download/archive";
    }
    private String generateTaskReportUrl(String taskId) {
        return "/api/tasks/" + taskId +"/download/report";
    }
}
