package com.guangxi.guangxitravel.service;

import com.aliyun.oss.OSS;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileUploadService {

    private final OSS ossClient;

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    @Value("${aliyun.oss.domain}")
    private String domain;

    public FileUploadService(ObjectProvider<OSS> ossClientProvider) {
        this.ossClient = ossClientProvider.getIfAvailable();
    }

    public String uploadToOss(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("File must not be empty");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;
        String objectName = "spots/" + fileName;

        try {
            requireOssClient().putObject(bucketName, objectName, file.getInputStream());
            return domain + "/" + objectName;
        } catch (Exception e) {
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }
    }

    public String uploadBytesToOss(byte[] bytes, String fileName) throws IOException {
        if (bytes == null || bytes.length == 0) {
            throw new RuntimeException("Bytes must not be empty");
        }
        String extension = fileName.substring(fileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + extension;
        String objectName = "images/" + newFileName;
        try {
            requireOssClient().putObject(bucketName, objectName, new ByteArrayInputStream(bytes));
            return domain + "/" + objectName;
        } catch (Exception e) {
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }
    }

    public void deleteFromOss(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }
        try {
            String objectName = fileUrl.replace(domain + "/", "");
            requireOssClient().deleteObject(bucketName, objectName);
        } catch (Exception e) {
            System.err.println("Delete OSS file failed: " + e.getMessage());
        }
    }

    private OSS requireOssClient() {
        if (ossClient == null) {
            throw new IllegalStateException("Aliyun OSS is not configured");
        }
        return ossClient;
    }
}
