package com.zufarov.ImagePrepressService.services;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TaskIdGeneratorService {
    public String generateTaskId(){
        return UUID.randomUUID().toString();
    }
}
