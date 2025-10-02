package com.zufarov.ImagePrepressService.dtos;

public record RejectedFileDto(String originalFilename, String previewUrl, String rejectReason) {
}
