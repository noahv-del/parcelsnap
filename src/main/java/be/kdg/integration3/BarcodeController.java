
package be.kdg.integration3;

import org.springframework.web.bind.annotation.*;
import java.sql.Timestamp;

@RestController
@RequestMapping("/api/barcodes")
public class BarcodeController {

    private BarcodeRepository barcodeRepository;
    public BarcodeController(BarcodeRepository barcodeRepository) {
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

class BarcodeRequest {
    private String barcode;

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
}
