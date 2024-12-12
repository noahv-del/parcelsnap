//package be.kdg.integration3.presentation;
//
//import be.kdg.integration3.service.StatsService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.time.LocalDate;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/stats")
//public class StatsRestController {
//    private final StatsService statsService;
//
//    public StatsRestController(StatsService statsService) {
//        this.statsService = statsService;
//    }
//
//    @GetMapping("/picked-up")
//    public Map<Integer, Long> getPickedUpData(@RequestParam String date) {
//        LocalDate selectedDate = LocalDate.parse(date); // Parse date from query param
//        return statsService.getHourlyPickupsByDay(selectedDate);
//    }
//
//    @GetMapping("/scanned")
//    public Map<Integer, Long> getHourlyReceivedParcels(@RequestParam String date) {
//        LocalDate selectedDate = LocalDate.parse(date);
//        return statsService.getHourlyReceivedParcels(selectedDate);
//    }
//
//    @GetMapping("/monthly-received")
//    public Map<Integer, Long> getMonthlyReceivedParcels(@RequestParam int year) {
//        return statsService.getMonthlyReceivedParcels(year);
//    }
//
//    @GetMapping("/monthly-picked-up")
//    public Map<Integer, Long> getMonthlyPickedUpStats(@RequestParam int year) {
//        return statsService.getMonthlyPickedUpStats(year);
//    }
//
//
//
//}
package be.kdg.integration3.presentation;

import be.kdg.integration3.service.StatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsRestController {
    private static final Logger logger = LoggerFactory.getLogger(StatsRestController.class);
    private final StatsService statsService;

    public StatsRestController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/picked-up")
    public Map<Integer, Long> getHourlyPickedUpParcels(@RequestParam String date) {
        try {
            LocalDate selectedDate = LocalDate.parse(date);
            logger.info("Fetching hourly picked-up parcels for date: {}", selectedDate);
            return statsService.getHourlyPickedUpParcels(selectedDate);
        } catch (Exception e) {
            logger.error("Error parsing date or fetching stats: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid date format. Expected format: yyyy-MM-dd");
        }
    }

    @GetMapping("/scanned")
    public Map<Integer, Long> getHourlyReceivedParcels(@RequestParam String date) {
        try {
            LocalDate selectedDate = LocalDate.parse(date);
            logger.info("Fetching hourly received parcels for date: {}", selectedDate);
            return statsService.getHourlyReceivedParcels(selectedDate);
        } catch (Exception e) {
            logger.error("Error parsing date or fetching stats: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid date format. Expected format: yyyy-MM-dd");
        }
    }

    @GetMapping("/monthly-received")
    public Map<Integer, Long> getMonthlyReceivedParcels(@RequestParam int year) {
        logger.info("Fetching monthly received parcels for year: {}", year);
        return statsService.getMonthlyReceivedParcels(year);
    }

    @GetMapping("/monthly-picked-up")
    public Map<Integer, Long> getMonthlyPickedUpParcels(@RequestParam int year) {
        logger.info("Fetching monthly picked-up parcels for year: {}", year);
        return statsService.getMonthlyPickedUpParcels(year);
    }
}
