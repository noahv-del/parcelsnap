package be.kdg.integration3.presentation;

import be.kdg.integration3.service.BarcodeRestService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequestMapping("/api/barcodes")
public class BarcodeRestController {

    private final BarcodeRestService barcodeRestService;

    public BarcodeRestController(BarcodeRestService barcodeRestService) {
        this.barcodeRestService = barcodeRestService;
    }

    @PostMapping(consumes = "application/json")
    @ResponseBody
    public String addBarcodeFromJson(@RequestBody BarcodeRequest request) {
        return barcodeRestService.addBarcodeFromJson(request);
    }

    @PostMapping(consumes = "application/x-www-form-urlencoded")
    public String addBarcodeFromForm(@RequestParam Map<String, String> formRequest) {
        String barcodeValue = formRequest.get("barcode");
        return barcodeRestService.addBarcodeFromForm(barcodeValue);
    }
}
