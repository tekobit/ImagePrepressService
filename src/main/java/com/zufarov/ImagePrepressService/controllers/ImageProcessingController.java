package com.zufarov.ImagePrepressService.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ImageProcessingController {
    @GetMapping("/")
    public String getUploadForm() {
        return "index";
    }

    @PostMapping("/process")
    public String handleFileUpload(@RequestParam("file") MultipartFile file) {

        return "redirect:/status/";
    }
}
