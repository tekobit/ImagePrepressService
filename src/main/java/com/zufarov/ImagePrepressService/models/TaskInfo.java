package com.zufarov.ImagePrepressService.models;

import com.zufarov.ImagePrepressService.util.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.file.Path;

@Getter
@Setter
@NoArgsConstructor
public class TaskInfo {
    private String taskId;
    private TaskStatus taskStatus;
    private int progress;
    private String message;
    private Path archiveConvertedPath;
    private Path archiveOriginalPath;
    private Path reportPath;
}