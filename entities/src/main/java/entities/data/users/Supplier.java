package entities.data.users;

import entities.data.events.Order;
import entities.data.feedback.reviews.Review;
import entities.data.supplier.subentities.AvailabilityWindow;
import entities.data.supplier.services.ServiceType;
import entities.data.supplier.subentities.Discount;

import javax.persistence.*;
import java.util.*;

@Entity
@Table(name = "suppliers")
@PrimaryKeyJoinColumn(name="user_id")
public class Supplier extends User{
    private static final long serialVersionUID = 1L;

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
    @Column(name="supplier_status")
    private SupplierStatus supplierStatus;

    @OneToMany(mappedBy = "supplier",cascade = CascadeType.ALL,orphanRemoval = true)
    private Set<ServiceType> services = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="supplier_availability_windows",
            joinColumns = @JoinColumn(name="supplier_id")
    )
    private Set<AvailabilityWindow> availability = new HashSet<>();

    @OneToMany(mappedBy = "supplier",cascade = CascadeType.ALL,orphanRemoval = true)
    private Set<Discount> discounts = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "supplier_price_table",
            joinColumns = @JoinColumn(name = "supplier_id")
    )
    @MapKeyJoinColumn(name = "service_type_id")
    @Column(name = "price", nullable = false)
    private Map<ServiceType, Double> priceTable = new HashMap<>();

    @OneToMany(mappedBy = "supplier")
    private Set<Order> orders = new HashSet<>();

    @OneToMany(
            mappedBy = "supplier",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<Review> reviews = new HashSet<>();

    @Column(name="reviews_count")
    private int reviewCount;

    //ctors
    public Supplier() {
    }

    //full ctor
    public Supplier(String username, String password, String fullName,
                    String phone, String city, String email, String details,
                    Double balance, Set<ServiceType> services, Set<AvailabilityWindow> availability,
                    Set<Discount> discounts, Map<ServiceType, Double> priceTable) {
        super(username, password, fullName, phone, city, email);
        this.details = details;
        this.balance = balance;
        setAvailability(availability);
        setServices(services);
        setDiscounts(discounts);
        setPriceTable(priceTable);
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

    public SupplierStatus getSupplierStatus() {
        return supplierStatus;
    }

    public void setSupplierStatus(SupplierStatus supplierStatus) {
        this.supplierStatus = supplierStatus;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public Set<ServiceType> getServices() {
        return services;
    }

    public void setServices(Set<ServiceType> services) {
        if (this.services == services) {
            return; // prevents wiping the set if someone passes site.getServices() back in
        }

        // Clear existing services and break their back-reference safely
        for (ServiceType old : new ArrayList<>(this.services)) {
            removeService(old);
        }

        // Add incoming services while syncing the owning site reference
        if (services != null) {
            for (ServiceType service : services) {
                addService(service);
            }
        }
    }

    public Set<AvailabilityWindow> getAvailability() {
        return availability;
    }

    public void setAvailability(Set<AvailabilityWindow> availability) {
        if(availability == null){
            this.availability = new HashSet<>();
        } else {
            this.availability = availability;
        }
    }

    public Map<ServiceType, Double> getPriceTable() {
        return priceTable;
    }

    public void setPriceTable(Map<ServiceType, Double> priceTable) {
        if(priceTable == null) {
            this.priceTable = new HashMap<>();
        } else {
            this.priceTable = priceTable;
        }
    }

    public Set<Discount> getDiscounts() {
        return discounts;
    }

    public void setDiscounts(Set<Discount> discounts) {
        if (this.discounts == discounts) {
            return; // prevents wiping the set if someone passes site.getDiscounts() back in
        }

        // Clear existing discounts and break their back-reference safely
        for (Discount old : new ArrayList<>(this.discounts)) {
            removeDiscount(old);
        }

        // Add incoming discounts while syncing the owning site reference
        if (discounts != null) {
            for (Discount d : discounts) {
                addDiscount(d);
            }
        }
    }

    public Set<Order> getOrders() {
        return orders;
    }

    public void setOrders(Set<Order> orders) {
        if (this.orders == orders) {
            return; // prevents wiping the set if someone passes site.getOrders() back in
        }

        // Clear existing orders and break their back-reference safely
        for (Order old : new ArrayList<>(this.orders)) {
            removeOrder(old);
        }

        // Add incoming orders while syncing the owning site reference
        if (orders != null) {
            for (Order o : orders) {
                addOrder(o);
            }
        }
    }

    public Set<Review> getReviews() {
        return reviews;
    }

    public void setReviews(Set<Review> reviews) {
        if (this.reviews == reviews) {
            return; // prevents wiping the set if someone passes site.getReviews() back in
        }

        // Clear existing reviews and break their back-reference safely
        for (Review old : new ArrayList<>(this.reviews)) {
            removeReview(old);
        }

        // Add incoming reviews while syncing the owning site reference
        if (reviews != null) {
            for (Review r : reviews) {
                addReview(r);
            }
        }
    }

    //adders/removers
    public void addAvailability(AvailabilityWindow window) {
        this.availability.add(window);
    }

    public void removeAvailability(AvailabilityWindow window) {
        this.availability.remove(window);
    }

    public void addService(ServiceType service) {
        service.setSupplier(this);
        this.services.add(service);
    }

    public void removeService(ServiceType service) {
        if (this.services.remove(service)) {
            service.setSupplier(null);
        }
    }

    public void addOrder(Order o) {
        o.setSupplier(this);
        this.orders.add(o);
    }

    public void removeOrder(Order o) {
        if (this.orders.remove(o)) {
            o.setSupplier(null);
        }
    }

    public void addDiscount(Discount d){
        d.setSupplier(this);
        this.discounts.add(d);
    }

    public void removeDiscount(Discount d) {
        if(this.discounts.remove(d)) {
            d.setSupplier(null);
        }
    }

    public void addReview (Review review) {
        review.setSupplier(this);
        this.reviews.add(review);
    }

    public void removeReview(Review review){
        if(this.reviews.remove(review)) {
            review.setSupplier(null);
        }
    }
}
