package com.demo.awss3.controller;

import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.demo.awss3.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;



@RestController
@RequestMapping("/v1")
public class StorageController {

    @Autowired
    private StorageService service;

    @PostMapping(value = "/upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public String uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        service.uploadFile(file.getOriginalFilename(), file);
        return "File uploaded successfully";
    }

    @GetMapping("/view/{fileName}")
    public ResponseEntity<InputStreamResource> viewFile(@PathVariable String fileName) {
       S3Object s3Object =  service.getFile(fileName);
        S3ObjectInputStream s3ObjectInputStream = s3Object.getObjectContent();

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(new InputStreamResource(s3ObjectInputStream));


    }

    @GetMapping("/download/{bucketName}/{key}")
    public String downloadFile(
            @PathVariable String bucketName,
            @PathVariable String key
    ) {

        try {
            String filePath = System.getProperty("user.home") + "/Downloads/" + key;

            service.downloadFile(bucketName, key, filePath);

            return "File downloaded successfully to: " + filePath;

        } catch (IOException e) {
            return "Error downloading file: " + e.getMessage();
        }
    }
}

