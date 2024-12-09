    package be.kdg.integration3.repository;

    import be.kdg.integration3.domain.BackupBarcode;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    import java.sql.Timestamp;
    import java.util.List;




    @Repository
    public interface BackupBarcodeRepository extends JpaRepository<BackupBarcode, Long> {
        @Query("SELECT EXTRACT(HOUR FROM b.picked_up_at) AS hour, COUNT(b) AS count FROM BackupBarcode b WHERE b.picked_up_at IS NOT NULL GROUP BY hour ORDER BY 1")
        List<Object[]> getHourlyParcelPickups();

        @Query("SELECT EXTRACT(HOUR FROM b.picked_up_at) AS hour, COUNT(b) AS count " +
                "FROM BackupBarcode b " +
                "WHERE b.picked_up_at BETWEEN :startOfDay AND :endOfDay " +
                "GROUP BY hour " +
                "ORDER BY 1")
        List<Object[]> getHourlyPickupsByDay(@Param("startOfDay") Timestamp startOfDay, @Param("endOfDay") Timestamp endOfDay);


        @Query("SELECT EXTRACT(MONTH FROM b.picked_up_at) AS month, COUNT(b) AS count " +
                "FROM BackupBarcode b " +
                "WHERE b.picked_up_at IS NOT NULL AND EXTRACT(YEAR FROM b.picked_up_at) = :year " +
                "GROUP BY 1 " +
                "ORDER BY 1")
        List<Object[]> getMonthlyPickedUpParcels(@Param("year") int year);

    }
