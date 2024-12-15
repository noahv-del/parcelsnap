package be.kdg.integration3.presentation;

import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Controller for handling training and prediction requests
 * related to parcel data.
 */
@Controller
public class PredictionController {

    private final PredictionService predictionService;
    private final BarcodeRepository barcodeRepository;

    @Autowired
    public PredictionController(PredictionService predictionService, BarcodeRepository barcodeRepository) {
        this.predictionService = predictionService;
        this.barcodeRepository = barcodeRepository;
    }

    /**
     * Endpoint to trigger model training for a specific year.
     *
     * @param year  The year for which the model is trained.
     * @param model The model object for adding messages to the view.
     * @return The view name for training results.
     */
    @PostMapping("/train")
    public String trainModel(@RequestParam int year, Model model) {
        try {
            // Retrieve training data dynamically from the database
            List<Map<String, Object>> trainingData = fetchTrainingDataForYear(year);

            // Send the training data to the Python service
            String message = predictionService.trainModel(year, trainingData);
            model.addAttribute("message", message);
        } catch (Exception e) {
            model.addAttribute("error", "Error during model training: " + e.getMessage());
        }

        return "train_result";
    }

    /**
     * Endpoint to trigger prediction for a specific month and year.
     *
     * @param month The month to predict parcel counts for.
     * @param year  The year to predict parcel counts for.
     * @param model The model object for adding prediction results.
     * @return The view name for displaying prediction results.
     */
    @PostMapping("/predict")
    public String predict(@RequestParam int month, @RequestParam int year, Model model) {
        try {
            // Request prediction results from the Python service
            Map<String, Object> prediction = predictionService.getPrediction(year, month);
            model.addAttribute("prediction", prediction);
        } catch (Exception e) {
            model.addAttribute("error", "Error during prediction: " + e.getMessage());
        }

        return "store_owner_stats";
    }

    /**
     * Helper method to fetch training data dynamically for a given year.
     *
     * @param year The year to filter training data for.
     * @return A list of maps containing the training data.
     */
    private List<Map<String, Object>> fetchTrainingDataForYear(int year) {
        return barcodeRepository.getMonthlyReceivedParcels(year).stream()
                .map(row -> Map.of(
                        "month", row[0],
                        "year", year,
                        "parcels_received", row[1]
                ))
                .toList();
    }

    /**
     * Endpoint to display the prediction form.
     *
     * @return The view name for the prediction form.
     */
    @GetMapping("/predict")
    public String showPredictionForm() {
        return "store_owner_stats";
    }
}
