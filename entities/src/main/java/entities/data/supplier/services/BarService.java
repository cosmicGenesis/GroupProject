package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="bar_services")
@PrimaryKeyJoinColumn(name="service_id")
public class BarService extends ServiceType{
    private static final long serialVersionUID = 1L;

    //fields
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="bar_menu_items",
            joinColumns = @JoinColumn(name="service_id")
    )
    private Set<String> menu = new HashSet<>();

    @Column(name="barkeeps_count")
    private int barKeepers;

    //ctors
    public BarService() {
    }

    public BarService(String name, Set<String> menu, int barKeepers, Supplier supplier) {
        super(ServiceCategory.BAR, name,supplier);
        this.menu = menu;
        this.barKeepers = barKeepers;
    }

    //getters/setters
    public Set<String> getMenu() {
        return menu;
    }

    public void setMenu(Set<String> menu) {
        this.menu = menu;
    }

    public int getBarKeepers() {
        return barKeepers;
    }

    public void setBarKeepers(int barKeepers) {
        this.barKeepers = barKeepers;
    }

    //adders/removers
    public void addMenuItem(String menuItem) {
        this.menu.add(menuItem);
    }

    public void removeMenuItem(String menuItem) {
        this.menu.remove(menuItem);
    }
}
