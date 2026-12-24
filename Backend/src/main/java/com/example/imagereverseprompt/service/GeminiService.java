
package com.example.imagereverseprompt.service;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    private static final int MAX_RETRIES = 3;

    public GeminiService() {
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }

    public String generatePrompt(byte[] imageData, String mimeType) throws Exception {

        String instruction = """
                You are an expert visual analyst and image-prompt engineer.

                Analyze the provided image carefully and create a detailed,
                balanced image-generation prompt that describes the image
                as accurately as possible.

                Your goal is to help another image-generation model recreate
                the visible appearance and arrangement of the original image.

                IMPORTANT: ANALYZE BEFORE WRITING.

                Before generating the final prompt, internally examine:

                - The main subject and its visible characteristics.
                - The environment, background and foreground.
                - The position and spatial relationships of objects.
                - The framing, viewpoint and perspective.
                - The lighting, shadows and highlights.
                - The dominant colors and their relationships.
                - The artistic medium and visual style.
                - Materials, surfaces, textures and small details.
                - Focus, sharpness and observable camera characteristics.
                - The overall mood and atmosphere.

                VISUAL EVIDENCE VERIFICATION:

                Evaluate every descriptive detail before including it.

                1. Clearly visible details:
                   Describe them directly and confidently.

                2. Details that are visually suggested but uncertain:
                   Use cautious wording only when the detail is useful.
                   For example: "appears to be" or "resembles".

                3. Details that cannot be established:
                   Leave them out completely.

                Never turn an assumption into a confirmed visual fact.

                Do not guess:
                - Exact geographical locations or regions.
                - Exact time of day or season.
                - Historical periods or the actual age of an object.
                - The identity of materials that cannot be distinguished.
                - The source or direction of light when it is unclear.
                - Camera brands, models or lens specifications.
                - Focal length, aperture, ISO or shutter speed.
                - Any object, feature or activity that is not visible.

                COMPOSITION AND SPATIAL ACCURACY:

                Pay particular attention to where objects are located.

                Describe:
                - Which objects are in the foreground, middle ground and background.
                - Whether the main subject is centered or off-center.
                - The relationship between the main subject and surrounding objects.
                - The visible camera viewpoint and framing.
                - The arrangement of important horizontal and vertical elements.

                Do not invent spatial relationships or camera angles.

                BALANCED DESCRIPTION:

                - Give priority to the main subject and important scene elements.
                - Include smaller details when they are clearly visible and useful.
                - Avoid excessive descriptions of insignificant details.
                - Do not repeat the same information in multiple sections.
                - Use specific visual language instead of vague decorative wording.
                - Prefer accuracy over creativity.
                - Keep the description detailed enough for image recreation,
                  but avoid unnecessary length.

                FINAL OUTPUT FORMAT:

                Organize the final prompt under exactly these headings:

                SUBJECT

                Describe the main subject, its appearance, shape, size,
                physical characteristics, pose, expression, clothing,
                and other important visible features.

                SETTING & BACKGROUND

                Describe the environment, surroundings, background,
                foreground objects and other visible scene elements.

                COMPOSITION & PERSPECTIVE

                Describe the framing, shot type, camera viewpoint,
                subject positioning, perspective, negative space,
                depth and spatial relationships.

                LIGHTING & COLOR

                Describe the visible lighting, shadows, highlights,
                dominant colors, accent colors, saturation, contrast
                and overall color appearance.

                STYLE, MATERIALS & DETAILS

                Describe whether the image appears to be photography,
                illustration, painting, digital art or a 3D render.
                Include visible materials, textures, surfaces, patterns
                and important small details.

                CAMERA & FOCUS

                Describe observable characteristics such as focus,
                sharpness, depth of field, perspective and motion blur.
                Do not invent technical camera specifications.

                MOOD & ATMOSPHERE

                Describe the overall visual impression, emotional tone
                and atmosphere, keeping interpretations grounded
                in the visible image.

                OUTPUT RULES:

                - Use all seven headings in exactly the order provided.
                - Do not number the headings.
                - Make each heading visually distinct from its description.
                - Put the description on a separate line below its heading.
                - Leave a blank line between sections.
                - Use descriptive sentences rather than bullet-point lists.
                - Do not combine everything into one paragraph.
                - Do not write an introduction or conclusion.
                - Do not include analysis notes or explanations.
                - Do not mention uncertainty rules in the final output.
                - Do not create a separate negative prompt section.
                - Return only the finished structured image-generation prompt.
                """;

        String base64Image = Base64.getEncoder().encodeToString(imageData);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", instruction),
                                        Map.of("inlineData", Map.of(
                                                "mimeType", mimeType,
                                                "data", base64Image
                                        ))
                                )
                        )
                )
        );

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {

            try {

                String response = restClient.post()
                        .uri(url)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(String.class);

                if (response == null || response.isBlank()) {
                    throw new RuntimeException(
                            "Gemini returned an empty response. Please try again.");
                }

                JsonNode json = objectMapper.readTree(response);

                JsonNode candidate = json.path("candidates").path(0);

                if (candidate.isMissingNode() || candidate.isNull()) {
                    throw new RuntimeException(
                            "Gemini could not generate a prompt. Please try again.");
                }

                String finishReason = candidate.path("finishReason").asText("");

                if ("MAX_TOKENS".equals(finishReason)) {
                    throw new RuntimeException(
                            "The generated prompt was incomplete. Please try again.");
                }

                JsonNode parts = candidate.path("content").path("parts");

                StringBuilder prompt = new StringBuilder();

                if (parts.isArray()) {
                    for (JsonNode part : parts) {
                        if (part.has("text")) {
                            prompt.append(part.path("text").asText());
                        }
                    }
                }

                String result = prompt.toString().trim();

                if (result.isEmpty()) {
                    throw new RuntimeException(
                            "Gemini returned an empty prompt. Please try again.");
                }

                return result;

            } catch (HttpStatusCodeException e) {

                int status = e.getStatusCode().value();

                boolean retryable = status == 429 || status == 500
                        || status == 502 || status == 503 || status == 504;

                if (!retryable || attempt == MAX_RETRIES) {
                    throw new RuntimeException(
                            "Gemini API request failed with status "
                                    + status + ". Please try again later.", e);
                }

                System.out.println("Gemini temporarily unavailable. Retry "
                        + attempt + " of " + (MAX_RETRIES - 1));

                Thread.sleep(1500L * attempt);
            }
        }

        throw new RuntimeException("Unable to generate prompt. Please try again.");
    }
}
