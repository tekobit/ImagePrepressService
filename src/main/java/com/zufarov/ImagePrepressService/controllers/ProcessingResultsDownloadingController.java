package com.zufarov.ImagePrepressService.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProcessingResultsDownloadingController {
    @GetMapping("/download/report/{taskId}")
    public void downloadReport(@PathVariable String taskId) {

    }
    @GetMapping("/download/archive/{taskId}")
    public void downloadArchive(@PathVariable String taskId) {

    }
}
