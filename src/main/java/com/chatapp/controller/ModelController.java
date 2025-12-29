package com.chatapp.controller;

import com.chatapp.client.OpenRouterClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/models")
@CrossOrigin(origins = "*")
public class ModelController {

    private final OpenRouterClient openRouterClient;

    public ModelController(OpenRouterClient openRouterClient) {
        this.openRouterClient = openRouterClient;
    }

    @GetMapping
    public ResponseEntity<List<String>> getAvailableModels() {
        List<String> models = openRouterClient.getModels();
        return ResponseEntity.ok(models);
    }
}