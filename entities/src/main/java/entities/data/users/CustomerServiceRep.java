package entities.data.users;

import javax.persistence.*;

@Entity
@Table(name = "service_reps")
@PrimaryKeyJoinColumn(name="user_id")
public class CustomerServiceRep extends User{
    private static final long serialVersionUID = 1L;

    //ctors
    public CustomerServiceRep() {
        super();
    }

    public CustomerServiceRep(String username, String password, String fullName, String phone, String city, String email) {
        super(username, password, fullName, phone, city, email);
    }
}
