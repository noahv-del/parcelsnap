package be.kdg.integration3.service;

import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.processor.DataProcessor;

public class ProcessCommand {
    private final DataProcessor processor;
    private final Barcode barcode;

    public ProcessCommand(DataProcessor processor, Barcode barcode) {
        this.processor = processor;
        this.barcode = barcode;
    }

    public void execute() {
        processor.processData(barcode);
    }
}