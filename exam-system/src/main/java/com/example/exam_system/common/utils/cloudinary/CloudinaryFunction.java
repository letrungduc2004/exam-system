package com.example.exam_system.common.utils.cloudinary;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface CloudinaryFunction {
   String uploadImage(MultipartFile multipartFile);
   boolean deleteImage(String publicId);
}
