package entities.data.supplier.subentities;

import entities.data.supplier.services.ServiceType;
import entities.data.users.Supplier;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name="discounts")
public class Discount implements Serializable {
    private static final long serialVersionUID = 1L;

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="rate",nullable = false)
    private double rate;

    // not all discounts have limited dates
    @Column(name="start_date",nullable = true)
    private LocalDateTime start;

    @Column(name="end_date",nullable = true)
    private LocalDateTime end;

    //not all discounts have a specific service
    @ManyToOne(fetch = FetchType.LAZY,optional = true)
    @JoinColumn(name="service_type_id",nullable = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ServiceType applicableService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="supplier_id",nullable = false)
    private Supplier supplier;

    //ctors
    public Discount() {
    }

    // for basic broad discounts with no limitations
    public Discount(double rate,Supplier supplier) {
        this(rate,null,null,null,supplier);
    }

    // for limited time discounts
    public Discount(double rate, LocalDateTime start, LocalDateTime end,Supplier supplier) {
        this(rate,start,end,null,supplier);
    }

    //for limited service discounts
    public Discount(double rate, ServiceType applicableService,Supplier supplier) {
        this(rate,null,null,applicableService,supplier);
    }

    // for limited time discounts with limited applicable service
    public Discount(double rate, LocalDateTime start, LocalDateTime end,
                    ServiceType applicableService, Supplier supplier) {
        this.rate = rate;
        this.start = start;
        this.applicableService = applicableService;
        this.end = end;
        this.supplier = supplier;
    }

    //getters/setters
    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public ServiceType getApplicableService() {
        return applicableService;
    }

    public void setApplicableService(ServiceType applicableService) {
        this.applicableService = applicableService;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public int getId() {
        return id;
    }

    //funcs

    @Override
    public boolean equals(Object o) {
        if (this == o) { return true;}
        if (!(o instanceof Discount)) return false;
        Discount discount = (Discount) o;
        return id != 0 && id == discount.id;
    }

    @Override
    public int hashCode() {
        return Discount.class.hashCode();
    }
}
