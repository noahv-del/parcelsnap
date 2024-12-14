package be.kdg.integration3.service;

import be.kdg.integration3.presentation.PredictionController;
import be.kdg.integration3.repository.BarcodeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class PredictionService {
    private final RestTemplate restTemplate;

    public PredictionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String trainModel(int year, List<Map<String, Object>> data) {
        String url = "http://127.0.0.1:5000/train";
        Map<String, Object> request = Map.of("year", year, "data", data);

        try {
            return restTemplate.postForObject(url, request, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Training service failed: " + e.getMessage());
        }
    }

    public Map<String, Object> getPrediction(int year, int month) {
        String url = "http://127.0.0.1:5000/predict"; // Python API endpoint
        Map<String, Integer> request = Map.of("year", year, "month", month);

        try {
            return restTemplate.postForObject(url, request, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Prediction service failed: " + e.getMessage());
        }
    }

}

