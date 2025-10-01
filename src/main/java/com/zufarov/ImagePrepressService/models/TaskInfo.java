package com.zufarov.ImagePrepressService.models;

import com.zufarov.ImagePrepressService.util.TaskStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.file.Path;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class TaskInfo {
    @Id
    private String taskId;
    private TaskStatus taskStatus;
    private int totalFiles;
    private int processedFiles;
    private String message;
    private String archiveConvertedPath;
    private String archiveOriginalPath;
    private String reportPath;
}