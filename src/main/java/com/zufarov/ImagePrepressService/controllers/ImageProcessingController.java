package com.zufarov.ImagePrepressService.controllers;

import com.zufarov.ImagePrepressService.services.ImageConversionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ImageProcessingController {
    private final ImageConversionService imageConversionService;

    @GetMapping("/")
    public String getUploadForm() throws IOException {
        return "index";
    }

    @PostMapping("/process")
    public String handleFileUpload(@RequestParam("images") List<MultipartFile> files) {
        imageConversionService.convertImages(files);


        return "redirect:/status/";
    }
}
