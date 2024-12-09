package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.BackupBarcode;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.repository.BackupBarcodeRepository;
import be.kdg.integration3.repository.BarcodeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Controller
public class BarcodeController {
    private final BarcodeRepository barcodeRepository;
    private final BackupBarcodeRepository backupBarcodeRepository;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);


    public BarcodeController(BarcodeRepository barcodeRepository, BackupBarcodeRepository backupBarcodeRepository) {
        this.barcodeRepository = barcodeRepository;
        this.backupBarcodeRepository = backupBarcodeRepository;
    }

    @RequestMapping("/")
    public String getHomeView(){
        return "home";
    }
    @RequestMapping("/data")
    public String getDataView(Model model){
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes",barcodes);
        return "data";
    }
    @GetMapping("/add")
    public String getAddView() {
        logger.debug("getting add view");
        return "add";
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

