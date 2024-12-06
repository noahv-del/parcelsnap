package be.kdg.integration3.presentation;


import be.kdg.integration3.domain.Shipment;
import be.kdg.integration3.repository.ShipmentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class ShipmentController {

    @Autowired
    private ShipmentRepo shipmentRepo;

    @GetMapping("/details/{id}")
    public Shipment getShipmentDetails(@PathVariable long id) {
        Optional<Shipment> shipment = shipmentRepo.findById(id);
       return shipment.orElseThrow(() -> new RuntimeException("Shipment not found for id " + id));
    }
}

