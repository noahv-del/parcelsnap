package be.kdg.integration3.repository;

import be.kdg.integration3.domain.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentRepo extends JpaRepository<Shipment, Long>{
    Shipment findByBarcode(String barcode);
}
