package com.zufarov.ImagePrepressService.dtos;

import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record TaskResultDto(
        String taskId,
        TaskStatus taskStatus,
        int totalFiles,
        int processedFilesCount,
        int rejectedFilesCount,
        List<ProcessedFileDto> processedFileDtoList,
        List<RejectedFileDto> rejectedFileDtoList,
        String archiveUrl,
        String reportUrl
) {
}
