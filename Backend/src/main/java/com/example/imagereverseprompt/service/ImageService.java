package com.example.imagereverseprompt.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageService {

    public byte[] getImageData(MultipartFile image) throws IOException {
        return image.getBytes();
    }

    public boolean isValidImage(byte[] imageData) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(imageData)) != null;
    }
}