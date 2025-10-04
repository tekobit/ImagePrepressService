package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.dtos.TaskResultDto;
import com.zufarov.ImagePrepressService.services.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/tasks")
@RequiredArgsConstructor
@Controller
public class TaskController {
    private final TaskService taskService;

    @GetMapping("{taskId}/result")
    public String getTaskResultPage(@PathVariable String taskId, Model model) {
        TaskResultDto taskResultDto = taskService.getTaskResultDto(taskId);
        model.addAttribute("taskResult", taskResultDto);
        return "task_result";
    }

}
