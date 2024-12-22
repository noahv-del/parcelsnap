package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.domain.Shipment;
import be.kdg.integration3.repository.ShipmentRepo;
import be.kdg.integration3.repository.UserRepository;
import be.kdg.integration3.service.MailService;
import jakarta.mail.MessagingException;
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

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Controller
public class BarcodeController {

    private final BarcodeRepository barcodeRepository;
    private final ShipmentRepo shipmentRepo;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);
    private final UserRepository userRepository;
    private final MailService mailService;

    public BarcodeController(BarcodeRepository barcodeRepository, ShipmentRepo shipmentRepo, UserRepository userRepository, MailService mailService) {
        this.barcodeRepository = barcodeRepository;
        this.shipmentRepo = shipmentRepo;
        this.userRepository = userRepository;
        this.mailService = mailService;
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

    //    /**
//     * Data view - shows paginated barcodes
//     */
//    @RequestMapping("/data")
//    public String getDataView(@RequestParam(defaultValue = "0") int page,
//                              @RequestParam(defaultValue = "100") int size,
//                              Model model) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
//        Page<Barcode> barcodes = barcodeRepository.findAll(pageable);
//
//        model.addAttribute("barcodes", barcodes);
//        model.addAttribute("currentPage", barcodes.getNumber());
//        model.addAttribute("totalPages", barcodes.getTotalPages());
//        return "data";
//    }
    @GetMapping("/data")
    public String getOwnerBarcodes(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "100") int size,
                                   Model model) {
        AppUser currentUser = getCurrentUser();
        // Fetch barcodes mapped to this store owner
        Page<Barcode> barcodes = barcodeRepository.findByStoreId(currentUser.getId(), PageRequest.of(page, size));

        // Add barcodes and pagination info to the model
        model.addAttribute("barcodes", barcodes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", barcodes.getTotalPages());

        return "data"; // View name for Thymeleaf template
    }

    @GetMapping("/my-packages")
    public String getCustomerBarcodes(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "100") int size,
                                      Model model) {
        AppUser currentUser = getCurrentUser();
        Page<Barcode> barcodes = barcodeRepository.findByCustomerId(currentUser.getId(), PageRequest.of(page, size));

        // Add barcodes and pagination info to the model
        model.addAttribute("barcodes", barcodes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", barcodes.getTotalPages());

        return "my-packages"; // Thymeleaf template for "My Packages" page
    }

    @GetMapping("/my-packages/search")
    public String searchMyPackages(
            @RequestParam("query") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            Model model) {
            
        AppUser currentUser = getCurrentUser();
        String cleanedQuery = query.trim();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Barcode> barcodes = barcodeRepository.findByCustomerIdAndBarcodeContaining(
            currentUser.getId(), 
            cleanedQuery, 
            pageable
        );
        
        model.addAttribute("barcodes", barcodes);
        return "my-packages";
    }

    /**
     * Add barcode page view
     */
    @GetMapping("/add")
    public String getAddView() {
        logger.debug("Getting add view");
        return "add";
    }

    /**
     * Login page view
     */
    @GetMapping("/login")
    public String getLoginView() {
        logger.debug("Getting login view");
        return "login";
    }

    /**
     * Register page view
     */
    @GetMapping("/register")
    public String getRegisterView() {
        logger.debug("Getting register view");
        return "register";
    }

    /**
     * Barcode search functionality
     */
    @GetMapping("/data/search")
    public String searchBarcodes(@RequestParam("query") String query,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "100") int size,
                                 Model model) {
        String cleanedQuery = query.trim();  // Clean up the query

        // Define pagination and sorting
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        // Search for users by part of their username
        List<AppUser> users = userRepository.findByUsernameContainingIgnoreCase(cleanedQuery);

        Long customerId = null;
        if (!users.isEmpty()) {
            customerId = users.getFirst().getId();  // Take the first user or modify logic if needed
        }

        // Search for barcodes by the query (barcode or customer ID)
        Page<Barcode> barcodes;
        if (customerId != null) {
            barcodes = barcodeRepository.findByBarcodeOrCustomer(cleanedQuery, customerId, pageable);
        } else {
            barcodes = barcodeRepository.findByBarcodeOrCustomer(cleanedQuery, null, pageable);
        }

        // Add the results to the model
        model.addAttribute("barcodes", barcodes);
        model.addAttribute("currentPage", barcodes.getNumber());
        model.addAttribute("totalPages", barcodes.getTotalPages());

        // Return the data view with search results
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
        });
        return "redirect:/data";
    }

    /**
     * Get shipment details
     */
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

    /**
     * Handle barcode deletion
     */
    @PostMapping("/delete/{id}")
    public String handleBarcodeDeletion(@PathVariable Long id) {
        logger.info("Attempting to delete barcode with ID: {}", id);
        Barcode barcode = barcodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid barcode ID"));
        barcode.setPickedUpAt(new Timestamp(System.currentTimeMillis()));
        barcodeRepository.delete(barcode);
        logger.info("Deleted barcode with ID: {}", id);

        return "redirect:/data";
    }

    @PostMapping("/contact")
    public String sendContactForm(@RequestParam("name") String name,
                                  @RequestParam("email") String email,
                                  @RequestParam("message") String message,
                                  Model model) {
        logger.info("Received request to send contact email");
        try {
            String subject = "New Contact Form Submission from " + name;
            String body = "You have received a new message:\n\n" +
                    "Name: " + name + "\n" +
                    "Email: " + email + "\n" +
                    "Message: " + message;

            // Send the email
            mailService.sendEmail("parcelsnap@techwijs.be", subject, body);
            model.addAttribute("successMessage", "Your message has been sent successfully.");
        } catch (Exception e) {
            logger.error("Error sending contact email", e);
            model.addAttribute("errorMessage", "There was an error sending your message");
        }
        return "contact";
    }

    @PostMapping("/data/update-customer")
    public String updateCustomer(@RequestParam("id") Long id, @RequestParam("customer") String customerName) {
        logger.info("Received request to update customer for barcode ID: {} with customer name: {}", id, customerName);

        // Find the barcode by its ID
        Optional<Barcode> barcodeOpt = barcodeRepository.findById(id);

        if (barcodeOpt.isPresent()) {
            Barcode barcode = barcodeOpt.get();
            logger.info("Barcode found for ID: {}. Barcode details: {}", id, barcode);

            Optional<AppUser> customerOpt = userRepository.findByUsername(customerName); // Assuming you have this method

            if (customerOpt.isPresent()) {
                AppUser customer = customerOpt.get();
                logger.info("Customer found with username: {}. Customer details: {}", customerName, customer);

                barcode.setCustomer(customer);
                barcode.getCustomer().setUsername(customer.getUsername());
                barcodeRepository.save(barcode); // Save the updated barcode
                logger.info("Updated customer for barcode ID {}: {}", id, customerName);

                // Send email if customer has an email address
                String customerEmail = customer.getEmail() != null ? customer.getEmail().trim() : null;
                if (customerEmail != null && !customerEmail.isEmpty() && isValidEmail(customerEmail)) {
                    logger.info("Preparing to send email to customer. Email: {}, Subject: {}, Body: {}",
                            customerEmail, "Package Arrived",
                            "Dear " + customer.getUsername() + ",\n\nYour package is in Store.\n\nRegards,\nParcelSnap Team");
                    try {
                        mailService.sendEmail(customerEmail, "Package Arrived",
                                "Dear " + customer.getUsername() + ",\n\nYour package is in Store.\n\nRegards,\nParcelSnap Team");
                        logger.info("Email sent successfully to {}", customerEmail);
                    } catch (jakarta.mail.SendFailedException e) {
                        logger.error("Invalid recipient address for email: {}. Error: {}", customerEmail, e.getMessage());
                    } catch (Exception e) {
                        logger.error("Failed to send email to {}. Error: {}", customerEmail, e.getMessage());
                    }
                } else {
                    logger.warn("Customer {} does not have a valid email address. Email: {}", customerName, customerEmail);
                }
            } else {
                // Handle case where customer is not found
                logger.error("Customer not found with username: {}", customerName);
            }
        } else {
            // Handle case where barcode is not found
            logger.error("Barcode not found with ID: {}", id);
        }

        logger.info("Completed request to update customer for barcode ID: {}", id);
        return "redirect:/data";
    }

    // Utility method for email validation
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email != null && email.matches(emailRegex);
    }

    @PostMapping("/data/remove-customer")
    public String removeCustomer(@RequestParam("id") Long barcodeId) {
        // Find the barcode by ID
        Optional<Barcode> optionalBarcode = barcodeRepository.findById(barcodeId);

        if (optionalBarcode.isPresent()) {
            Barcode barcode = optionalBarcode.get();
            if (barcode.getCustomer() != null) {
                barcode.setCustomer(null);  // Remove the customer from the barcode
                barcodeRepository.save(barcode);  // Save the updated barcode back to the database
            }
        }

        // Redirect to the list page with updated data
        return "redirect:/data";
    }

    @GetMapping("/customer/barcode")
    public String getCustomerBarcodePage() {
        return "customer-barcode";
    }

    // src/main/java/be/kdg/integration3/presentation/BarcodeController.java
    @PostMapping("/customer/barcode")
    public String updateCustomerBarcode(@RequestParam("barcode") String barcode, @RequestParam("customer") String customerName, Model model) {
        // Find the Barcode by the barcode value
        Optional<Barcode> barcodeOpt = barcodeRepository.findByBarcode(barcode);

        if (barcodeOpt.isPresent()) {
            Barcode barcodeEntity = barcodeOpt.get();

            // Find the AppUser (customer) by customer name (or other identifier)
            Optional<AppUser> customerOpt = userRepository.findByUsername(customerName); // Assuming you have this method

            if (customerOpt.isPresent()) {
                AppUser customer = customerOpt.get();
                barcodeEntity.setCustomer(customer);  // Set the AppUser object (customer) to the barcode
                barcodeRepository.save(barcodeEntity);  // Save the updated barcode
                model.addAttribute("barcode", barcodeEntity);  // Add updated barcode to the model
                model.addAttribute("success", "Customer updated successfully");
            } else {
                // Handle case where customer is not found
                model.addAttribute("error", "Customer not found with name: " + customerName);
            }
        } else {
            // Handle case where barcode is not found
            model.addAttribute("error", "Barcode not found with barcode: " + barcode);
        }

        return "customer-barcode";  // Return to the same page
    }
    private AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}
