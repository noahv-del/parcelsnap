
package be.kdg.integration3.presentation;

import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import org.springframework.web.bind.annotation.*;
import java.sql.Timestamp;

@RestController
@RequestMapping("/api/barcodes")
public class BarcodeRestController {

    private BarcodeRepository barcodeRepository;
    public BarcodeRestController(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
    }

    @PostMapping
    public Barcode addBarcode(@RequestBody BarcodeRequest request) {
        Barcode barcode = new Barcode();
        barcode.setBarcode(request.getBarcode());
        barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        return barcodeRepository.save(barcode);
    }
}

