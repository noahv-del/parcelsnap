package be.kdg.integration3.presentation;

import be.kdg.integration3.security.CustomUserDetails;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class BarcodeController {

    private final BarcodeRepository barcodeRepository;
    private final UserService userService;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);

    public BarcodeController(BarcodeRepository barcodeRepository, UserService userService) {
        this.barcodeRepository = barcodeRepository;
        this.userService = userService;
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
    public String getDataView(Model model, @AuthenticationPrincipal CustomUserDetails currentUser) {
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes", barcodes);

        // Add current user details to the model (including profile image)
        if (currentUser != null) {
            model.addAttribute("currentUser", currentUser);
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
    public String getLoginView() {
        logger.debug("getting login view");
        return "login";
    }

    /**
     * Register page view
     */
    @GetMapping("/register")
    public String getRegisterView() {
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
        return "data"; // Return the template displaying the search results
    }

    /**
     * Mark a barcode as picked up
     */
    @PostMapping("/data/pickup")
    public String markAsPickedUp(@RequestParam("id") Long id) {
        barcodeRepository.findById(id).ifPresent(barcode -> {
            barcode.setPickedUpAt(new java.sql.Timestamp(System.currentTimeMillis()));
            barcodeRepository.save(barcode);
        });
        return "redirect:/data"; // Redirect to refresh the table view after the update
    }
}
