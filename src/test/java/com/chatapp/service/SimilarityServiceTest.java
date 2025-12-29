package com.chatapp.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SimilarityServiceTest {

    private final SimilarityService similarityService = new SimilarityService();

    @Test
    public void testCosineSimilarity_identicalVectors() {
        List<Double> vectorA = Arrays.asList(1.0, 2.0, 3.0);
        List<Double> vectorB = Arrays.asList(1.0, 2.0, 3.0);
        
        double similarity = similarityService.cosineSimilarity(vectorA, vectorB);
        assertEquals(1.0, similarity, 0.001);
    }

    @Test
    public void testCosineSimilarity_orthogonalVectors() {
        List<Double> vectorA = Arrays.asList(1.0, 0.0);
        List<Double> vectorB = Arrays.asList(0.0, 1.0);
        
        double similarity = similarityService.cosineSimilarity(vectorA, vectorB);
        assertEquals(0.0, similarity, 0.001);
    }

    @Test
    public void testCosineSimilarity_oppositeVectors() {
        List<Double> vectorA = Arrays.asList(1.0, 2.0, 3.0);
        List<Double> vectorB = Arrays.asList(-1.0, -2.0, -3.0);
        
        double similarity = similarityService.cosineSimilarity(vectorA, vectorB);
        assertEquals(-1.0, similarity, 0.001);
    }

    @Test
    public void testCosineSimilarity_differentDimensions() {
        List<Double> vectorA = Arrays.asList(1.0, 2.0);
        List<Double> vectorB = Arrays.asList(1.0, 2.0, 3.0);
        
        assertThrows(IllegalArgumentException.class, () -> {
            similarityService.cosineSimilarity(vectorA, vectorB);
        });
    }
}