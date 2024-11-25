package be.kdg.integration3.service;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.processor.DataProcessor;

import java.util.ArrayList;
import java.util.List;

public class CompositeProcessor implements DataProcessor {
    private final List<DataProcessor> processors = new ArrayList<>();

    public void addProcessor(DataProcessor processor) {
        processors.add(processor);
    }

    @Override
    public void processData(Barcode barcode) {
        for (DataProcessor processor : processors) {
            processor.processData(barcode);
        }
    }
}