
package com.example.imagereverseprompt;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.imagereverseprompt.service.GeminiService;
import com.example.imagereverseprompt.service.ImageService;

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
    public ResponseEntity<String> uploadImage(
            @RequestParam("image") MultipartFile image) {

        try {

            if (image.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Please upload an image.");
            }

            if (image.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                        .body("Image size must not exceed 10 MB.");
            }

            String contentType = image.getContentType();

            if (contentType == null ||
                    (!contentType.equals("image/jpeg") &&
                     !contentType.equals("image/png") &&
                     !contentType.equals("image/webp"))) {

                return ResponseEntity.badRequest()
                        .body("Only JPEG, PNG, and WebP images are allowed.");
            }

            byte[] imageData = imageService.getImageData(image);

            if (!imageService.isValidImage(imageData)) {
                return ResponseEntity.badRequest()
                        .body("The uploaded image is invalid.");
            }

            String prompt = geminiService.generatePrompt(
                    imageData, contentType
            );

            return ResponseEntity.ok(prompt);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Image analysis was interrupted. Please try again.");

        } catch (RuntimeException e) {

            System.err.println("Gemini error: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Unable to analyze the image right now. Please try again later.");

        } catch (Exception e) {

            System.err.println("Image processing error: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong while processing your image.");
        }
    }
}
