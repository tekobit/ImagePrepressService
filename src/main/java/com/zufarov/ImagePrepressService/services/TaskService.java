package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.dtos.ProcessedFileDto;
import com.zufarov.ImagePrepressService.dtos.RejectedFileDto;
import com.zufarov.ImagePrepressService.dtos.TaskResultDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.util.TaskResultMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskResultMapper taskResultMapper;

    public TaskResultDto getTaskResultDto(String taskId) {
        TaskInfo taskInfo = taskRepository.findById(taskId)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, taskId + " not found"
                ));
        return taskResultMapper.toTaskResultDto(taskInfo);
    }

    public String getTaskReportAsText(String taskId) {
        TaskResultDto dto = getTaskResultDto(taskId);

        StringBuilder reportBuilder = new StringBuilder();
        String lineSeparator = System.lineSeparator();

        reportBuilder.append("======================================").append(lineSeparator);
        reportBuilder.append("ОТЧЕТ О ВЫПОЛНЕНИИ ЗАДАЧИ").append(lineSeparator);
        reportBuilder.append("======================================").append(lineSeparator).append(lineSeparator);

        reportBuilder.append("ID Задачи: ").append(dto.taskId()).append(lineSeparator);
        reportBuilder.append("Статус:     ").append(mapStatusToRussian(dto.taskStatus().name())).append(lineSeparator).append(lineSeparator);

        reportBuilder.append("---").append(lineSeparator);
        reportBuilder.append("Статистика").append(lineSeparator);
        reportBuilder.append("---").append(lineSeparator);
        reportBuilder.append("Всего файлов в задаче: ").append(dto.totalFiles()).append(lineSeparator);
        reportBuilder.append("Успешно обработано:     ").append(dto.processedFilesCount()).append(lineSeparator);
        reportBuilder.append("Отклонено:              ").append(dto.rejectedFilesCount()).append(lineSeparator).append(lineSeparator);

        reportBuilder.append("--------------------------------------").append(lineSeparator);
        reportBuilder.append("УСПЕШНО ОБРАБОТАННЫЕ ФАЙЛЫ (").append(dto.processedFilesCount()).append(")").append(lineSeparator);
        reportBuilder.append("--------------------------------------").append(lineSeparator);

        if (dto.processedFileDtoList().isEmpty()) {
            reportBuilder.append("Нет обработанных файлов.").append(lineSeparator);
        } else {
            int processedCounter = 1;
            for (ProcessedFileDto file : dto.processedFileDtoList()) {
                reportBuilder.append(processedCounter++).append(". ")
                        .append(file.originalFilename()).append(" -> ")
                        .append(file.processedFilename()).append(lineSeparator);
            }
        }
        reportBuilder.append(lineSeparator);

        reportBuilder.append("--------------------------------------").append(lineSeparator);
        reportBuilder.append("ОТКЛОНЕННЫЕ ФАЙЛЫ (").append(dto.rejectedFilesCount()).append(")").append(lineSeparator);
        reportBuilder.append("--------------------------------------").append(lineSeparator);

        if (dto.rejectedFileDtoList().isEmpty()) {
            reportBuilder.append("Нет отклоненных файлов.").append(lineSeparator);
        } else {
            int rejectedCounter = 1;
            for (RejectedFileDto file : dto.rejectedFileDtoList()) {
                reportBuilder.append(rejectedCounter++).append(". ")
                        .append(file.originalFilename()).append(lineSeparator);
                reportBuilder.append("   Причина: ").append(file.rejectReason()).append(lineSeparator).append(lineSeparator);
            }
        }

        reportBuilder.append("======================================").append(lineSeparator);
        reportBuilder.append("Отчет сформирован: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append(lineSeparator);
        reportBuilder.append("======================================").append(lineSeparator);

        return reportBuilder.toString();
    }

    private String mapStatusToRussian(String status) {
        if (status == null) {
            return "Неизвестно";
        }
        switch (status.toUpperCase()) {
            case "COMPLETED":
                return "Завершено";
            case "PROCESSING":
                return "В обработке";
            case "FAILED":
                return "Ошибка";
            case "PENDING":
                return "В очереди";
            default:
                return status;
        }
    }

}
