package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;

@Entity
@Table(name="decoration_services")
@PrimaryKeyJoinColumn(name="service_id")
public class DecorationService extends ServiceType {
    private static final long serialVersionUID = 1L;

    //fields
    @Column(name="style_desc",nullable = false)
    private String styleDesc;

    //ctor
    public DecorationService() {
    }

    public DecorationService(String name, String styleDesc, Supplier supplier) {
        super(ServiceCategory.DECOR, name,supplier);
        this.styleDesc = styleDesc;
    }

    //getters/setters
    public String getStyleDesc() {
        return styleDesc;
    }

    public void setStyleDesc(String styleDesc) {
        this.styleDesc = styleDesc;
    }
}
