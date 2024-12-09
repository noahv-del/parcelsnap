package be.kdg.integration3.presentation;

import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.service.ProcessorFactory;
import be.kdg.integration3.service.ShippingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import be.kdg.integration3.adapter.EventAdapter;

import java.sql.Timestamp;
import java.util.Map;

@Controller // Changed from @RestController to @Controller to allow redirection to /data
@RequestMapping("/api/barcodes")
public class BarcodeRestController {
    private final BarcodeRepository barcodeRepository;
    private final Logger logger = LoggerFactory.getLogger(BarcodeRestController.class);
    private final ShippingService shippingService;

    public BarcodeRestController(BarcodeRepository barcodeRepository, ShippingService shippingService) {
        this.barcodeRepository = barcodeRepository;
        this.shippingService = shippingService;
    }

    @PostMapping(consumes = "application/json") // Process JSON request
    @ResponseBody
    public String addBarcodeFromJson(@RequestBody BarcodeRequest request) {
        Barcode barcode = EventAdapter.adapt(request);
        DataProcessor processor = ProcessorFactory.getProcessor("validation");
        processor.processData(barcode); // Process the barcode dynamically
        barcodeRepository.save(barcode);
        return "Processed and Saved Successfully";
    }

    @PostMapping(consumes = "application/x-www-form-urlencoded") // Process form-urlencoded request
    public String addBarcodeFromForm(@RequestParam Map<String, String> formRequest) {
        String barcodeValue = formRequest.get("barcode");
        if (barcodeValue == null) {
            throw new IllegalArgumentException("Missing 'barcode' parameter");
        }

        // Process form data and create barcode object
        Barcode barcode = new Barcode();
        barcode.setBarcode(barcodeValue);
        barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        DataProcessor processor = ProcessorFactory.getProcessor("validation");
        processor.processData(barcode);
        barcodeRepository.save(barcode);

        logger.info("Barcode processed and saved: {}", barcode);

        // Return redirect response to /data
        return "redirect:/data";
    }
    @PostMapping
    public String receiveBarcode(@RequestBody BarcodeRequest barcodeRequest) {
        String barcode = barcodeRequest.getBarcode();
        String apiKey = "AUN57GCV0kKexBtPbMJwPk0LvwxzSS9O";
        shippingService.fetchAndSaveShipment(apiKey, barcode);
        return "Barcode processed successfully: " + barcode;
    }
}
