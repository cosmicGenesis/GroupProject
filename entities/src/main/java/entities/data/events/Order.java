package entities.data.events;

import entities.data.users.Supplier;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name="orders")
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum OrderStatus {
        PENDING,
        CLOSED,
        CANCELED,
        FULFILLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="order_id")
    private int id;

    @Column(name = "price",nullable = false)
    private double price;

    @Column(name = "datetime",nullable = false)
    private LocalDateTime dateTime;

    @Enumerated(EnumType.STRING)
    @Column(name="order_status",nullable = false)
    private OrderStatus status;

    @Column(name="advance_payment")
    private double advancePayment;

    @Column(name="cancellation_rate")
    private double cancellationRate;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="event_id",nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="supplier_id",nullable = false)
    private Supplier supplier;

    //ctors
    public Order() {
    }

    //for orders without advance
    public Order(double price, LocalDateTime dateTime, double cancellationRate, Event event, Supplier supplier) {
        this(price,dateTime,0,cancellationRate,event,supplier);
    }

    //for orders with advance
    public Order(double price, LocalDateTime dateTime, double advancePayment, double cancellationRate, Event event, Supplier supplier) {
        this.price = price;
        this.dateTime = dateTime;
        this.advancePayment = advancePayment;
        this.cancellationRate = cancellationRate;
        this.event = event;
        this.supplier = supplier;
        this.status = advancePayment>0
                ? OrderStatus.PENDING
                : OrderStatus.CLOSED;
    }

    //getters/setters
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getAdvancePayment() {
        return advancePayment;
    }

    public void setAdvancePayment(double advancePayment) {
        this.advancePayment = advancePayment;
    }

    public double getCancellationRate() {
        return cancellationRate;
    }

    public void setCancellationRate(double cancellationRate) {
        this.cancellationRate = cancellationRate;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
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
        if (!(o instanceof Order)) return false;
        Order order = (Order) o;
        return id != 0 && id == order.id;
    }

    @Override
    public int hashCode() {
        return Order.class.hashCode();
    }
}