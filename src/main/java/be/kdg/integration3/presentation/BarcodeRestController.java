package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.repository.UserRepository;
import be.kdg.integration3.service.ProcessorFactory;
import be.kdg.integration3.service.ShippingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import be.kdg.integration3.adapter.EventAdapter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.repository.UserRepository;

import java.sql.Timestamp;
import java.util.Map;
import java.util.Optional;

@Controller // Changed from @RestController to @Controller to allow redirection to /data
@RequestMapping("/api/barcodes")
public class BarcodeRestController {
    private final BarcodeRepository barcodeRepository;
    private final Logger logger = LoggerFactory.getLogger(BarcodeRestController.class);
    private final ShippingService shippingService;
    private final UserRepository userRepository;

    public BarcodeRestController(BarcodeRepository barcodeRepository, ShippingService shippingService, UserRepository userRepository) {
        this.barcodeRepository = barcodeRepository;
        this.userRepository = userRepository;
        this.shippingService = shippingService;
        this.userRepository = userRepository;
    }


    @PostMapping(consumes = "application/json") // process JSON request
    @ResponseBody
    public String addBarcodeFromJson(@RequestBody BarcodeRequest request) {
        try {
            Barcode barcode = EventAdapter.adapt(request);

            // Get the authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();            AppUser storeOwner = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            // Set the store owner
            barcode.setStoreOwner(storeOwner);

            processAndFetchShipment(barcode);
            return "Processed and Saved Successfully";
        } catch (Exception e) {
            logger.error(e.getMessage());
            return "Failed to process barcode";
        }
    }

    @PostMapping(consumes = "application/x-www-form-urlencoded") // Process form-urlencoded request
    public String addBarcodeFromForm(@RequestParam Map<String, String> formRequest) {
        try {
            String barcodeValue = formRequest.get("barcode");
            if (barcodeValue == null) {
                throw new IllegalArgumentException("Missing 'barcode' parameter");
            }

            //process form data and create barcode object
            Barcode barcode = new Barcode();
            barcode.setBarcode(barcodeValue);
            barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));

            processAndFetchShipment(barcode);
            //return redirect response to /data
            return "redirect:/data";

        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void processAndFetchShipment(Barcode barcode) {
        DataProcessor processor = ProcessorFactory.getProcessor("validation");
        processor.processData(barcode);

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<AppUser> currentUserOptional = userRepository.findByUsername(currentUsername);

        if (currentUserOptional.isPresent()) {
            barcode.setStoreOwner(currentUserOptional.get());
        } else {
            throw new IllegalArgumentException("Store owner not found for username: " + currentUsername);
        }

        barcodeRepository.save(barcode);
        logger.info("Barcode processed and saved: {}", barcode);

        String apiKey = "AUN57GCV0kKexBtPbMJwPk0LvwxzSS9O";
        shippingService.fetchAndSaveShipment(apiKey, barcode.getBarcode());
    }
}
