//package be.kdg.integration3.repository;
//
//import be.kdg.integration3.domain.Barcode;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.sql.Timestamp;
//@Repository
//public interface BarcodeRepository extends JpaRepository<Barcode, Long> {
//    List<Barcode> findByBarcodeContaining(String query);
//    @Query("SELECT EXTRACT(HOUR FROM b.created_at) AS hour, COUNT(b) AS count " +
//                        "FROM Barcode b " +
//                        "WHERE b.created_at BETWEEN :startOfDay AND :endOfDay " +
//                        "GROUP BY hour " +
//                        "ORDER BY 1")
//                List<Object[]> getHourlyScannedParcels(@Param("startOfDay") Timestamp startOfDay, @Param("endOfDay") Timestamp endOfDay);
//
//                @Query("SELECT EXTRACT(HOUR FROM b.created_at) AS hour, COUNT(b) AS count " +
//                        "FROM Barcode b " +
//                        "WHERE b.created_at BETWEEN :startOfDay AND :endOfDay " +
//                        "GROUP BY hour " +
//                        "UNION ALL " +
//                        "SELECT EXTRACT(HOUR FROM b.created_at) AS hour, COUNT(b) AS count " +
//                        "FROM BackupBarcode b " +
//                        "WHERE b.created_at BETWEEN :startOfDay AND :endOfDay " +
//                        "GROUP BY hour")
//                List<Object[]> getHourlyReceivedParcels(@Param("startOfDay") Timestamp startOfDay, @Param("endOfDay") Timestamp endOfDay);
//
//                @Query("SELECT EXTRACT(MONTH FROM b.created_at) AS month, COUNT(b) AS count " +
//                        "FROM Barcode b " +
//                        "WHERE EXTRACT(YEAR FROM b.created_at) = :year " +
//                        "GROUP BY month " +
//                        "UNION ALL " +
//                        "SELECT EXTRACT(MONTH FROM b.created_at) AS month, COUNT(b) AS count " +
//                        "FROM BackupBarcode b " +
//                        "WHERE EXTRACT(YEAR FROM b.created_at) = :year " +
//                        "GROUP BY month")
//                List<Object[]> getMonthlyReceivedParcels(@Param("year") int year);
//
//
//        }
//
package be.kdg.integration3.repository;

import be.kdg.integration3.domain.Barcode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface BarcodeRepository extends JpaRepository<Barcode, Long> {
    List<Barcode> findByBarcodeContaining(String query);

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
}
