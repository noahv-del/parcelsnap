package be.kdg.integration3.processor;

import be.kdg.integration3.domain.Barcode;

public class TimestampProcessor implements DataProcessor {
    @Override
    public void processData(Barcode barcode) {
        System.out.println("Barcode Created At: " + barcode.getCreatedAt());
    }
}
