
package be.kdg.integration3.presentation;

import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.service.ProcessorFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import be.kdg.integration3.adapter.EventAdapter;
import java.sql.Timestamp;
import java.util.List;

@RestController
@RequestMapping("/api/barcodes")
public class BarcodeRestController {
    private final BarcodeRepository barcodeRepository;

    public BarcodeRestController(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
    }

    @GetMapping("/")
    public String getHomeView() {
        return "home";
    }

    @GetMapping("/data")
    public String getDataView(Model model) {
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes", barcodes);
        return "data";
    }

    @GetMapping("/add")
    public String getAddView() {
        return "add";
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
