package client.events;

import entities.data.users.Supplier;

import java.util.List;

public class SuppliersLoadedEvent {
    List<Supplier> suppliers;

    public SuppliersLoadedEvent(List<Supplier> suppliers) {
        this.suppliers = suppliers;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }
}
