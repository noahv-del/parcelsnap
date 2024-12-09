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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
        });
        return "redirect:/data"; // Redirect to refresh the table view
    }
    @GetMapping("/shipments/details/{id}")
    public String getShipmentDetails(@PathVariable long id, Model model) {
        Optional<Shipment> shipment = shipmentRepo.findById(id);
        if (shipment.isPresent()) {
            model.addAttribute("shipment", shipment.get());
        } else {
            // Handle case where shipment is not found (optional: display an error page)
            throw new RuntimeException("Shipment not found for id " + id);
        }
        return "details"; // Thymeleaf template name
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/data"; // Redirect to your data page
    }

//    @PostMapping("/delete/{id}")
//    public String deleteBarcode(@PathVariable Long id) {
//            logger.info("Attempting to delete barcode with ID: {}", id);
//
//
//            //fetching the barcode from the database by its id
//            Barcode barcode = barcodeRepository.findById(id)
//                    .orElseThrow(() -> new IllegalArgumentException("Invalid barcode ID"));
//
//            logger.info("Deleting barcode with ID: {}, Barcode: {}", barcode.getId(), barcode.getBarcode());
//
//            //updating pickedUpAt timestamp for stats
//            barcode.setPickedUpAt(new Timestamp(new Date().getTime()));
//            logger.info("Picked-up timestamp: {}", barcode.getPickedUpAt());
//
//            //saving the barcode with the updated pickedUpAt
//            barcodeRepository.save(barcode);
//
//            //delete the barcode from the dataBase (make a separate list of these)?
//            barcodeRepository.delete(barcode);
//
//            logger.info("Successfully deleted barcode and redirecting to /data");
//            return "redirect:/data";
//
//    }





    @PostMapping("/delete/{id}")
    public String deleteBarcode(@PathVariable Long id) {
        logger.info("Attempting to delete barcode with ID: {}", id);

        // Fetch the barcode
        Barcode barcode = barcodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid barcode ID"));

        // Update pickedUpAt timestamp
        barcode.setPickedUpAt(new Timestamp(System.currentTimeMillis()));

        // Save to BackupBarcode table
        BackupBarcode backup = new BackupBarcode();
        backup.setId(barcode.getId());
        backup.setBarcode(barcode.getBarcode());
        backup.setCreatedAt(barcode.getCreatedAt());
        backup.setPickedUpAt(barcode.getPickedUpAt());
        backupBarcodeRepository.save(backup);

        logger.info("Moved to backup: {}", backup);

        // Delete from main Barcode table
        barcodeRepository.delete(barcode);
        logger.info("Successfully deleted barcode with ID: {}", id);

        return "redirect:/data";
    }

    @PostMapping("/api/barcodes")
    public String addBarcode(@RequestBody BarcodeRequest request) {
        Barcode barcode = new Barcode();
        barcode.setBarcode(request.getBarcode());
        barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        barcodeRepository.save(barcode);

        logger.info("Barcode added successfully: {}", barcode);
        return "redirect:/data";
    }









}

