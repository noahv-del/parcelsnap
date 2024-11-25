package be.kdg.integration3.processor;

import be.kdg.integration3.domain.Barcode;

public class ValidationProcessor implements DataProcessor {
    @Override
    public void processData(Barcode barcode) {
        if (barcode.getBarcode().matches("\\d{12}")) {
            System.out.println("Valid Barcode: " + barcode.getBarcode());
        } else {
            System.out.println("Invalid Barcode: " + barcode.getBarcode());
        }
    }
}
