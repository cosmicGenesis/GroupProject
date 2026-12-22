package entities.data.users;

import javax.persistence.*;

@Entity
@Table(name = "service_reps")
@PrimaryKeyJoinColumn(name="user_id")
public class CustomerServiceRep extends User{
    //ctors
    public CustomerServiceRep() {
        super();
    }

    public CustomerServiceRep(String username, String password, String fullName) {
        super(username, password, fullName);
    }
}
