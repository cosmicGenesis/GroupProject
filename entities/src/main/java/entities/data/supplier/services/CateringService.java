package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="catering_services")
@PrimaryKeyJoinColumn(name="service_id")
public class CateringService extends ServiceType {
    private static final long serialVersionUID = 1L;

    public enum DietaryCategory {
        MEAT,
        PESCETARIAN,
        VEGETARIAN,
        VEGAN,
        DAIRY,
        PARVE,
        MIXED
    }

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="dishes",
            joinColumns = @JoinColumn(name="service_id")
    )
    private Set<String> dishes = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="allergens",
            joinColumns = @JoinColumn(name="service_id")
    )
    private Set<String> allergens = new HashSet<>();

    @Column(name="cuisine",nullable = false)
    private String cuisine;

    @Column(name="is_kosher")
    private boolean isKosher;

    @Enumerated(value = EnumType.STRING)
    @Column(name="dietary_cat",nullable = false)
    private DietaryCategory dietaryCategory;

    //ctors
    public CateringService() {
    }

    public CateringService(String name, Set<String> dishes, Set<String> allergens,
                           String cuisine, boolean isKosher, DietaryCategory dietaryCategory,
                           Supplier supplier) {
        super(ServiceCategory.CATERING, name,supplier);
        this.dishes = dishes;
        this.allergens = allergens;
        this.cuisine = cuisine;
        this.isKosher = isKosher;
        this.dietaryCategory = dietaryCategory;
    }
    
    //getters/setters
    public Set<String> getDishes() {
        return dishes;
    }

    public void setDishes(Set<String> dishes) {
        this.dishes = dishes;
    }

    public Set<String> getAllergens() {
        return allergens;
    }

    public void setAllergens(Set<String> allergens) {
        this.allergens = allergens;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public boolean isKosher() {
        return isKosher;
    }

    public void setKosher(boolean kosher) {
        isKosher = kosher;
    }

    public DietaryCategory getDietaryCategory() {
        return dietaryCategory;
    }

    public void setDietaryCategory(DietaryCategory dietaryCategory) {
        this.dietaryCategory = dietaryCategory;
    }
    
    //adders/removers
    public void addDish(String dish) {
        this.dishes.add(dish);
    }

    public void removeDish(String dish) {
        this.dishes.remove(dish);
    }

    public void addAllergen(String allergen) {
        this.allergens.add(allergen);
    }

    public void removeAllergen(String allergen) {
        this.allergens.remove(allergen);
    }
}
