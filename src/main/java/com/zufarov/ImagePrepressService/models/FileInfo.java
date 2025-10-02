package com.zufarov.ImagePrepressService.models;

import com.zufarov.ImagePrepressService.util.FileStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@Entity
public class FileInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalFileName;

    private String convertedFileName;

    @Enumerated(EnumType.STRING)
    private FileStatus status;

    private String rejectReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private TaskInfo taskInfo;

    public FileInfo(String originalFileName, FileStatus status, TaskInfo taskInfo) {
        this.originalFileName = originalFileName;
        this.status = status;
        this.taskInfo = taskInfo;
    }
}
