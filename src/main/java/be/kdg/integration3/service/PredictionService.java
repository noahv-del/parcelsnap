package be.kdg.integration3.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class PredictionService {
    private final RestTemplate restTemplate;

    public PredictionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Trains the model with data for a specific year.
     */
    public String trainModel(int year, Object data) {
        String url = "http://127.0.0.1:5000/train";
        Map<String, Object> request = Map.of("year", year, "data", data);
        try {
            return restTemplate.postForObject(url, request, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Training failed: " + e.getMessage());
        }
    }

    /**
     * Requests a prediction from the Python API for the specified month and year.
     */
    public Map<String, Object> getPrediction(int year, int month) {
        String url = "http://127.0.0.1:5000/predict";
        Map<String, Integer> request = Map.of("year", year, "month", month);

        try {
            return restTemplate.postForObject(url, request, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Prediction failed: " + e.getMessage());
        }
    }
}
