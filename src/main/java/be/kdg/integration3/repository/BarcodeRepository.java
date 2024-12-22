package be.kdg.integration3.repository;

import be.kdg.integration3.domain.Barcode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public interface BarcodeRepository extends JpaRepository<Barcode, Long> {
    Optional<Barcode> findById(Long id);

    @Query("SELECT b FROM Barcode b WHERE LOWER(b.barcode) LIKE LOWER(CONCAT('%', :query, '%')) OR b.customer.id = :customerId")
    Page<Barcode> findByBarcodeOrCustomer(@Param("query") String query, @Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT EXTRACT(HOUR FROM b.created_at) AS hour, COUNT(b) AS count " +
            "FROM Barcode b " +
            "WHERE b.created_at BETWEEN :startOfDay AND :endOfDay " +
            "GROUP BY hour ORDER BY 1")
    List<Object[]> getHourlyScannedParcels(@Param("startOfDay") Timestamp startOfDay, @Param("endOfDay") Timestamp endOfDay);

    @Query("SELECT EXTRACT(HOUR FROM b.pickedUpAt) AS hour, COUNT(b) AS count " +
            "FROM Barcode b " +
            "WHERE b.pickedUpAt BETWEEN :startOfDay AND :endOfDay " +
            "GROUP BY hour ORDER BY 1")
    List<Object[]> getHourlyPickedUpParcels(@Param("startOfDay") Timestamp startOfDay, @Param("endOfDay") Timestamp endOfDay);

    @Query("SELECT EXTRACT(MONTH FROM b.created_at) AS month, COUNT(b) AS count " +
            "FROM Barcode b " +
            "WHERE EXTRACT(YEAR FROM b.created_at) = :year " +
            "GROUP BY month ORDER BY 1")
    List<Object[]> getMonthlyReceivedParcels(@Param("year") int year);

    @Query("SELECT EXTRACT(MONTH FROM b.pickedUpAt) AS month, COUNT(b) AS count " +
            "FROM Barcode b " +
            "WHERE b.pickedUpAt IS NOT NULL AND EXTRACT(YEAR FROM b.pickedUpAt) = :year " +
            "GROUP BY month ORDER BY 1")
    List<Object[]> getMonthlyPickedUpParcels(@Param("year") int year);

    @Query("SELECT b FROM Barcode b WHERE b.barcode = :barcode")
    Optional<Barcode> findByBarcode(@Param("barcode") String barcode);

    @Query("SELECT b from Barcode b WHERE b.storeOwner.id = :storeOwnerId")
    Page<Barcode> findByStoreId(@Param("storeOwnerId") long storeOwnerId, Pageable pageable);
    Page<Barcode> findByCustomerId(Long customerId, Pageable pageable);
    @Query("SELECT b FROM Barcode b WHERE b.customer.id = :customerId AND LOWER(b.barcode) LIKE LOWER(CONCAT('%', :query, '%'))")

    Page<Barcode> findByCustomerIdAndBarcodeContaining(
            @Param("customerId") Long customerId,
            @Param("query") String query,
            Pageable pageable
    );

    @Query("SELECT b FROM Barcode b " +
            "LEFT JOIN AppUser c ON b.customer.id = c.id " +
            "WHERE b.storeOwner.id = :storeOwnerId " +
            "AND (LOWER(b.barcode) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR b.customer.id IN (SELECT u.id FROM AppUser u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))))")
    Page<Barcode> findBarcodesByStoreOwnerAndQuery(
            @Param("storeOwnerId") Long storeOwnerId,
            @Param("query") String query,
            Pageable pageable);


    @Query("SELECT b FROM Barcode b WHERE b.customer.id = :customerId AND LOWER(b.barcode) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Barcode> findByCustomerIdAndBarcodeContaining(
        @Param("customerId") Long customerId, 
        @Param("query") String query, 
        Pageable pageable
    );
}
