package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name="services")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class ServiceType implements Serializable {
    private static final long serialVersionUID = 1L;

    //enum
    public enum ServiceCategory {
      DJ,
      CATERING,
      BAR,
      DECOR,
      VENUE,
      PHOTO,
      VIDEO
    };

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Enumerated(value = EnumType.STRING)
    @Column(name="service_cat",nullable = false)
    private ServiceCategory type;

    @Column(name="service_name",nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="supplier_id",nullable = false)
    private Supplier supplier;

    //ctor
    protected ServiceType() {
    }

    protected ServiceType(ServiceCategory type, String name, Supplier supplier) {
        this.type = type;
        this.name = name;
        this.supplier=supplier;
    }

    //getters/setters

    public ServiceCategory getType() {
        return type;
    }

    public void setType(ServiceCategory type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
        if (this == o) { return true; }
        if (!(o instanceof ServiceType)) return false;
        ServiceType that = (ServiceType) o;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return ServiceType.class.hashCode();
    }
}
