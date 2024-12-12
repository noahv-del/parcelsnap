package be.kdg.integration3.presentation;

import be.kdg.integration3.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class StatsController {
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public String showStats(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("hourlyReceives", statsService.getHourlyReceivedParcels(today));
        model.addAttribute("hourlyPickups", statsService.getHourlyPickedUpParcels(today));
        return "stats";
    }

    @GetMapping("/stats/pickup")
    public String showPickupStats(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("hourlyPickups", statsService.getHourlyPickedUpParcels(today));
        return "busy_pick_up_hours"; // Customer busy hours page
    }

    @GetMapping("/stats/owner")
    public String showOwnerStats(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("hourlyReceives", statsService.getHourlyReceivedParcels(today));
        return "store_owner_stats"; // Store owner stats page
    }
}
