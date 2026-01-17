package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.service.ImageService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@RestController
public class ImageUploadController {
    private  ImageService imageService;

    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file) {
        String imageUrl = imageService.uploadImage(file);

        Map<String, String> response = new HashMap<>();
        response.put("location", imageUrl);

        return ResponseEntity.ok(response);
    }
}