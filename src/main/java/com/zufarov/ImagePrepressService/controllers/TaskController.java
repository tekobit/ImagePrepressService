package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.dtos.TaskResultDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;
import com.zufarov.ImagePrepressService.repositories.TaskRepository;
import com.zufarov.ImagePrepressService.util.TaskResultMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskResultMapper taskResultMapper;
    private final TaskRepository taskRepository;


    @GetMapping("{taskId}/result")
    public ResponseEntity<TaskResultDto> getTaskResult(@PathVariable String taskId){
        TaskInfo taskInfo = taskRepository.findById(taskId)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, taskId + " not found"
                ));
        return ResponseEntity.ok(taskResultMapper.toTaskResultDto(taskInfo));
    }


}
