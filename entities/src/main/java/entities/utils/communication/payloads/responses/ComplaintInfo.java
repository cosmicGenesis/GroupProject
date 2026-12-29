package entities.utils.communication.payloads.responses;

import entities.data.feedback.complaints.Complaint.ComplaintStatus;
import entities.utils.communication.payloads.Payload;

import java.time.LocalDateTime;

// one row in the complaints list, holds only what the screen shows
public class ComplaintInfo extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final int id;
    private final ComplaintStatus status;
    private final String description;
    private final String clientName;
    private final String supplierName;
    private final double price;
    private final LocalDateTime serviceDate;

    //ctor
    public ComplaintInfo(int id, ComplaintStatus status, String description, String clientName,
                         String supplierName, double price, LocalDateTime serviceDate) {
        this.id = id;
        this.status = status;
        this.description = description;
        this.clientName = clientName;
        this.supplierName = supplierName;
        this.price = price;
        this.serviceDate = serviceDate;
    }

    //getters
    public int getId() {
        return id;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public String getClientName() {
        return clientName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getServiceDate() {
        return serviceDate;
    }
}
