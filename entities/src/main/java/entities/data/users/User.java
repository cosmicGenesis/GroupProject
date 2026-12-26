package entities.data.users;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="users")
@Inheritance(strategy = InheritanceType.JOINED)
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum UserStatus {
        OK,
        BLOCKED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,name = "full_name")
    private String fullName;

    @Column(nullable = false,name="phone")
    private String phone;

    @Column(nullable = false,name="city")
    private String city;

    @Column(nullable = false,name="email")
    private String email;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false,name = "status")
    private UserStatus status;

    //ctors
    public User() {
    }

    public User(String username, String password, String fullName, String phone, String city, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.city = city;
        this.email = email;
        this.status = UserStatus.OK;
    }

    //getters/setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getId() {
        return id;
    }
}
