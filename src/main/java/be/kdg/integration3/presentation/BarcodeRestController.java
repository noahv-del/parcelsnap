
package be.kdg.integration3.presentation;

import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.service.ProcessorFactory;
import org.springframework.web.bind.annotation.*;
import be.kdg.integration3.adapter.EventAdapter;
import java.sql.Timestamp;

@RestController
@RequestMapping("/api/barcodes")
public class BarcodeRestController {
    private final BarcodeRepository barcodeRepository;

    public BarcodeRestController(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
    }

    @PostMapping
    public String addBarcode(@RequestBody BarcodeRequest request) {
        Barcode barcode = EventAdapter.adapt(request);
        DataProcessor processor = ProcessorFactory.getProcessor("validation");
        processor.processData(barcode); // Process the barcode dynamically
        barcodeRepository.save(barcode);
        return "Processed and Saved Successfully";
    }
}
