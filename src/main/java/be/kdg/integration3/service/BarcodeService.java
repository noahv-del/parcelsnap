package be.kdg.integration3.service;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.repository.BarcodeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.Optional;

@Service
public class BarcodeService {

    private final BarcodeRepository barcodeRepository;
    private final UserService userService;
    private final MailService mailService;

    public BarcodeService(BarcodeRepository barcodeRepository, UserService userService, MailService mailService) {
        this.barcodeRepository = barcodeRepository;
        this.userService = userService;
        this.mailService = mailService;
    }

    // Fetch Barcodes by Store Owner ID
    public Page<Barcode> findByStoreId(Long storeOwnerId, Pageable pageable) {
        return barcodeRepository.findByStoreId(storeOwnerId, pageable);
    }

    // Fetch Barcodes by Customer ID
    public Page<Barcode> findByCustomerId(Long customerId, Pageable pageable) {
        return barcodeRepository.findByCustomerId(customerId, pageable);
    }

    // Search Barcodes by Customer ID and Barcode Containing
    public Page<Barcode> findByCustomerIdAndBarcodeContaining(Long customerId, String query, Pageable pageable) {
        return barcodeRepository.findByCustomerIdAndBarcodeContaining(customerId, query, pageable);
    }

    // Search Barcodes by Store Owner and Query
    public Page<Barcode> findBarcodesByStoreOwnerAndQuery(Long storeOwnerId, String query, Pageable pageable) {
        return barcodeRepository.findBarcodesByStoreOwnerAndQuery(storeOwnerId, query, pageable);
    }

    // Fetch Barcode by ID
    public Optional<Barcode> findById(Long id) {
        return barcodeRepository.findById(id);
    }

    // Fetch Barcode by Barcode Value
    public Optional<Barcode> findByBarcode(String barcode) {
        return barcodeRepository.findByBarcode(barcode);
    }

    // Save a Barcode
    public void save(Barcode barcode) {
        barcodeRepository.save(barcode);
    }

    // Delete a Barcode
    public void delete(Barcode barcode) {
        barcodeRepository.delete(barcode);
    }

    // Mark Barcode as Picked Up
    public void markBarcodeAsPickedUp(Long id) {
        barcodeRepository.findById(id).ifPresent(barcode -> {
            barcode.setPickedUpAt(new Timestamp(System.currentTimeMillis()));
            barcodeRepository.save(barcode);
        });
    }

    // Update Customer for a Barcode
    public void updateCustomerForBarcode(Long id, String customerName) {
        Optional<Barcode> barcodeOpt = barcodeRepository.findById(id);

        if (barcodeOpt.isPresent()) {
            Barcode barcode = barcodeOpt.get();
            Optional<AppUser> customerOpt = userService.findByUsername(customerName);

            if (customerOpt.isPresent()) {
                AppUser customer = customerOpt.get();
                barcode.setCustomer(customer);
                save(barcode);

                // Send email if the customer has a valid email
                sendCustomerEmailIfNeeded(customer);
            }
        }
    }

    // Utility Method to Send Email
    private void sendCustomerEmailIfNeeded(AppUser customer) {
        String customerEmail = customer.getEmail();
        if (customerEmail != null && !customerEmail.trim().isEmpty() && isValidEmail(customerEmail)) {
            String subject = "Package Arrived";
            String body = "Dear " + customer.getUsername() + ",\n\nYour package is in Store.\n\nRegards,\nParcelSnap Team";
            try {
                mailService.sendEmail(customerEmail, subject, body);
            } catch (Exception e) {
                // Handle email failure if needed
            }
        }
    }

    // Utility Method to Validate Email Format
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email != null && email.matches(emailRegex);
    }

    // Remove Customer from Barcode
    public void removeCustomerFromBarcode(Long barcodeId) {
        Optional<Barcode> barcodeOpt = barcodeRepository.findById(barcodeId);
        barcodeOpt.ifPresent(barcode -> {
            barcode.setCustomer(null);
            barcodeRepository.save(barcode);
        });
    }

    // Add Barcode
    public Barcode createBarcode(Barcode barcode) {
        return barcodeRepository.save(barcode);
    }
}
