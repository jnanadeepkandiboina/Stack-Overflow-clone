package com.stackoverflow.clone.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.stackoverflow.clone.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class ImageServiceImpl implements ImageService {
    private final Cloudinary cloudinary;

    @Autowired
    public ImageServiceImpl(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String uploadImage(MultipartFile file) {
        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "stackoverflow_posts",
                            "quality", "auto",
                            "fetch_format", "auto",
                            "width", 850,
                            "crop", "limit"
                    ));
            return (String) uploadResult.get("secure_url");
        }
        catch (IOException e) {
            throw new RuntimeException("Image upload failed", e);
        }
    }
}