package be.kdg.integration3.presentation;

import be.kdg.integration3.service.PredictionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Controller
public class PredictionController {
    private final PredictionService predictionService;


    public PredictionController(PredictionService predictionService, RestTemplate restTemplate) {
        this.predictionService = predictionService;


    }

    @PostMapping("/train")
    public String trainModel(@RequestParam int year, Model model) {
        try {
            //replace with actual data retrieval
            List<Map<String, Object>> data = fetchTrainingDataForYear(year);
            String message = predictionService.trainModel(year, data);
            model.addAttribute("message", message);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "train_result";
    }

    @PostMapping("/predict")
    public String predict(@RequestParam int month, @RequestParam int year, Model model) {
        try {
            Map<String, Object> prediction = predictionService.getPrediction(year, month);
            model.addAttribute("prediction", prediction);
        } catch (Exception e) {
            model.addAttribute("error", "Error occurred: " + e.getMessage());
        }

        return "store_owner_stats";
    }


    private List<Map<String, Object>> fetchTrainingDataForYear(int year) {

        return List.of(
                Map.of("month", 1, "year", year, "parcels_received", 100),
                Map.of("month", 2, "year", year, "parcels_received", 120)

        );
    }
}

