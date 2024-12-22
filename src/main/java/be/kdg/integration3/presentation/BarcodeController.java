package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.domain.Shipment;
import be.kdg.integration3.service.BarcodeService;
import be.kdg.integration3.service.MailService;
import be.kdg.integration3.service.ShippingService;
import be.kdg.integration3.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class BarcodeController {

    private final BarcodeService barcodeService;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);
    private final UserService userService;
    private final ShippingService shippingService;

    public BarcodeController(BarcodeService barcodeService, UserService userService, ShippingService shippingService) {
        this.barcodeService = barcodeService;
        this.userService = userService;
        this.shippingService = shippingService;
    }
    /**
     * Main page view
     */
    @GetMapping("/home")
    public String mainPage() {
        return "home";
    }

    @GetMapping("/features")
    public String featuresPage() {
        return "features";
    }

    @GetMapping("/how-it-works")
    public String howitWorksPage() {
        return "how-it-works";
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "contact";
    }

    @RequestMapping("/")
    public String getHomeView() {
        return "home";
    }

    @GetMapping("/data")
    public String getOwnerBarcodes(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "100") int size,
                                   Model model) {
        AppUser currentUser = getCurrentUser();
        Page<Barcode> barcodes = barcodeService.findByStoreId(currentUser.getId(), PageRequest.of(page, size));
        model.addAttribute("barcodes", barcodes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", barcodes.getTotalPages());
        return "data";
    }

    @GetMapping("/my-packages")
    public String getCustomerBarcodes(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "100") int size,
                                      Model model) {
        AppUser currentUser = getCurrentUser();
        Page<Barcode> barcodes = barcodeService.findByCustomerId(currentUser.getId(), PageRequest.of(page, size));
        model.addAttribute("barcodes", barcodes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", barcodes.getTotalPages());
        return "my-packages";
    }

    @GetMapping("/my-packages/search")
    public String searchMyPackages(@RequestParam("query") String query,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "100") int size,
                                   Model model) {
        AppUser currentUser = getCurrentUser();
        Page<Barcode> barcodes = barcodeService.findByCustomerIdAndBarcodeContaining(currentUser.getId(), query.trim(), PageRequest.of(page, size));
        model.addAttribute("barcodes", barcodes);
        return "my-packages";
    }

    @GetMapping("/data/search")
    public String searchOwnerPackages(@RequestParam("query") String query,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "100") int size,
                                      Model model) {
        AppUser currentUser = getCurrentUser();
        Page<Barcode> barcodes = barcodeService.findBarcodesByStoreOwnerAndQuery(currentUser.getId(), query.trim(), PageRequest.of(page, size));
        model.addAttribute("barcodes", barcodes);
        return "data";
    }

    /**
     * Get shipment details
     */
    @GetMapping("/shipments/details/{id}")
    public String getShipmentDetails(@PathVariable long id, Model model) {
        Optional<Shipment> shipment = shippingService.findById(id);
        if (shipment.isPresent()) {
            model.addAttribute("shipment", shipment.get());
        } else {
            model.addAttribute("shipment", null);
            model.addAttribute("errorMessage", "Shipment not found for the given barcode.");
        }
        return "details";
    }

    /**
     * Add barcode page view
     */
    @GetMapping("/add")
    public String getAddView() {
        logger.debug("Getting add view");
        return "add";
    }

    @PostMapping("/add")
    public String addBarcode(@ModelAttribute Barcode barcode) {
        barcodeService.createBarcode(barcode);
        return "redirect:/data";
    }

    @PostMapping("/data/pickup")
    public String markAsPickedUp(@RequestParam("id") Long id) {
        barcodeService.markBarcodeAsPickedUp(id);
        return "redirect:/data";
    }

    @PostMapping("/data/update-customer")
    public String updateCustomer(@RequestParam("id") Long id, @RequestParam("customer") String customerName) {
        barcodeService.updateCustomerForBarcode(id, customerName);
        return "redirect:/data";
    }

    @PostMapping("/data/remove-customer")
    public String removeCustomer(@RequestParam("id") Long barcodeId) {
        barcodeService.removeCustomerFromBarcode(barcodeId);
        return "redirect:/data";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }


    @GetMapping("/register")
    public String getRegisterView() {
        logger.debug("Getting register view");
        return "register";
    }

    private AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}
