package com.zufarov.ImagePrepressService.dtos;

public record ProcessedFileDto(String originalFilename, String originalPreviewUrl, String processedFilename, String processedPreviewUrl) {
}
