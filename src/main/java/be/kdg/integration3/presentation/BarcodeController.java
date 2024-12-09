package be.kdg.integration3.presentation;

import be.kdg.integration3.security.CustomUserDetails;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.domain.Shipment;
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
import java.util.List;
import java.util.Optional;

@Controller
public class BarcodeController {

    private final BarcodeRepository barcodeRepository;
    private final ShipmentRepo shipmentRepo;

    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);

    public BarcodeController(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
        this.shipmentRepo = shipmentRepo;
    }

    /**
     * Main page view
     */
    @GetMapping("/home")
    public String mainPage() {
        return "home";
    }

    /**
     * Home page view
     */
    @GetMapping("/")
    public String homePage() {
        return "home";
    }

    /**
     * Data view - shows all barcodes
     */
    @RequestMapping("/data")
    public String getDataView(Model model){
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes", barcodes);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Authentication: " + auth);
        return "data";
    }

        return "data"; // Return the name of the template that displays the data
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
}



