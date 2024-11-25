package be.kdg.integration3.service;

import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.processor.TimestampProcessor;
import be.kdg.integration3.processor.ValidationProcessor;

public class ProcessorFactory {
    public static DataProcessor getProcessor(String type) {
        switch (type) {
            case "validation":
                return new ValidationProcessor();
            case "timestamp":
                return new TimestampProcessor();
            default:
                throw new IllegalArgumentException("Invalid processor type: " + type);
        }
    }
}