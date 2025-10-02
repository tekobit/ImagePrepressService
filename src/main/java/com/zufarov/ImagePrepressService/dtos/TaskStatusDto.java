package com.zufarov.ImagePrepressService.dtos;

import com.zufarov.ImagePrepressService.util.TaskStatus;

public record TaskStatusDto (TaskStatus status, String message, int totalFiles, int processedFiles) {
}