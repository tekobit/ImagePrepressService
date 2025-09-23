package com.zufarov.ImagePrepressService.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ImageResultCheckController {
    @GetMapping("/status/{taskId}")
    public String getTaskStatusForm(@PathVariable String taskId) {
        return "status";
    }

    @GetMapping("/api/status/{taskId}")
    @ResponseBody
    public String getTaskStatusJson(@PathVariable String taskId) {
        return "status";
    }
}
