
package com.example.imagereverseprompt;

import java.io.IOException;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.imagereverseprompt.service.ImageService;
import com.example.imagereverseprompt.service.GeminiService;

@CrossOrigin(origins = "http://127.0.0.1:5500")
@RestController
public class ImageController {

    private final ImageService imageService;
    private final GeminiService geminiService;

    public ImageController(
            ImageService imageService,
            GeminiService geminiService) {

        this.imageService = imageService;
        this.geminiService = geminiService;
    }

    @PostMapping("/upload")
    public String uploadImage(@RequestParam("image") MultipartFile image)
            throws Exception {

        if (image.isEmpty()) {
            return "Error: Uploaded file is empty!";
        }

        if (image.getSize() > 10 * 1024 * 1024) {
            return "Error: Image size must not exceed 10 MB!";
        }

        String contentType = image.getContentType();

        if (contentType == null ||
                (!contentType.equals("image/jpeg") &&
                 !contentType.equals("image/png") &&
                 !contentType.equals("image/webp"))) {

            return "Error: Only JPEG, PNG, and WebP images are allowed!";
        }

        byte[] imageData = imageService.getImageData(image);

        if (!imageService.isValidImage(imageData)) {
            return "Error: Invalid image file!";
        }

        return geminiService.generatePrompt(imageData, contentType);
    }
}
