package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")

public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            System.out.println("接收到文件上传请求");
            System.out.println("文件名: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize());
            System.out.println("文件类型: " + file.getContentType());
            
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of(
                        "success", false,
                        "message", "文件不能为空"
                    ));
            }
            
            String imageUrl = fileUploadService.uploadToOss(file);
            System.out.println("上传成功，URL: " + imageUrl);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "url", imageUrl,
                "message", "上传成功"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "success", false,
                    "message", "上传失败: " + e.getMessage()
                ));
        }
    }

    @PostMapping("/images")
    public ResponseEntity<?> uploadImages(@RequestParam("files") MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                String imageUrl = fileUploadService.uploadToOss(file);
                urls.add(imageUrl);
            }
            return ResponseEntity.ok(Map.of(
                "success", true,
                "urls", urls,
                "message", "批量上传成功"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "success", false,
                    "message", "批量上传失败: " + e.getMessage()
                ));
        }
    }

    @PostMapping("/video")
    public ResponseEntity<?> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            System.out.println("接收到视频上传请求");
            System.out.println("文件名: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize());

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of(
                        "success", false,
                        "message", "文件不能为空"
                    ));
            }

            String videoUrl = fileUploadService.uploadToOss(file);
            System.out.println("视频上传成功，URL: " + videoUrl);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "url", videoUrl,
                "message", "上传成功"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "success", false,
                    "message", "上传失败: " + e.getMessage()
                ));
        }
    }
}
