package be.kdg.integration3.presentation;

import be.kdg.integration3.service.ShippingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/barcodes")
public class CodeController {

    @Autowired
    private ShippingService shippingService;

    @PostMapping
    public String receiveBarcode(@RequestBody BarcodeRequest barcodeRequest){
        try {
            String apiKey = "AUN57GCV0kKexBtPbMJwPk0LvwxzSS9O";
            String barcode = barcodeRequest.getBarcode();

            shippingService.fetchAndSaveShipment(apiKey, barcode);
            return "Barcode processed successfully: " + barcode;
        } catch (Exception e) {
            return "Barcode processing failed: " + e.getMessage();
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
}
