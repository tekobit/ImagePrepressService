package com.zufarov.ImagePrepressService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ImagePrepressServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ImagePrepressServiceApplication.class, args);
	}

}
