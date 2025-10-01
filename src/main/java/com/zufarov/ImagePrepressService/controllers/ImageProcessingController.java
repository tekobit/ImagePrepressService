package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.models.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.services.ImageOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ImageProcessingController {
    private final ImageOrchestratorService imageOrchestratorService;

    @GetMapping("/")
    public String getUploadForm(Model model) {
        model.addAttribute("settings", new ProcessingSettingsDto());
        return "prepress";
    }

    @PostMapping("/process")
    public String handleFileUpload(@RequestParam("images") List<MultipartFile> files,
                                   @ModelAttribute("settings") ProcessingSettingsDto settings) {
        String taskId = imageOrchestratorService.convertImages(files, settings);
        return "redirect:/status/" + taskId;
    }
}