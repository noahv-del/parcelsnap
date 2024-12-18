
package be.kdg.integration3.domain;


import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "packages")
public class Barcode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String barcode;

    @Column(nullable = true)
    private Timestamp created_at;

    @Column(name = "picked_up_at", nullable = true)
    private Timestamp pickedUpAt;

    // Establish ManyToOne relationship with AppUser
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = true) // Foreign key column
    private AppUser customer;

    @ManyToOne
    @JoinColumn(name = "store_owner_id", nullable = false)
    private AppUser storeOwner;

    // Getters and Setters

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
        return pickedUpAt;
    }

    public void setPickedUpAt(Timestamp pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }

    public AppUser getCustomer() {
        return customer;
    }

    public void setCustomer(AppUser customer) {
        this.customer = customer;
    }

    public AppUser getStoreOwner() {
        return storeOwner;
    }

    public void setStoreOwner(AppUser storeOwner) {
        this.storeOwner = storeOwner;
    }
}
