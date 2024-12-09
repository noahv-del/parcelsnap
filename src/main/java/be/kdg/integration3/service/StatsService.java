package be.kdg.integration3.service;

import be.kdg.integration3.repository.BackupBarcodeRepository;
import be.kdg.integration3.repository.BarcodeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.sql.Timestamp;


@Service
public class StatsService {
    private final BackupBarcodeRepository backupBarcodeRepository;
    private final BarcodeRepository barcodeRepository;


    public StatsService(BackupBarcodeRepository backupBarcodeRepository, BarcodeRepository barcodeRepository) {
        this.backupBarcodeRepository = backupBarcodeRepository;
        this.barcodeRepository = barcodeRepository;
    }

//    public Map<Integer, Long> getHourlyReceives() {
//        return backupBarcodeRepository.getHourlyParcelReceives().stream()
//                .collect(Collectors.toMap(
//                        result -> ((Number) result[0]).intValue(),
//                        result -> ((Number) result[1]).longValue()
//                ));
//    }

    public Map<Integer, Long> getHourlyReceivedParcels(LocalDate date) {
        Timestamp startOfDay = Timestamp.valueOf(date.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(date.plusDays(1).atStartOfDay());

        // Combine results from both tables
        List<Object[]> results = barcodeRepository.getHourlyReceivedParcels(startOfDay, endOfDay);
        return results.stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Hour
                        result -> ((Number) result[1]).longValue(), // Count
                        Long::sum // Combine counts for the same hour
                ));
    }

    public Map<Integer, Long> getHourlyPickups() {
        return backupBarcodeRepository.getHourlyParcelPickups().stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(),
                        result -> ((Number) result[1]).longValue()
                ));
    }

    public Map<Integer, Long> getHourlyPickupsByDay(LocalDate date) {
        Timestamp startOfDay = Timestamp.valueOf(date.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(date.plusDays(1).atStartOfDay());

        return backupBarcodeRepository.getHourlyPickupsByDay(startOfDay, endOfDay).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Hour
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }

    public Map<Integer, Long> getHourlyScansByDay(LocalDate date) {
        Timestamp startOfDay = Timestamp.valueOf(date.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(date.plusDays(1).atStartOfDay());

        return barcodeRepository.getHourlyScannedParcels(startOfDay, endOfDay).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Hour
                        result -> ((Number) result[1]).longValue()  // Count
                ));
    }

//    public Map<Integer, Long> getMonthlyReceivedStats(int year) {
//        return backupBarcodeRepository.getMonthlyReceivedParcels(year).stream()
//                .collect(Collectors.toMap(
//                        result -> ((Number) result[0]).intValue(), // Month
//                        result -> ((Number) result[1]).longValue() // Count
//                ));
//    }

    public Map<Integer, Long> getMonthlyReceivedParcels(int year) {
        // Combine results from both tables
        List<Object[]> results = barcodeRepository.getMonthlyReceivedParcels(year);
        return results.stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Month
                        result -> ((Number) result[1]).longValue(), // Count
                        Long::sum // Combine counts for the same month
                ));
    }

    public Map<Integer, Long> getMonthlyPickedUpStats(int year) {
        return backupBarcodeRepository.getMonthlyPickedUpParcels(year).stream()
                .collect(Collectors.toMap(
                        result -> ((Number) result[0]).intValue(), // Month
                        result -> ((Number) result[1]).longValue() // Count
                ));
    }



}
