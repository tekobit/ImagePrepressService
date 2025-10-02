package com.zufarov.ImagePrepressService.models;

import com.zufarov.ImagePrepressService.util.TaskStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class TaskInfo {
    @Id
    private String taskId;

    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus;

    private int totalFiles;
    private int processedFiles;
    private String message;
    private String archiveConvertedPath;
    private String archiveOriginalPath;
    private String reportPath;

    @OneToMany(mappedBy = "taskInfo",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private List<FileInfo> fileInfos;
}