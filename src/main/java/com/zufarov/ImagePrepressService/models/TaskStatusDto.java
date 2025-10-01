package com.zufarov.ImagePrepressService.models;

import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TaskStatusDto {
    private TaskStatus status;
    private String message;
    private int totalFiles;
    private int processedFiles;
}