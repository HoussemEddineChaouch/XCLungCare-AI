package com.medscan.radiologie.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GeminiServiceImpl implements IGeminiService {

    private final RestTemplate restTemplate;

    @Value("${app.openrouter.api-key}")
    private String apiKey;

    private static final String URL = "https://openrouter.ai/api/v1/chat/completions";

    public GeminiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String explainResult(String prediction, double confidence) {
        String[] models = {
                "nvidia/nemotron-3-super:free",
                "deepseek/deepseek-v4-flash:free",
                "google/gemma-4-31b:free"
        };

        for (String model : models) {
            for (int attempt = 1; attempt <= 3; attempt++) {
                try {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.set("Authorization", "Bearer " + apiKey);

                    Map<String, Object> system = Map.of(
                            "role", "system",
                            "content", "You are a medical AI assistant. Respond only in clear, plain English. No special characters, no code, no markdown, no other languages. Only clean medical sentences."
                    );
                    Map<String, Object> message = Map.of(
                            "role", "user",
                            "content", buildPrompt(prediction, confidence)
                    );
                    Map<String, Object> body = Map.of(
                            "model", model,
                            "messages", List.of(system, message)
                    );

                    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
                    ResponseEntity<Map> response = restTemplate.postForEntity(URL, request, Map.class);

                    if (response.getStatusCode().is2xxSuccessful()) {
                        String result = extractText(response.getBody());
                        // validate — if result contains garbage characters, skip to next model
                        if (result != null && result.matches("[\\x00-\\x7F\\s]+") && result.length() > 50) {
                            return result;
                        }
                    }

                } catch (org.springframework.web.client.HttpClientErrorException e) {
                    if (e.getStatusCode().value() == 429 && attempt < 3) {
                        try { Thread.sleep(25000); } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    break;
                }
            }
        }

        return "AI explanation temporarily unavailable. Please try again in a moment.";
    }

    private String buildPrompt(String prediction, double confidence) {
        return String.format(
                "Write a short clinical AI radiology report for a chest X-ray result. " +
                        "The result is: %s with %.1f%% confidence. " +
                        "Write exactly 4 sentences. " +
                        "Do not mention any AI model, confidence score, or machine learning. " +
                        "Write as if a radiologist is describing the findings directly. " +
                        "Describe the likely radiological findings visible on the chest X-ray. " +
                        "Mention what areas of the lung are likely affected and what it may indicate clinically. " +
                        "Only plain English, no special characters, no markdown. " +
                        "End with: Further clinical correlation is recommended.",
                prediction, confidence
        );
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<String, Object> responseBody) {
        try {
            List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) responseBody.get("choices");
            Map<String, Object> message =
                    (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            return "Could not parse response: " + e.getMessage();
        }
    }
}