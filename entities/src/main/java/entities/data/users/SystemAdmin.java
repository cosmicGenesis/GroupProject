package entities.data.users;

import javax.persistence.*;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name="user_id")
public class SystemAdmin extends User{
    private static final long serialVersionUID = 1L;

    //ctor
    public SystemAdmin() {
        super();
    }

    public SystemAdmin(String username, String password, String fullName, String phone, String city, String email) {
        super(username, password, fullName, phone, city, email);
    }
}
