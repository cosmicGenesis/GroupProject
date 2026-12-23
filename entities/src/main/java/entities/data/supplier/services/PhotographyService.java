package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;

@Entity
@Table(name="photography_services")
@PrimaryKeyJoinColumn(name="service_id")
public class PhotographyService extends ServiceType{
    private static final long serialVersionUID = 1L;

    //fields
    @Column(name="photographers_count",nullable = false)
    private int photographers;

    @Column(name="produces_magnets",nullable = false)
    private boolean producesMagnets;

    //ctors
    public PhotographyService() {
    }

    public PhotographyService(String name, int photographers, boolean producesMagnets,
                              Supplier supplier) {
        super(ServiceCategory.PHOTO, name,supplier);
        this.photographers = photographers;
        this.producesMagnets = producesMagnets;
    }

    //getters/setters
    public int getPhotographers() {
        return photographers;
    }

    public void setPhotographers(int photographers) {
        this.photographers = photographers;
    }

    public boolean isProducesMagnets() {
        return producesMagnets;
    }

    public void setProducesMagnets(boolean producesMagnets) {
        this.producesMagnets = producesMagnets;
    }
}
