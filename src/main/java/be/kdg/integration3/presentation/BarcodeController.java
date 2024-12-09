package be.kdg.integration3.presentation;

import be.kdg.integration3.security.CustomUserDetails;
import be.kdg.integration3.domain.BackupBarcode;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.domain.Shipment;
import be.kdg.integration3.repository.BackupBarcodeRepository;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.service.UserService;
import be.kdg.integration3.repository.ShipmentRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
public class BarcodeController {

    private final BarcodeRepository barcodeRepository;
    private final ShipmentRepo shipmentRepo;
    private final BackupBarcodeRepository backupBarcodeRepository;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);

    public BarcodeController(BarcodeRepository barcodeRepository, ShipmentRepo shipmentRepo,BackupBarcodeRepository backupBarcodeRepository) {
        this.barcodeRepository = barcodeRepository;
        this.shipmentRepo = shipmentRepo;
        this.backupBarcodeRepository = backupBarcodeRepository;

    }

    /**
     * Main page view
     */
    @GetMapping("/home")
    public String mainPage() {
        return "home";
    }

    @RequestMapping("/")
    public String getHomeView(){
        return "home";
    }

    /**
     * Data view - shows all barcodes
     */
    @RequestMapping("/data")
    public String getDataView(Model model){
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes",barcodes);
        return "data";
    }



    /**
     * Add barcode page view
     */
    @GetMapping("/add")
    public String getAddView() {
        logger.debug("getting add view");
        return "add";
    }

    /**
     * Login page view
     */
    @GetMapping("/login")
    public String getLoginView(){
        logger.debug("getting login view");
        return "login";
    }

    /**
     * Register page view
     */
    @GetMapping("/register")
    public String getRegisterView(){
        logger.debug("getting register view");
        return "register";
    }

    /**
     * Barcode search functionality
     */
    @GetMapping("/data/search")
    public String searchBarcodes(@RequestParam("query") String query, Model model) {
        List<Barcode> barcodes = barcodeRepository.findByBarcodeContaining(query);
        model.addAttribute("barcodes", barcodes);
        return "data";
    }

    /**
     * Mark a barcode as picked up
     */
    @PostMapping("/data/pickup")
    public String markAsPickedUp(@RequestParam("id") Long id) {
        barcodeRepository.findById(id).ifPresent(barcode -> {
            barcode.setPickedUpAt(new Timestamp(System.currentTimeMillis()));
            barcodeRepository.save(barcode);
            logger.info("Marked barcode as picked up: {}", barcode);


            //moving to backup just for the data analysis will use barcode table in the future
            BackupBarcode backup = new BackupBarcode();
            backup.setId(barcode.getId());
            backup.setBarcode(barcode.getBarcode());
            backup.setCreatedAt(barcode.getCreatedAt());
            backup.setPickedUpAt(barcode.getPickedUpAt());
            backupBarcodeRepository.save(backup);
            logger.info("Moved barcode to backup: {}", backup);
        });
        return "redirect:/data"; // Redirect to refresh the table view
    }
    @GetMapping("/shipments/details/{id}")
    public String getShipmentDetails(@PathVariable long id, Model model) {
        Optional<Shipment> shipment = shipmentRepo.findById(id);
        if (shipment.isPresent()) {
            model.addAttribute("shipment", shipment.get());
        } else {
            model.addAttribute("shipment", null);
            model.addAttribute("errorMessage", "Shipment not found for the given barcode.");
        }
        return "details";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/data"; // Redirect to your data page
    }

    @PostMapping("/delete/{id}")
    public String handleBarcodeDeletion(@PathVariable Long id) {
        logger.info("Attempting to delete barcode with ID: {}", id);

        // Fetch the barcode
        Barcode barcode = barcodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid barcode ID"));

        logger.info("Fetched barcode: {}", barcode);

        // Update pickedUpAt timestamp
        barcode.setPickedUpAt(new Timestamp(System.currentTimeMillis()));
        logger.info("Updated picked-up timestamp: {}", barcode.getPickedUpAt());

        // Save barcode to backup repository
        BackupBarcode backup = new BackupBarcode();
        backup.setId(barcode.getId());
        backup.setBarcode(barcode.getBarcode());
        backup.setCreatedAt(barcode.getCreatedAt());
        backup.setPickedUpAt(barcode.getPickedUpAt());
        backupBarcodeRepository.save(backup);

        logger.info("Moved barcode to backup: {}", backup);

        // Delete barcode from main repository
        barcodeRepository.delete(barcode);
        logger.info("Deleted barcode with ID: {}", id);

        return "redirect:/data";
    }











}

