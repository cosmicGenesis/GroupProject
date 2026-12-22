package entities.data.users;

import javax.persistence.*;

@Entity
@Table(name = "suppliers")
@PrimaryKeyJoinColumn(name="user_id")
public class Supplier extends Client{
}
