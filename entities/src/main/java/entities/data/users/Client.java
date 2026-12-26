package entities.data.users;

import entities.data.events.Event;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@PrimaryKeyJoinColumn(name="user_id")
public class Client extends User {
    private static final long serialVersionUID = 1L;

    @Column
    private double balance;

    @OneToMany(
            mappedBy = "client",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Event> events = new ArrayList<>();

    //ctors
    public Client(){
        super();
    }

    public Client(String username, String password, String fullName, String phone, String city, String email, double balance) {
        super(username, password, fullName, phone, city, email);
        this.balance = balance;
    }

    //getters/setters
    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    // funcs
}
