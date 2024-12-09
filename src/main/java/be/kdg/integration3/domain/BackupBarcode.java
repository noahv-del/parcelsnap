package be.kdg.integration3.domain;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "backup_barcode")
public class BackupBarcode {
    @Id
    private Long id;

    @Column(nullable = false)
    private String barcode;

    @Column(nullable = false)
    private Timestamp created_at;

    @Column(nullable = true)
    private Timestamp picked_up_at;

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Timestamp getCreatedAt() {
        return created_at;
    }

    public void setCreatedAt(Timestamp created_at) {
        this.created_at = created_at;
    }

    public Timestamp getPickedUpAt() {
        return picked_up_at;
    }

    public void setPickedUpAt(Timestamp picked_up_at) {
        this.picked_up_at = picked_up_at;
    }
}
