package entities.data.users;

import entities.data.AvailabilityWindow;
import entities.data.services.ServiceType;
import org.hibernate.procedure.spi.ParameterRegistrationImplementor;

import javax.persistence.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "suppliers")
@PrimaryKeyJoinColumn(name="user_id")
public class Supplier extends User{

    public enum SupplierStatus{
        PENDING,
        APPROVED,
        PROMOTED,
        BLOCKED
    }

    @Column(name = "details")
    private String details;

    @Column(name="rating")
    private Double rating;

    @Column(name="balance")
    private Double balance;

    @Enumerated(EnumType.STRING)
    @Column(name="status")
    private SupplierStatus status;

    //TODO: servicetype connection, availability list, etc.
    private List<ServiceType> services;
    private List<AvailabilityWindow> availability;
    //TODO: add discounts

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "supplier_price_table",
            joinColumns = @JoinColumn(name = "supplier_id")
    )

    @MapKeyColumn(name = "service_type")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "price", nullable = false)
    private Map<ServiceType, Double> priceTable = new HashMap<>();

    //ctors
    public Supplier() {
    }

    public Supplier(String username, String password, String fullName, String details, Double balance, List<ServiceType> services, List<AvailabilityWindow> availability, Map<ServiceType, Double> priceTable) {
        super(username, password, fullName);
        this.details = details;
        this.balance = balance;
        this.services = services;
        this.availability = availability;
        this.priceTable = priceTable;
        this.status = SupplierStatus.PENDING;
    }

    //getters/setters

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public SupplierStatus getStatus() {
        return status;
    }

    public void setStatus(SupplierStatus status) {
        this.status = status;
    }

    public List<ServiceType> getServices() {
        return services;
    }

    public void setServices(List<ServiceType> services) {
        this.services = services;
    }

    public List<AvailabilityWindow> getAvailability() {
        return availability;
    }

    public void setAvailability(List<AvailabilityWindow> availability) {
        this.availability = availability;
    }

    public Map<ServiceType, Double> getPriceTable() {
        return priceTable;
    }

    public void setPriceTable(Map<ServiceType, Double> priceTable) {
        this.priceTable = priceTable;
    }

    //adders/removers
    //TODO
}
