package be.kdg.integration3.service;

import be.kdg.integration3.repository.BarcodeRepository;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsService {
    private final BarcodeRepository barcodeRepository;

    public StatsService(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
    }

    public Map<Integer, Long> getHourlyReceivedParcels(LocalDate date) {
        Timestamp startOfDay = Timestamp.valueOf(date.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(date.plusDays(1).atStartOfDay());
        return barcodeRepository.getHourlyScannedParcels(startOfDay, endOfDay).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Hour
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }

    public Map<Integer, Long> getHourlyPickedUpParcels(LocalDate date) {
        Timestamp startOfDay = Timestamp.valueOf(date.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(date.plusDays(1).atStartOfDay());
        return barcodeRepository.getHourlyPickedUpParcels(startOfDay, endOfDay).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Hour
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }

    public Map<Integer, Long> getMonthlyReceivedParcels(int year) {
        return barcodeRepository.getMonthlyReceivedParcels(year).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Month
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }

    public Map<Integer, Long> getMonthlyPickedUpParcels(int year) {
        return barcodeRepository.getMonthlyPickedUpParcels(year).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Month
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }
}
