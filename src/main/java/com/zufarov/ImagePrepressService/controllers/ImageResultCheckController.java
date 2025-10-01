package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.models.TaskStatusDto;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class ImageResultCheckController {
    private final TaskRepository taskRepository;

    @GetMapping("/status/{taskId}")
    public String getTaskStatusForm(@PathVariable String taskId, Model model) {
        model.addAttribute("taskId", taskId);
        return "status";
    }

    @GetMapping("/api/status/{taskId}")
    @ResponseBody
    public ResponseEntity<TaskStatusDto> getTaskStatusJson(@PathVariable String taskId) {
        System.out.println("getTaskStatusJson");
        TaskInfo taskInfo = taskRepository.findById(taskId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        TaskStatusDto taskStatusDto = new TaskStatusDto(
                taskInfo.getTaskStatus(),
                taskInfo.getMessage(),
                taskInfo.getTotalFiles(),
                taskInfo.getProcessedFiles()
        );

        return ResponseEntity.ok(taskStatusDto);
    }
}
