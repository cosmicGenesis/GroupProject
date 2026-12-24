package entities.utils.communication.payloads.responses;

import entities.data.users.Supplier.SupplierStatus;
import entities.utils.communication.payloads.Payload;

// what the client may know about the connected user, never includes the password
public class UserInfo extends Payload {
    private static final long serialVersionUID = 1L;

    public enum UserRole {
        CLIENT,
        SUPPLIER,
        CUSTOMER_SERVICE_REP,
        SYSTEM_ADMIN
    }

    //fields
    private final int id;
    private final String username;
    private final String fullName;
    private final UserRole role;
    private final SupplierStatus supplierStatus; // null if not a supplier
    private final String details; // null if not a supplier

    //ctors
    public UserInfo(int id, String username, String fullName, UserRole role) {
        this(id, username, fullName, role, null, null);
    }

    //for suppliers
    public UserInfo(int id, String username, String fullName, SupplierStatus supplierStatus, String details) {
        this(id, username, fullName, UserRole.SUPPLIER, supplierStatus, details);
    }

    private UserInfo(int id, String username, String fullName, UserRole role,
                     SupplierStatus supplierStatus, String details) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.supplierStatus = supplierStatus;
        this.details = details;
    }

    //getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public SupplierStatus getSupplierStatus() {
        return supplierStatus;
    }

    public String getDetails() {
        return details;
    }
}
