package entities.data.events;

import entities.data.users.Client;
import entities.data.users.Supplier;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "events")
public class Event implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum EventStatus {
        OPEN,
        CLOSED,
        FULFILLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "start_time")
    private LocalDateTime start;

    @Column(name = "end_time")
    private LocalDateTime end;

    @Column(name = "location")
    private String location;

    @Column(name="guest_count")
    private int guestCount;

    @Column(name="budget")
    private double budget;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false)
    private EventStatus status;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="client_id",nullable = false)
    private Client client;

    @OneToMany(
            mappedBy = "event",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Order> orders = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name="event_candidate_suppliers",
            joinColumns = @JoinColumn(name="event_id"),
            inverseJoinColumns = @JoinColumn(name="supplier_id")
    )
    private Set<Supplier> candidates = new HashSet<>();

    //ctors
    public Event() {
    }

    public Event(LocalDateTime start, LocalDateTime end, String location, int guestCount, double budget, Client client) {
        this.start = start;
        this.end = end;
        this.location = location;
        this.guestCount = guestCount;
        this.budget = budget;
        this.client = client;
        this.status = EventStatus.OPEN;
    }

    //getters/setters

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(int guestCount) {
        this.guestCount = guestCount;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public Set<Supplier> getCandidates() {
        return candidates;
    }

    public void setCandidates(Set<Supplier> candidates) {
        this.candidates = candidates;
    }

    public int getId() {
        return id;
    }

    //funcs
    public void addOrder(Order order) {
        orders.add(order);
        order.setEvent(this);
    }

    public void removeOrder(Order order) {
        orders.remove(order);
        order.setEvent(null);
    }

    public void addCandidate(Supplier candidate) {
        this.candidates.add(candidate);
    }

    public void removeCandidate(Supplier candidate){
        this.candidates.remove(candidate);
    }
}
