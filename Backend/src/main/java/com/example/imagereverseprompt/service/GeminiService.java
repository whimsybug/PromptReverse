
package com.example.imagereverseprompt.service;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    private final String apiKey;
    private final String model;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.model}") String model) {

        this.apiKey = apiKey;
        this.model = model;
        this.objectMapper = new ObjectMapper();
        this.restClient = RestClient.create();
    }

    public String generatePrompt(byte[] imageData, String mimeType) throws Exception {

        String base64Image = Base64.getEncoder()
                .encodeToString(imageData);

        String instruction = """
                Analyze the uploaded image carefully.

                Create a detailed reverse-engineered image generation prompt.

                Include:
                1. Main subject and appearance
                2. Environment and background
                3. Composition and camera angle
                4. Lighting and shadows
                5. Colors and textures
                6. Photography or artistic style
                7. Mood and atmosphere

                Describe only visible details.
                Do not invent information.

                Return a well-structured, detailed image generation prompt.
                """;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", instruction),
                                        Map.of(
                                                "inlineData", Map.of(
                                                        "mimeType", mimeType,
                                                        "data", base64Image
                                                )
                                        )
                                )
                        )
                )
        );

        String response = restClient.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        JsonNode json = objectMapper.readTree(response);

        return json.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asText();
    }
}
