package be.kdg.integration3.service;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.presentation.BarcodeRequest;
import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.adapter.EventAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.Optional;

@Service
public class BarcodeRestService {
    private final Logger logger = LoggerFactory.getLogger(BarcodeRestService.class);
    private final BarcodeService barcodeService;
    private final ShippingService shippingService;
    private final UserService userService;

    public BarcodeRestService(BarcodeService barcodeService, ShippingService shippingService, UserService userService) {
        this.barcodeService = barcodeService;
        this.shippingService = shippingService;
        this.userService = userService;
    }

    /**
     * Process barcode from JSON request and save it.
     */
    public String addBarcodeFromJson(BarcodeRequest request) {
        try {
            Barcode barcode = EventAdapter.adapt(request);

            // Get the authenticated user (store owner)
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            AppUser storeOwner = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));

            barcode.setStoreOwner(storeOwner);
            processAndFetchShipment(barcode);
            return "Processed and Saved Successfully";
        } catch (Exception e) {
            logger.error("Error processing barcode from JSON", e);
            return "Failed to process barcode";
        }
    }

    /**
     * Process barcode from form data and save it.
     */
    public String addBarcodeFromForm(String barcodeValue) {
        try {
            if (barcodeValue == null) {
                throw new IllegalArgumentException("Missing 'barcode' parameter");
            }

            // Process form data and create barcode object
            Barcode barcode = new Barcode();
            barcode.setBarcode(barcodeValue);
            barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            processAndFetchShipment(barcode);

            return "redirect:/data";  // Return the redirect URL after saving
        } catch (Exception e) {
            logger.error("Error processing barcode from form", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Process the barcode and fetch the shipment.
     */
    private void processAndFetchShipment(Barcode barcode) {
        DataProcessor processor = ProcessorFactory.getProcessor("validation");
        processor.processData(barcode);

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<AppUser> currentUserOptional = userService.findByUsername(currentUsername);

        if (currentUserOptional.isPresent()) {
            barcode.setStoreOwner(currentUserOptional.get());
        } else {
            throw new IllegalArgumentException("Store owner not found for username: " + currentUsername);
        }

        barcodeService.save(barcode);
        logger.info("Barcode processed and saved: {}", barcode);

        String apiKey = "AUN57GCV0kKexBtPbMJwPk0LvwxzSS9O";
        shippingService.fetchAndSaveShipment(apiKey, barcode.getBarcode());
    }
}
