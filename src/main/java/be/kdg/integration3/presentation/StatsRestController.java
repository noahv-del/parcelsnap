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
    private final StatsService statsService;

    public StatsRestController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/picked-up")
    public Map<Integer, Long> getPickedUpData(@RequestParam String date) {
        LocalDate selectedDate = LocalDate.parse(date); // Parse date from query param
        return statsService.getHourlyPickupsByDay(selectedDate);
    }

    @GetMapping("/scanned")
    public Map<Integer, Long> getHourlyReceivedParcels(@RequestParam String date) {
        LocalDate selectedDate = LocalDate.parse(date);
        return statsService.getHourlyReceivedParcels(selectedDate);
    }

    @GetMapping("/monthly-received")
    public Map<Integer, Long> getMonthlyReceivedParcels(@RequestParam int year) {
        return statsService.getMonthlyReceivedParcels(year);
    }

    @GetMapping("/monthly-picked-up")
    public Map<Integer, Long> getMonthlyPickedUpStats(@RequestParam int year) {
        return statsService.getMonthlyPickedUpStats(year);
    }



}
