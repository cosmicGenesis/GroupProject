package entities.data.feedback.complaints;

import entities.data.events.Order;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="complaints")
public class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ComplaintStatus {
        PENDING,
        IN_PROCESSING,
        PROCESSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Enumerated(value = EnumType.STRING)
    @Column(name="complaint_status",nullable = false)
    private ComplaintStatus status;

    @Column(name="description",columnDefinition = "TEXT",nullable = false)
    private String description;

    // at most one complaint per order, a complaint must be linked to an order
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="order_id",nullable = false,unique = true)
    private Order order;

    // add client?
    // probably not, can be accessed Complaint->Order->Event->Client

    //ctors
    public Complaint() {
    }

    public Complaint(String description, Order order) {
        this.description = description;
        this.order = order;
        this.status = ComplaintStatus.PENDING;
    }

    //getters/setters
    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public int getId() {
        return id;
    }
}
