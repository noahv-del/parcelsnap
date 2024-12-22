package be.kdg.integration3.repository;

import be.kdg.integration3.domain.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long>{
    Optional<Shipment> findByBarcode(String barcode);
    Optional<Shipment> findById(Long id);
}
