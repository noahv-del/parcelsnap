package be.kdg.integration3.processor;

import be.kdg.integration3.domain.Barcode;

public interface DataProcessor {
    void processData(Barcode barcode);
}