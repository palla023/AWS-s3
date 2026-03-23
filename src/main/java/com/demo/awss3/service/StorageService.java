package com.demo.awss3.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;


@Service
@Slf4j
public class StorageService {

     private static final String BUCKET_NAME = "pallas3demo";
    @Autowired
    private AmazonS3 amazonS3;

    public void uploadFile(String key, MultipartFile file) throws IOException {
        log.info("Uploading file: {}", key);
        amazonS3.putObject(BUCKET_NAME,key, file.getInputStream(), null );
        log.info("File uploaded successfully {}", file);

    }

    public S3Object getFile(String fileName) {
        log.info("Getting file: {}", fileName);
        return amazonS3.getObject(BUCKET_NAME, fileName);

    }

    public void downloadFile(String bucketName, String key, String filePath) throws IOException {
        S3Object s3Object = amazonS3.getObject(bucketName, key);
        InputStream inputStream = s3Object.getObjectContent();
        FileOutputStream outputStream = new FileOutputStream(new File(filePath));

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.close();
        inputStream.close();
    }
}
