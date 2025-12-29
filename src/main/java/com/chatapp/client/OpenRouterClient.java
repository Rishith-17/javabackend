package com.chatapp.client;

import com.chatapp.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenRouterClient {

    private final AppProperties appProperties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OpenRouterClient(AppProperties appProperties, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.appProperties = appProperties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Generate embeddings for the given text using OpenRouter API
     *
     * @param text  The text to embed
     * @param model The model to use for embeddings
     * @return List of embedding values
     */
    public List<Double> embeddings(String text, String model) {
        if (appProperties.getOpenrouterApiKey() == null || appProperties.getOpenrouterApiKey().isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
        }

        String url = "https://openrouter.ai/api/v1/embeddings";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("input", text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(appProperties.getOpenrouterApiKey());
        headers.set("HTTP-Referer", "http://localhost:5173"); // For OpenRouter tracking
        headers.set("X-Title", "AI Chat App");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseBody = response.getBody();
                if (responseBody != null && responseBody.has("data")) {
                    JsonNode data = responseBody.get("data").get(0);
                    if (data.has("embedding")) {
                        return objectMapper.convertValue(data.get("embedding"), List.class);
                    }
                }
            }
            throw new RuntimeException("Failed to get embeddings: " + (response.getBody() != null ? response.getBody().toString() : "Empty response"));
        } catch (Exception e) {
            throw new RuntimeException("Error calling OpenRouter embeddings API: " + e.getMessage(), e);
        }
    }

    /**
     * Generate chat response using OpenRouter API
     *
     * @param messages List of messages in the conversation
     * @param model    The model to use for chat completion
     * @return Generated response text
     */
    public String chat(List<Map<String, String>> messages, String model) {
        if (appProperties.getOpenrouterApiKey() == null || appProperties.getOpenrouterApiKey().isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
        }

        String url = "https://openrouter.ai/api/v1/chat/completions";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(appProperties.getOpenrouterApiKey());
        headers.set("HTTP-Referer", "http://localhost:5173"); // For OpenRouter tracking
        headers.set("X-Title", "AI Chat App");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseBody = response.getBody();
                if (responseBody != null && responseBody.has("choices")) {
                    JsonNode choices = responseBody.get("choices");
                    if (choices.isArray() && choices.size() > 0) {
                        JsonNode firstChoice = choices.get(0);
                        if (firstChoice.has("message")) {
                            JsonNode message = firstChoice.get("message");
                            if (message.has("content")) {
                                return message.get("content").asText();
                            }
                        }
                    }
                }
            }
            throw new RuntimeException("Failed to get chat response: " + (response.getBody() != null ? response.getBody().toString() : "Empty response"));
        } catch (Exception e) {
            throw new RuntimeException("Error calling OpenRouter chat API: " + e.getMessage(), e);
        }
    }

    /**
     * Get list of available models from OpenRouter (cached for 24 hours)
     *
     * @return List of available models
     */
    @Cacheable(value = "models", key = "#root.methodName", unless = "#result == null")
    public List<String> getModels() {
        String url = "https://openrouter.ai/api/v1/models";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(appProperties.getOpenrouterApiKey());

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseBody = response.getBody();
                if (responseBody != null && responseBody.has("data")) {
                    // Return model IDs
                    return List.of(); // Simplified for now
                }
            }
            return List.of();
        } catch (Exception e) {
            return List.of();
        }
    }
}