package entities.data.users;

import javax.persistence.*;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name="user_id")
public class SystemAdmin extends User{
    //ctor
    public SystemAdmin() {
        super();
    }

    public SystemAdmin(String username, String password, String fullName) {
        super(username, password, fullName);
    }
}
